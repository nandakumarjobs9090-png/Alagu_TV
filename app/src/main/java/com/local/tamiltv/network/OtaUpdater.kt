package com.local.tamiltv.network

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.local.tamiltv.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val notes: String
)

object OtaUpdater {
    private const val VERSION_JSON_URL =
        "https://raw.githubusercontent.com/nandakumarjobs9090-png/Alagu_TV/main/version.json"

    suspend fun checkForUpdate(): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(VERSION_JSON_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 7000
            }
            val body = conn.inputStream.bufferedReader().readText()
            conn.disconnect()
            val json = JSONObject(body)
            val remoteCode = json.optInt("versionCode", BuildConfig.VERSION_CODE)
            if (remoteCode > BuildConfig.VERSION_CODE) {
                UpdateInfo(
                    versionCode = remoteCode,
                    versionName = json.optString("versionName", "New"),
                    apkUrl = json.optString("apkUrl", ""),
                    notes = json.optString("notes", "New update available")
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun downloadAndInstall(context: Context, apkUrl: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val outFile = File(context.cacheDir, "Alagu-TV-update.apk")
                val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 30000
                }
                conn.inputStream.use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                }
                conn.disconnect()

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile
                )
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                withContext(Dispatchers.Main) {
                    context.startActivity(intent)
                }
                true
            } catch (_: Exception) {
                false
            }
        }
}
