package com.valstudio.tv.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.valstudio.tv.R
import com.valstudio.tv.data.model.LauncherSettings
import com.valstudio.tv.data.model.WallpaperPreset
import java.io.File
import java.util.Calendar

private fun seasonByMonth(): WallpaperPreset = when (Calendar.getInstance().get(Calendar.MONTH)) {
    Calendar.DECEMBER, Calendar.JANUARY, Calendar.FEBRUARY -> WallpaperPreset.WINTER
    Calendar.MARCH, Calendar.APRIL, Calendar.MAY -> WallpaperPreset.SPRING
    Calendar.JUNE, Calendar.JULY, Calendar.AUGUST -> WallpaperPreset.SUMMER
    else -> WallpaperPreset.AUTUMN
}

private fun WallpaperPreset.drawableRes(): Int = when (this) {
    WallpaperPreset.WINTER -> R.drawable.wallpaper_winter
    WallpaperPreset.SPRING -> R.drawable.wallpaper_spring
    WallpaperPreset.SUMMER -> R.drawable.wallpaper_summer
    WallpaperPreset.AUTUMN -> R.drawable.wallpaper_autumn
    WallpaperPreset.AUTO -> seasonByMonth().drawableRes()
}

@Composable
fun SeasonalWallpaper(settings: LauncherSettings, modifier: Modifier = Modifier) {
    val customPath = settings.customWallpaperPath
    if (!customPath.isNullOrBlank() && File(customPath).exists()) {
        AsyncImage(
            model = File(customPath),
            contentDescription = "Обои рабочего стола",
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
    } else {
        val res = remember(settings.wallpaperPreset) { settings.wallpaperPreset.drawableRes() }
        Crossfade(targetState = res, animationSpec = tween(700), modifier = modifier.fillMaxSize(), label = "wallpaper") { id ->
            Image(
                painter = painterResource(id = id),
                contentDescription = "Обои рабочего стола",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
