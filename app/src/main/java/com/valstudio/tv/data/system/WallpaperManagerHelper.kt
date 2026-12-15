package com.valstudio.tv.data.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class WallpaperManagerHelper(private val context: Context) {

    suspend fun importCustomWallpaper(sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            runCatching { context.contentResolver.takePersistableUriPermission(sourceUri, flags) }

            val targetDir = File(context.filesDir, "wallpapers").apply { mkdirs() }
            val targetFile = File(targetDir, "custom_tv_wallpaper.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                targetFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            targetFile.absolutePath
        }.getOrNull()
    }

    fun clearCustomWallpaper(path: String?) {
        if (!path.isNullOrBlank()) {
            runCatching { File(path).delete() }
        }
    }
}
