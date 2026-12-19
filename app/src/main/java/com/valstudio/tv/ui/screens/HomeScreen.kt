package com.valstudio.tv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.valstudio.tv.data.model.AppInfo
import com.valstudio.tv.data.model.ClockPosition
import com.valstudio.tv.data.model.LauncherSettings
import com.valstudio.tv.data.model.NetworkState
import com.valstudio.tv.data.model.WeatherState
import com.valstudio.tv.ui.components.AppDock
import com.valstudio.tv.ui.components.CalendarWidget
import com.valstudio.tv.ui.components.LocalPanelAlpha
import com.valstudio.tv.ui.components.ClockWidget
import com.valstudio.tv.ui.components.NetworkStatus
import com.valstudio.tv.ui.components.SeasonalWallpaper
import com.valstudio.tv.ui.components.WeatherWidget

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

    CompositionLocalProvider(LocalPanelAlpha provides settings.dockOpacity) {
    Box(modifier = Modifier.fillMaxSize()) {
        SeasonalWallpaper(settings)

        // лёгкие затемнения сверху и снизу, чтобы текст и панель читались на любых обоях
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.28f),
                            Color.Black.copy(alpha = 0.04f),
                            Color.Black.copy(alpha = 0.10f),
                            Color.Black.copy(alpha = 0.50f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 40.dp, top = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (settings.showWeather) {
                WeatherWidget(weather = weather)
            }
            if (settings.showCalendar) {
                CalendarWidget()
            }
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
                .padding(bottom = 24.dp, start = 32.dp, end = 32.dp)
        )
    }
    }
}
