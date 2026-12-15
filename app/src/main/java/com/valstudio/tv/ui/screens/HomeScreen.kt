package com.valstudio.tv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.valstudio.tv.data.model.AppInfo
import com.valstudio.tv.data.model.ClockPosition
import com.valstudio.tv.data.model.LauncherSettings
import com.valstudio.tv.data.model.NetworkState
import com.valstudio.tv.data.model.SantaPosition
import com.valstudio.tv.data.model.WallpaperPreset
import com.valstudio.tv.data.model.WeatherState
import com.valstudio.tv.ui.components.AppDock
import com.valstudio.tv.ui.components.ClockWidget
import com.valstudio.tv.ui.components.NetworkStatus
import com.valstudio.tv.ui.components.SantaWidget
import com.valstudio.tv.ui.components.WeatherWidget
import java.io.File

@Composable
fun HomeScreen(
    settings: LauncherSettings,
    dockApps: List<AppInfo>,
    weather: WeatherState,
    networkState: NetworkState,
    onLaunchApp: (AppInfo) -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTvSettings: () -> Unit
) {
    val accent = Color(settings.accentColorHex)

    Box(modifier = Modifier.fillMaxSize()) {
        val customPath = settings.customWallpaperPath
        if (!customPath.isNullOrBlank() && File(customPath).exists()) {
            AsyncImage(
                model = File(customPath),
                contentDescription = "Обои рабочего стола",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val gradientColors = when (settings.wallpaperPreset) {
                WallpaperPreset.NORDIC_NIGHT -> listOf(Color(0xFF0A1324), Color(0xFF14243B), Color(0xFF080D17))
                WallpaperPreset.OBSIDIAN_WAVES -> listOf(Color(0xFF0B0D12), Color(0xFF1A1F29), Color(0xFF090A0E))
                WallpaperPreset.ALPINE_SUNSET -> listOf(Color(0xFF0F1B33), Color(0xFF28283E), Color(0xFF0B101D))
                WallpaperPreset.MINIMAL_ARCH -> listOf(Color(0xFF14181F), Color(0xFF232933), Color(0xFF0C0F14))
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(gradientColors))
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.25f),
                            Color.Black.copy(alpha = 0.15f),
                            Color.Black.copy(alpha = 0.55f)
                        )
                    )
                )
        )

        if (settings.showWeather) {
            WeatherWidget(
                weather = weather,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 40.dp, top = 32.dp)
            )
        }

        NetworkStatus(
            networkState = networkState,
            showWifi = settings.showWifiIndicator,
            showVpn = settings.showVpnIndicator,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 40.dp, top = 32.dp)
        )

        val clockAlignment = when (settings.clockPosition) {
            ClockPosition.CENTER -> Alignment.Center
            ClockPosition.TOP_CENTER -> Alignment.TopCenter
            ClockPosition.LEFT -> Alignment.CenterStart
            ClockPosition.RIGHT -> Alignment.CenterEnd
        }

        val clockPadding = when (settings.clockPosition) {
            ClockPosition.TOP_CENTER -> Modifier.padding(top = 56.dp, bottom = 120.dp)
            ClockPosition.LEFT -> Modifier.padding(start = 52.dp, bottom = 100.dp)
            ClockPosition.RIGHT -> Modifier.padding(end = 52.dp, bottom = 100.dp)
            ClockPosition.CENTER -> Modifier.padding(bottom = 110.dp)
        }

        ClockWidget(
            settings = settings,
            modifier = Modifier
                .align(clockAlignment)
                .then(clockPadding)
        )

        val santaAlignment = when (settings.santaPosition) {
            SantaPosition.BOTTOM_RIGHT -> Alignment.BottomEnd
            SantaPosition.TOP_RIGHT -> Alignment.TopEnd
            SantaPosition.BOTTOM_LEFT -> Alignment.BottomStart
        }

        val santaPadding = when (settings.santaPosition) {
            SantaPosition.BOTTOM_RIGHT -> Modifier.padding(end = 36.dp, bottom = 136.dp)
            SantaPosition.TOP_RIGHT -> Modifier.padding(end = 44.dp, top = 96.dp)
            SantaPosition.BOTTOM_LEFT -> Modifier.padding(start = 36.dp, bottom = 136.dp)
        }

        SantaWidget(
            visible = settings.showSanta,
            modifier = Modifier
                .align(santaAlignment)
                .then(santaPadding)
        )

        AppDock(
            dockApps = dockApps,
            iconSizeDp = settings.dockIconSizeDp,
            dockOpacity = settings.dockOpacity,
            accentColor = accent,
            onLaunchApp = onLaunchApp,
            onOpenAllApps = onOpenAllApps,
            onOpenLauncherSettings = onOpenSettings,
            onOpenTvSettings = onOpenTvSettings,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp, start = 32.dp, end = 32.dp)
        )
    }
}
