package com.valstudio.tv.ui.screens

import androidx.compose.foundation.background
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import com.valstudio.tv.ui.components.SnowEffect
import com.valstudio.tv.ui.components.SantaHat
import com.valstudio.tv.ui.components.isSantaSeason
import com.valstudio.tv.ui.components.NewYearCountdown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import com.valstudio.tv.ui.components.YearCalendarDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.valstudio.tv.ui.components.AppActionsDialog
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
import com.valstudio.tv.data.system.TvInputEntry
import com.valstudio.tv.ui.components.AppDock
import com.valstudio.tv.ui.components.InputsDialog
import com.valstudio.tv.ui.components.QuickSettingsDialog
import com.valstudio.tv.ui.components.SettingsPill
import androidx.compose.foundation.layout.Column as ColumnLayout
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
    onOpenTvSettings: () -> Unit,
    onListInputs: () -> List<TvInputEntry>,
    onOpenInput: (TvInputEntry) -> Unit,
    onOpenLiveTv: () -> Unit,
    onOpenWeatherSettings: () -> Unit,
    onOpenNetworkSettings: () -> Unit,
    onRemoveFromDock: (AppInfo) -> Unit,
    onMoveInDock: (String, Int) -> Unit,
    onUninstall: (AppInfo) -> Unit
) {
    val accent = Color(settings.accentColorHex)
    val context = LocalContext.current
    var menuApp by remember { mutableStateOf<AppInfo?>(null) }
    var movingPackage by remember { mutableStateOf<String?>(null) }
    var showYear by remember { mutableStateOf(false) }
    var showQuick by remember { mutableStateOf(false) }
    var inputsList by remember { mutableStateOf<List<TvInputEntry>?>(null) }
    val dockFocus = remember { FocusRequester() }
    // при входе на главный экран фокус сразу на нижней панели, а виджеты сверху достижимы стрелкой вверх
    LaunchedEffect(Unit) { runCatching { dockFocus.requestFocus() } }

    BackHandler(enabled = movingPackage != null) { movingPackage = null }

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

        // снегопад: один лёгкий слой поверх обоев, уходит вместе с главным экраном
        if (settings.snowEffect) {
            SnowEffect()
        }

        if (settings.showCalendar) {
            CalendarWidget(
                onClick = { showYear = true },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    // центр календаря на одной линии с плашкой часов
                    .padding(start = 26.dp, bottom = 136.dp)
            )
        }

        if (settings.showWeather) {
            WeatherWidget(
                weather = weather,
                onClick = onOpenWeatherSettings,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 32.dp)
            )
        }

        // шестерёнка слева сверху, Wi-Fi справа сверху: зеркально, плашки одного размера
        SettingsPill(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 40.dp, top = 32.dp)
                .width(106.dp),
            onClick = { showQuick = true }
        )

        NetworkStatus(
            networkState = networkState,
            showWifi = settings.showWifiIndicator,
            showVpn = settings.showVpnIndicator,
            onClick = onOpenNetworkSettings,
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

        // когда включён таймер «До Нового года», блок часов поднимаем, чтобы часы остались на прежнем месте
        val timerShift = if (settings.showNewYearTimer && settings.showClock) 66.dp else 0.dp
        val clockPadding = when (settings.clockPosition) {
            ClockPosition.TOP_CENTER -> Modifier.padding(top = 124.dp, bottom = 120.dp)
            ClockPosition.LEFT -> Modifier.padding(start = 52.dp, bottom = 100.dp - timerShift)
            ClockPosition.RIGHT -> Modifier.padding(end = 52.dp, bottom = 100.dp - timerShift)
            ClockPosition.CENTER -> Modifier.padding(bottom = 110.dp - timerShift)
        }

        // шапка Санты на плашке часов: до 8 января включительно, дальше исчезает сама
        val santaSeason by produceState(initialValue = isSantaSeason()) {
            while (true) {
                delay(60_000L)
                value = isSantaSeason()
            }
        }

        if (settings.showClock || settings.showNewYearTimer) {
            Column(
                modifier = Modifier
                    .align(clockAlignment)
                    .then(clockPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (settings.showClock) {
                    Box {
                        ClockWidget(settings = settings)
                        if (santaSeason) {
                            SantaHat(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 16.dp, y = (-76).dp)
                                    .size(width = 124.dp, height = 100.dp)
                            )
                        }
                    }
                }
                if (settings.showNewYearTimer) {
                    if (settings.showClock) Spacer(modifier = Modifier.height(10.dp))
                    NewYearCountdown()
                }
            }
        }

        AppDock(
            dockApps = dockApps,
            iconSizeDp = settings.dockIconSizeDp,
            dockOpacity = settings.dockOpacity,
            glassTiles = settings.glassIconTiles,
            accentColor = accent,
            movingPackage = movingPackage,
            firstTileFocus = dockFocus,
            onLaunchApp = onLaunchApp,
            onLongPressApp = { app -> menuApp = app },
            onMoveStep = { delta -> movingPackage?.let { onMoveInDock(it, delta) } },
            onMoveDone = { movingPackage = null },
            onOpenAllApps = onOpenAllApps,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp, start = 32.dp, end = 32.dp)
        )

        if (showQuick) {
            QuickSettingsDialog(
                onLauncherSettings = { showQuick = false; onOpenSettings() },
                onTvSettings = { showQuick = false; onOpenTvSettings() },
                onInputs = {
                    val list = onListInputs()
                    showQuick = false
                    if (list.isEmpty()) onOpenTvSettings() else inputsList = list
                },
                onLiveTv = { showQuick = false; onOpenLiveTv() },
                onDismiss = { showQuick = false }
            )
        }

        inputsList?.let { list ->
            InputsDialog(
                inputs = list,
                onPick = { inputsList = null; onOpenInput(it) },
                onDismiss = { inputsList = null }
            )
        }

        if (showYear) {
            YearCalendarDialog(onDismiss = { showYear = false })
        }

        menuApp?.let { app ->
            AppActionsDialog(
                app = app,
                accentColor = accent,
                onMove = {
                    menuApp = null
                    movingPackage = app.packageName
                    Toast.makeText(context, "Стрелки ← → двигают приложение, OK — готово", Toast.LENGTH_LONG).show()
                },
                onRemoveFromDock = {
                    menuApp = null
                    onRemoveFromDock(app)
                },
                onUninstall = {
                    menuApp = null
                    onUninstall(app)
                },
                onDismiss = { menuApp = null }
            )
        }
    }
    }
}
