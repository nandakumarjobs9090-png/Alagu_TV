package com.local.tamiltv.network

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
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

sealed class UpdateInstallResult {
    data object LaunchedInstaller : UpdateInstallResult()
    data object NeedsInstallPermission : UpdateInstallResult()
    data class Failed(val reason: String) : UpdateInstallResult()
}

object OtaUpdater {
    private const val VERSION_JSON_URL =
        "https://raw.githubusercontent.com/nandakumarjobs9090-png/Alagu_TV/main/version.json"

    suspend fun checkForUpdate(): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(VERSION_JSON_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 7000
                instanceFollowRedirects = true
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

    private fun openWithRedirects(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 45000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "AlaguCloudTV/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (loc.isNullOrBlank()) throw IllegalStateException("Redirect without Location")
                currentUrl = URL(URL(currentUrl), loc).toString()
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects")
    }

    suspend fun downloadAndInstall(
        context: Context,
        apkUrl: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): UpdateInstallResult =
        withContext(Dispatchers.IO) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    !context.packageManager.canRequestPackageInstalls()
                ) {
                    val permIntent = Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${context.packageName}")
                    ).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    withContext(Dispatchers.Main) {
                        context.startActivity(permIntent)
                    }
                    return@withContext UpdateInstallResult.NeedsInstallPermission
                }

                val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
                val outFile = File(updatesDir, "Alagu-TV-update.apk")
                if (outFile.exists()) outFile.delete()

                val conn = openWithRedirects(apkUrl)
                if (conn.responseCode !in 200..299) {
                    val code = conn.responseCode
                    conn.disconnect()
                    return@withContext UpdateInstallResult.Failed("HTTP $code")
                }

                val totalBytes = conn.contentLengthLong
                var downloaded = 0L
                val buf = ByteArray(16 * 1024)
                conn.inputStream.use { input ->
                    FileOutputStream(outFile).use { output ->
                        while (true) {
                            val read = input.read(buf)
                            if (read == -1) break
                            output.write(buf, 0, read)
                            downloaded += read
                            onProgress(downloaded, totalBytes)
                        }
                    }
                }
                conn.disconnect()

                if (!outFile.exists() || outFile.length() < 500_000L) {
                    return@withContext UpdateInstallResult.Failed("Incomplete APK download")
                }

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outFile
                )
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                withContext(Dispatchers.Main) {
                    context.startActivity(installIntent)
                }
                UpdateInstallResult.LaunchedInstaller
            } catch (e: Exception) {
                UpdateInstallResult.Failed(e.message ?: "Download error")
            }
        }
}
