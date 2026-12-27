package com.local.tamiltv.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val avatarHex: String,
    val isKids: Boolean,
    val pinProtected: Boolean,
    val isCustom: Boolean
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val streamUrl: String,
    val profileId: String,
    val addedAt: Long
)

@Entity(tableName = "recent_watches")
data class RecentWatchEntity(
    @PrimaryKey val streamUrl: String,
    val channelName: String,
    val logoUrl: String,
    val category: String,
    val watchedAt: Long
)

@Entity(tableName = "dead_urls")
data class DeadUrlEntity(
    @PrimaryKey val streamUrl: String
)

@Entity(tableName = "hidden_urls")
data class HiddenUrlEntity(
    @PrimaryKey val streamUrl: String
)

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles")
    fun observeAll(): Flow<List<ProfileEntity>>

    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(profiles: List<ProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: ProfileEntity)

    @Query("DELETE FROM profiles WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustom(id: String)

    @Query("DELETE FROM profiles WHERE id = 'grandparents'")
    suspend fun removeLegacyGrandparents()
}

@Dao
interface UserLibraryDao {
    @Query("SELECT streamUrl FROM favorites")
    fun observeFavorites(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(item: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE streamUrl = :url")
    suspend fun removeFavorite(url: String)

    @Query("SELECT * FROM recent_watches ORDER BY watchedAt DESC LIMIT 10")
    fun observeRecent(): Flow<List<RecentWatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecent(item: RecentWatchEntity)

    @Query("SELECT streamUrl FROM dead_urls")
    fun observeDead(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markDead(item: DeadUrlEntity)

    @Query("DELETE FROM dead_urls WHERE streamUrl = :url")
    suspend fun unmarkDead(url: String)

    @Query("DELETE FROM dead_urls")
    suspend fun clearDead()

    @Query("SELECT streamUrl FROM hidden_urls")
    fun observeHidden(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun hideUrl(item: HiddenUrlEntity)

    @Query("DELETE FROM hidden_urls")
    suspend fun clearHidden()
}

@Database(
    entities = [
        ProfileEntity::class,
        FavoriteEntity::class,
        RecentWatchEntity::class,
        DeadUrlEntity::class,
        HiddenUrlEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun libraryDao(): UserLibraryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "alagu_cloud_tv.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
