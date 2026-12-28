package com.dramify.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class DramifyRelease(val version: String, val apkUrl: String)

suspend fun findDramifyUpdate(): DramifyRelease? = withContext(Dispatchers.IO) {
    val connection = (URL("https://api.github.com/repos/leonardodanilo2405-commits/DRAMAFLY/releases/latest").openConnection() as HttpURLConnection).apply {
        connectTimeout = 8000
        readTimeout = 8000
        setRequestProperty("Accept", "application/vnd.github+json")
        setRequestProperty("User-Agent", "DRAMIFY-Android")
    }
    try {
        if (connection.responseCode != 200) return@withContext null
        val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        val tag = json.optString("tag_name", "").removePrefix("v")
        val assets = json.optJSONArray("assets") ?: return@withContext null
        var apk: String? = null
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                apk = asset.optString("browser_download_url")
                break
            }
        }
        if (tag.isBlank() || apk.isNullOrBlank()) null else DramifyRelease(tag, apk)
    } finally {
        connection.disconnect()
    }
}

fun isNewerVersion(remote: String, local: String): Boolean {
    fun parts(value: String) = value.split(".", "-", "+").map { it.toIntOrNull() ?: 0 }
    val a = parts(remote)
    val b = parts(local)
    for (i in 0 until maxOf(a.size, b.size)) {
        val left = a.getOrElse(i) { 0 }
        val right = b.getOrElse(i) { 0 }
        if (left != right) return left > right
    }
    return false
}

fun openInstallPermissionSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}

fun canInstallDramifyUpdates(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

suspend fun downloadAndInstallDramify(context: Context, apkUrl: String): Unit = withContext(Dispatchers.IO) {
    val folder = File(context.cacheDir, "updates").apply { mkdirs() }
    val apk = File(folder, "dramify-update.apk")
    val connection = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15000
        readTimeout = 30000
        instanceFollowRedirects = true
        setRequestProperty("User-Agent", "DRAMIFY-Android")
    }
    try {
        connection.inputStream.use { input -> apk.outputStream().use { output -> input.copyTo(output) } }
    } finally {
        connection.disconnect()
    }
    if (!apk.exists() || apk.length() < 100_000) throw IllegalStateException("El APK descargado no parece válido.")
    withContext(Dispatchers.Main) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", apk)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }
}
