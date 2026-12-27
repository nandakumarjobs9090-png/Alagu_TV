package com.local.tamiltv.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "alagu_settings")

data class AppSettings(
    val sourceId: String = "",
    val customM3uUrl: String = "",
    val pin: String = "1234",
    val lockMode: Boolean = false,
    val cardTextSp: Int = 14,
    val tvGridCols: Int = 4,
    val skipIntro: Boolean = false,
    val hideGeo: Boolean = true,
    val autoHideDead: Boolean = false,
    val startupProfileId: String = "ask",
    val sleepMinutes: Int = 0,
    val kidsBedtimeMode: Int = 0,
    val aspectMode: Int = 0, // 0=Fit, 1=Zoom, 2=Stretch
    val autoPip: Boolean = true,
    val nsdEnabled: Boolean = true,
    val autoPlayLastChannel: Boolean = false
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val SOURCE_ID = stringPreferencesKey("source_id")
        val CUSTOM_M3U = stringPreferencesKey("custom_m3u")
        val PIN = stringPreferencesKey("profile_pin")
        val LOCK_MODE = booleanPreferencesKey("lock_mode")
        val TEXT_SP = intPreferencesKey("card_text_sp")
        val TV_COLS = intPreferencesKey("tv_grid_cols")
        val SKIP_INTRO = booleanPreferencesKey("skip_intro")
        val HIDE_GEO = booleanPreferencesKey("hide_geo")
        val AUTO_HIDE_DEAD = booleanPreferencesKey("auto_hide_dead")
        val STARTUP_PROFILE = stringPreferencesKey("startup_profile")
        val SLEEP_MIN = intPreferencesKey("sleep_minutes")
        val KIDS_BEDTIME = intPreferencesKey("kids_bedtime")
        val ASPECT_MODE = intPreferencesKey("aspect_mode")
        val AUTO_PIP = booleanPreferencesKey("auto_pip")
        val NSD_ENABLED = booleanPreferencesKey("nsd_enabled")
        val AUTO_PLAY_LAST = booleanPreferencesKey("auto_play_last")
        val HINT_DATE = stringPreferencesKey("pin_hint_date")
        val HINT_COUNT = intPreferencesKey("pin_hint_count")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            sourceId = p[Keys.SOURCE_ID] ?: "",
            customM3uUrl = p[Keys.CUSTOM_M3U] ?: "",
            pin = p[Keys.PIN] ?: "1234",
            lockMode = p[Keys.LOCK_MODE] ?: false,
            cardTextSp = p[Keys.TEXT_SP] ?: 14,
            tvGridCols = p[Keys.TV_COLS] ?: 4,
            skipIntro = p[Keys.SKIP_INTRO] ?: false,
            hideGeo = p[Keys.HIDE_GEO] ?: true,
            autoHideDead = p[Keys.AUTO_HIDE_DEAD] ?: false,
            startupProfileId = p[Keys.STARTUP_PROFILE] ?: "ask",
            sleepMinutes = p[Keys.SLEEP_MIN] ?: 0,
            kidsBedtimeMode = p[Keys.KIDS_BEDTIME] ?: 0,
            aspectMode = p[Keys.ASPECT_MODE] ?: 0,
            autoPip = p[Keys.AUTO_PIP] ?: true,
            nsdEnabled = p[Keys.NSD_ENABLED] ?: true,
            autoPlayLastChannel = p[Keys.AUTO_PLAY_LAST] ?: false
        )
    }

    suspend fun updateSourceId(id: String) = context.dataStore.edit { it[Keys.SOURCE_ID] = id }
    suspend fun updateCustomM3u(url: String) = context.dataStore.edit { it[Keys.CUSTOM_M3U] = url }
    suspend fun updatePin(pin: String) = context.dataStore.edit { it[Keys.PIN] = pin }
    suspend fun toggleLockMode() = context.dataStore.edit { it[Keys.LOCK_MODE] = !(it[Keys.LOCK_MODE] ?: false) }
    suspend fun cycleTextSize() = context.dataStore.edit {
        val cur = it[Keys.TEXT_SP] ?: 14
        it[Keys.TEXT_SP] = if (cur <= 14) 16 else if (cur <= 16) 18 else 14
    }
    suspend fun cycleTvCols() = context.dataStore.edit {
        val cur = it[Keys.TV_COLS] ?: 4
        it[Keys.TV_COLS] = if (cur == 4) 3 else 4
    }
    suspend fun toggleSkipIntro() = context.dataStore.edit { it[Keys.SKIP_INTRO] = !(it[Keys.SKIP_INTRO] ?: false) }
    suspend fun toggleHideGeo() = context.dataStore.edit { it[Keys.HIDE_GEO] = !(it[Keys.HIDE_GEO] ?: true) }
    suspend fun toggleAutoHideDead() = context.dataStore.edit { it[Keys.AUTO_HIDE_DEAD] = !(it[Keys.AUTO_HIDE_DEAD] ?: false) }

    suspend fun consumeLegacyDeadCleanupV84(): Boolean {
        val key = booleanPreferencesKey("cleared_legacy_dead_v84")
        val done = context.dataStore.data.first()[key] ?: false
        if (done) return false
        context.dataStore.edit { it[key] = true }
        return true
    }
    suspend fun updateStartupProfile(id: String) = context.dataStore.edit { it[Keys.STARTUP_PROFILE] = id }
    suspend fun cycleSleepMinutes() = context.dataStore.edit {
        val cur = it[Keys.SLEEP_MIN] ?: 0
        it[Keys.SLEEP_MIN] = when (cur) { 0 -> 30; 30 -> 60; 60 -> 90; else -> 0 }
    }
    suspend fun cycleKidsBedtime() = context.dataStore.edit {
        it[Keys.KIDS_BEDTIME] = ((it[Keys.KIDS_BEDTIME] ?: 0) + 1) % 3
    }
    suspend fun cycleAspectMode() = context.dataStore.edit {
        it[Keys.ASPECT_MODE] = ((it[Keys.ASPECT_MODE] ?: 0) + 1) % 3
    }
    suspend fun toggleAutoPip() = context.dataStore.edit { it[Keys.AUTO_PIP] = !(it[Keys.AUTO_PIP] ?: true) }
    suspend fun toggleNsd() = context.dataStore.edit { it[Keys.NSD_ENABLED] = !(it[Keys.NSD_ENABLED] ?: true) }
    suspend fun toggleAutoPlayLast() = context.dataStore.edit { it[Keys.AUTO_PLAY_LAST] = !(it[Keys.AUTO_PLAY_LAST] ?: false) }

    suspend fun consumeDailyPinHint(): Boolean {
        val today = LocalDate.now().toString()
        val prefs = context.dataStore.data.first()
        val lastDate = prefs[Keys.HINT_DATE] ?: ""
        val count = if (lastDate == today) (prefs[Keys.HINT_COUNT] ?: 0) else 0
        if (count >= 2) return false
        context.dataStore.edit {
            it[Keys.HINT_DATE] = today
            it[Keys.HINT_COUNT] = count + 1
        }
        return true
    }
}
