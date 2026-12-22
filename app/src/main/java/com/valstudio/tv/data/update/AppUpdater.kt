package com.valstudio.tv.data.update

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import com.valstudio.tv.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** Релиз на GitHub уже создан, но APK к нему ещё собирается и загружается. */
class ReleaseNotReadyException : Exception("Релиз ещё готовится: APK пока не загружен")

data class UpdateInfo(
    val versionName: String,
    val downloadUrl: String,
    val sizeBytes: Long,
    val sha256: String?,
    val notes: String
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpToDate(val current: String) : UpdateState
    data class Available(val info: UpdateInfo) : UpdateState
    data class Downloading(val percent: Int) : UpdateState
    data object Installing : UpdateState
    data class Error(val message: String) : UpdateState
}

/**
 * Self-update from GitHub Releases: asks the API for the latest release, downloads the APK
 * (stable name VALStudioTV.apk) and hands it to the system PackageInstaller.
 * Android always asks the user to confirm an install of a non-system app; the update is signed
 * with the same key, so it installs over the current version and keeps all settings.
 */
class AppUpdater(private val context: Context) {

    suspend fun checkForUpdate(): Result<UpdateInfo?> = withContext(Dispatchers.IO) {
        runCatching<UpdateInfo?> {
            val conn = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "VALStudioTV/${BuildConfig.VERSION_NAME}")
            }
            try {
                if (conn.responseCode != 200) error("GitHub ответил ${conn.responseCode}")
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val remoteVersion = json.getString("tag_name").trim().removePrefix("v")
                if (!isNewer(remoteVersion, BuildConfig.VERSION_NAME)) {
                    null
                } else {
                    val assets = json.getJSONArray("assets")
                    var chosen: JSONObject? = null
                    for (i in 0 until assets.length()) {
                        val asset = assets.getJSONObject(i)
                        val name = asset.getString("name")
                        if (name == STABLE_APK_NAME) {
                            chosen = asset
                            break
                        }
                        if (chosen == null && name.endsWith(".apk")) chosen = asset
                    }
                    val apk = chosen ?: throw ReleaseNotReadyException()
                    val digest = apk.optString("digest", "")
                    UpdateInfo(
                        versionName = remoteVersion,
                        downloadUrl = apk.getString("browser_download_url"),
                        sizeBytes = apk.optLong("size", 0L),
                        sha256 = if (digest.startsWith("sha256:")) digest.removePrefix("sha256:") else null,
                        notes = json.optString("body", "")
                    )
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    suspend fun downloadAndInstall(info: UpdateInfo, onProgress: (Int) -> Unit): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.cacheDir, "updates").apply { mkdirs() }
                dir.listFiles()?.forEach { it.delete() }
                val file = File(dir, STABLE_APK_NAME)
                download(info, file, onProgress)
                install(file)
            }
        }

    private suspend fun download(info: UpdateInfo, target: File, onProgress: (Int) -> Unit) {
        val conn = (URL(info.downloadUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("User-Agent", "VALStudioTV/${BuildConfig.VERSION_NAME}")
        }
        try {
            if (conn.responseCode != 200) error("Не удалось скачать: ${conn.responseCode}")
            val total = if (conn.contentLengthLong > 0) conn.contentLengthLong else info.sizeBytes
            val digest = MessageDigest.getInstance("SHA-256")
            var done = 0L
            var lastPercent = -1
            conn.inputStream.use { input ->
                FileOutputStream(target).use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        done += read
                        if (total > 0) {
                            val percent = (done * 100 / total).toInt().coerceIn(0, 100)
                            if (percent != lastPercent) {
                                lastPercent = percent
                                withContext(Dispatchers.Main) { onProgress(percent) }
                            }
                        }
                    }
                }
            }
            if (info.sizeBytes > 0 && target.length() != info.sizeBytes) {
                target.delete()
                error("Файл скачался не полностью, попробуйте ещё раз")
            }
            val actual = digest.digest().joinToString("") { "%02x".format(it) }
            if (info.sha256 != null && !actual.equals(info.sha256, ignoreCase = true)) {
                target.delete()
                error("Контрольная сумма не совпала, файл не установлен")
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun install(apk: File) {
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        params.setAppPackageName(context.packageName)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12+: may install without a prompt when this app already is the installer of record.
            params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
        }
        val sessionId = installer.createSession(params)
        installer.openSession(sessionId).use { session ->
            FileInputStream(apk).use { input ->
                session.openWrite(STABLE_APK_NAME, 0, apk.length()).use { out ->
                    input.copyTo(out)
                    session.fsync(out)
                }
            }
            val intent = Intent(context, InstallResultReceiver::class.java)
            var flags = PendingIntent.FLAG_UPDATE_CURRENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) flags = flags or PendingIntent.FLAG_MUTABLE
            val pending = PendingIntent.getBroadcast(context, sessionId, intent, flags)
            session.commit(pending.intentSender)
        }
    }

    companion object {
        private const val LATEST_RELEASE_URL =
            "https://api.github.com/repos/rawiqa/VALStudioTV/releases/latest"
        private const val STABLE_APK_NAME = "VALStudioTV.apk"

        fun isNewer(remote: String, current: String): Boolean {
            val a = remote.split(".").map { it.toIntOrNull() ?: 0 }
            val b = current.split(".").map { it.toIntOrNull() ?: 0 }
            for (i in 0 until maxOf(a.size, b.size)) {
                val x = a.getOrElse(i) { 0 }
                val y = b.getOrElse(i) { 0 }
                if (x != y) return x > y
            }
            return false
        }
    }
}

/** Приводит markdown-описание релиза к простому тексту для окна обновления. */
fun formatReleaseNotes(raw: String): String {
    val lines = raw.replace("\r", "").lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .filterNot { it.startsWith("Full Changelog", ignoreCase = true) || it.startsWith("**Full Changelog", ignoreCase = true) }
        .map { line ->
            val clean = line.trimStart('#', ' ').replace("**", "").replace("`", "")
            if (clean.startsWith("- ") || clean.startsWith("* ")) "• " + clean.substring(2) else clean
        }
    return if (lines.isEmpty()) "Описание не указано." else lines.joinToString("\n")
}
