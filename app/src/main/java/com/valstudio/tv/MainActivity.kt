package com.valstudio.tv

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.valstudio.tv.data.model.LauncherSettings
import com.valstudio.tv.data.model.ScreenRoute
import com.valstudio.tv.data.model.WeatherState
import com.valstudio.tv.data.repository.AppRepository
import com.valstudio.tv.data.repository.SettingsRepository
import com.valstudio.tv.data.repository.WeatherRepository
import com.valstudio.tv.data.system.NetworkStatusMonitor
import com.valstudio.tv.data.update.AppUpdater
import com.valstudio.tv.data.update.UpdateState
import com.valstudio.tv.data.system.TvSystemSettingsHelper
import com.valstudio.tv.data.system.WallpaperManagerHelper
import com.valstudio.tv.ui.screens.AppDrawerScreen
import com.valstudio.tv.ui.screens.HomeScreen
import com.valstudio.tv.ui.screens.SettingsScreen
import com.valstudio.tv.ui.screens.SettingsSection
import com.valstudio.tv.ui.theme.ValStudioTvTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var settingsRepository: SettingsRepository
    private lateinit var appRepository: AppRepository
    private lateinit var weatherRepository: WeatherRepository
    private lateinit var appUpdater: AppUpdater
    private lateinit var networkMonitor: NetworkStatusMonitor
    private lateinit var wallpaperHelper: WallpaperManagerHelper
    private lateinit var tvSettingsHelper: TvSystemSettingsHelper

    // Lifted out of composition so that the Home button can reset the screen from onNewIntent.
    private val routeState = mutableStateOf(ScreenRoute.HOME)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersiveTvMode()

        settingsRepository = SettingsRepository(applicationContext)
        appRepository = AppRepository(applicationContext)
        weatherRepository = WeatherRepository(applicationContext)
        appUpdater = AppUpdater(applicationContext)
        networkMonitor = NetworkStatusMonitor(applicationContext)
        wallpaperHelper = WallpaperManagerHelper(applicationContext)
        tvSettingsHelper = TvSystemSettingsHelper(applicationContext)

        setContent {
            val scope = rememberCoroutineScope()
            val settings by settingsRepository.settingsFlow.collectAsState(initial = LauncherSettings())
            val cachedWeather by settingsRepository.cachedWeatherFlow.collectAsState(initial = null)
            val installedApps by appRepository.observeInstalledApps().collectAsState(initial = emptyList())
            val networkState by networkMonitor.observeNetworkState().collectAsState(
                initial = com.valstudio.tv.data.model.NetworkState()
            )

            var currentRoute by routeState
            var weatherState by remember { mutableStateOf(WeatherState()) }
            var showHomeDialog by remember { mutableStateOf(false) }
            var updateState by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }
            var showUpdateDialog by remember { mutableStateOf(false) }
            var showUpdateProgress by remember { mutableStateOf(false) }
            var settingsStart by remember { mutableStateOf(SettingsSection.APPEARANCE) }
            var showInstallPermissionDialog by remember { mutableStateOf(false) }

            val wallpaperPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    scope.launch {
                        val savedPath = wallpaperHelper.importCustomWallpaper(uri)
                        if (savedPath != null) {
                            settingsRepository.updateSettings { it.copy(customWallpaperPath = savedPath) }
                        }
                    }
                }
            }

            val locationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    val coords = weatherRepository.getLastKnownCoordinates()
                    if (coords != null) {
                        scope.launch {
                            settingsRepository.updateSettings {
                                it.copy(weatherCity = "Моё местоположение", weatherLat = coords.first, weatherLon = coords.second)
                            }
                        }
                    }
                } else {
                    Toast.makeText(this, "Разрешение на геолокацию не предоставлено", Toast.LENGTH_SHORT).show()
                }
            }

            suspend fun refreshWeatherNow() {
                if (!settings.showWeather) return
                val result = weatherRepository.fetchCurrentWeather(
                    cityName = settings.weatherCity,
                    lat = settings.weatherLat,
                    lon = settings.weatherLon
                )
                result.onSuccess { fresh ->
                    weatherState = fresh
                    settingsRepository.cacheWeather(fresh)
                }.onFailure {
                    cachedWeather?.let { weatherState = it }
                }
            }

            // Read the saved value directly: the collected state starts with defaults
            // (prompt "not dismissed"), which would flash the dialog on every launch.
            LaunchedEffect(Unit) {
                val saved = settingsRepository.settingsFlow.first()
                if (!saved.homeSetupPromptDismissed && !tvSettingsHelper.isDefaultHomeLauncher()) {
                    showHomeDialog = true
                }
            }

            LaunchedEffect(settings.showWeather, settings.weatherCity, settings.weatherLat, settings.weatherLon) {
                if (!settings.showWeather) return@LaunchedEffect
                while (true) {
                    refreshWeatherNow()
                    delay(30 * 60 * 1000L)
                }
            }

            fun checkForUpdate(announce: Boolean) {
                val busy = updateState is UpdateState.Checking ||
                    updateState is UpdateState.Downloading ||
                    updateState is UpdateState.Installing
                if (busy) return
                scope.launch {
                    updateState = UpdateState.Checking
                    appUpdater.checkForUpdate()
                        .onSuccess { info ->
                            if (info == null) {
                                updateState = UpdateState.UpToDate(BuildConfig.VERSION_NAME)
                            } else {
                                updateState = UpdateState.Available(info)
                                if (announce) showUpdateDialog = true
                            }
                        }
                        .onFailure {
                            updateState = UpdateState.Error("Не удалось проверить (нет связи с GitHub)")
                        }
                }
            }

            fun installUpdate(info: com.valstudio.tv.data.update.UpdateInfo) {
                // Без разрешения «установка из неизвестных источников» система молча отклоняет установку.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    !this@MainActivity.packageManager.canRequestPackageInstalls()
                ) {
                    showInstallPermissionDialog = true
                    return
                }
                showUpdateProgress = true
                scope.launch {
                    updateState = UpdateState.Downloading(0)
                    appUpdater.downloadAndInstall(info) { percent ->
                        updateState = UpdateState.Downloading(percent)
                    }.onSuccess {
                        updateState = UpdateState.Installing
                    }.onFailure { error ->
                        updateState = UpdateState.Error(
                            "${error.javaClass.simpleName}: ${error.message ?: "не удалось установить обновление"}"
                        )
                    }
                }
            }

            fun openUnknownSourcesSettings() {
                val direct = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${this@MainActivity.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val opened = runCatching { startActivity(direct) }.isSuccess ||
                    runCatching {
                        startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }.isSuccess
                if (!opened) {
                    Toast.makeText(
                        this@MainActivity,
                        "Откройте: Настройки ТВ → Безопасность → Неизвестные источники → VAL STUDIO TV",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            // Look for a new release a few seconds after launch, without blocking the home screen.
            // При включении ТВ сеть часто поднимается не сразу, поэтому ждём интернет и повторяем попытки.
            var autoCheckDone by remember { mutableStateOf(false) }
            var autoChecking by remember { mutableStateOf(false) }

            suspend fun autoCheckUpdates() {
                if (autoCheckDone || autoChecking) return
                autoChecking = true
                try {
                    val saved = settingsRepository.settingsFlow.first()
                    if (!saved.autoUpdateCheck) {
                        autoCheckDone = true
                        return
                    }
                    repeat(4) {
                        checkForUpdate(announce = true)
                        delay(300)
                        while (updateState is UpdateState.Checking) delay(300)
                        if (updateState !is UpdateState.Error) {
                            autoCheckDone = true
                            return
                        }
                        delay(20_000)
                    }
                } finally {
                    autoChecking = false
                }
            }

            LaunchedEffect(networkState.hasInternet) {
                if (networkState.hasInternet) {
                    delay(3000)
                    autoCheckUpdates()
                }
            }
            LaunchedEffect(Unit) {
                delay(20_000)
                autoCheckUpdates()
            }

            val dockApps = remember(installedApps, settings.dockPackages) {
                if (settings.dockPackages.isEmpty()) {
                    installedApps.take(6)
                } else {
                    settings.dockPackages.mapNotNull { pkg -> installedApps.find { it.packageName == pkg } }
                }
            }

            val dockPackageNames = dockApps.map { it.packageName }

            fun toggleDock(packageName: String) {
                scope.launch {
                    settingsRepository.updateSettings { current ->
                        // While the stored list is empty the dock shows the first apps by default;
                        // start from what the user actually sees so one tap doesn't wipe the rest.
                        val base = if (current.dockPackages.isEmpty()) dockPackageNames else current.dockPackages
                        val updated = if (base.contains(packageName)) base - packageName else base + packageName
                        current.copy(dockPackages = updated)
                    }
                }
            }

            fun moveDock(packageName: String, delta: Int) {
                scope.launch {
                    settingsRepository.updateSettings { current ->
                        val base = (if (current.dockPackages.isEmpty()) dockPackageNames else current.dockPackages).toMutableList()
                        val from = base.indexOf(packageName)
                        val to = from + delta
                        if (from < 0 || to !in base.indices) {
                            current
                        } else {
                            base.removeAt(from)
                            base.add(to, packageName)
                            current.copy(dockPackages = base)
                        }
                    }
                }
            }

            // A launcher must never close on Back: return to the home screen instead.
            BackHandler(enabled = true) {
                currentRoute = ScreenRoute.HOME
            }

            ValStudioTvTheme(accentColor = Color(settings.accentColorHex)) {
                when (currentRoute) {
                    ScreenRoute.HOME -> HomeScreen(
                        settings = settings,
                        dockApps = dockApps,
                        weather = weatherState,
                        networkState = networkState,
                        onLaunchApp = { app ->
                            if (!appRepository.launchApp(app.packageName)) {
                                Toast.makeText(this, "Не удалось запустить ${app.label}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onOpenAllApps = { currentRoute = ScreenRoute.APP_DRAWER },
                        onOpenSettings = {
                            settingsStart = SettingsSection.APPEARANCE
                            currentRoute = ScreenRoute.SETTINGS
                        },
                        onOpenWeatherSettings = {
                            settingsStart = SettingsSection.WEATHER
                            currentRoute = ScreenRoute.SETTINGS
                        },
                        onOpenNetworkSettings = {
                            if (!tvSettingsHelper.openWifiSettings() && !tvSettingsHelper.openSystemSettings()) {
                                Toast.makeText(this, "Настройки сети недоступны", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onRemoveFromDock = { app -> toggleDock(app.packageName) },
                        onMoveInDock = { pkg, delta -> moveDock(pkg, delta) },
                        onUninstall = { app ->
                            val started = runCatching {
                                startActivity(
                                    Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.packageName}"))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }.isSuccess
                            if (!started) {
                                Toast.makeText(this, "Не удалось открыть удаление ${app.label}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onOpenTvSettings = {
                            if (!tvSettingsHelper.openSystemSettings()) {
                                Toast.makeText(this, "Системные настройки недоступны", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )

                    ScreenRoute.APP_DRAWER -> AppDrawerScreen(
                        settings = settings,
                        apps = installedApps,
                        dockPackages = dockPackageNames,
                        accentColor = Color(settings.accentColorHex),
                        onLaunchApp = { app -> appRepository.launchApp(app.packageName) },
                        onToggleDock = { app -> toggleDock(app.packageName) },
                        onBack = { currentRoute = ScreenRoute.HOME }
                    )

                    ScreenRoute.SETTINGS -> SettingsScreen(
                        initialSection = settingsStart,
                        settings = settings,
                        installedApps = installedApps,
                        dockPackages = dockPackageNames,
                        onToggleDockApp = { pkg -> toggleDock(pkg) },
                        onUpdateSettings = { transform ->
                            scope.launch { settingsRepository.updateSettings(transform) }
                        },
                        onPickCustomWallpaper = {
                            wallpaperPickerLauncher.launch(arrayOf("image/*"))
                        },
                        onResetWallpaper = {
                            wallpaperHelper.clearCustomWallpaper(settings.customWallpaperPath)
                            scope.launch {
                                settingsRepository.updateSettings { it.copy(customWallpaperPath = null) }
                            }
                        },
                        onRefreshWeather = {
                            scope.launch { refreshWeatherNow() }
                        },
                        onRequestLocationWeather = {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                        onOpenTvSettings = { tvSettingsHelper.openSystemSettings() },
                        onOpenWifiSettings = { tvSettingsHelper.openWifiSettings() },
                        onOpenAppsSettings = { tvSettingsHelper.openAppsSettings() },
                        onOpenDeviceInfo = { tvSettingsHelper.openDeviceInfoSettings() },
                        onSetHomeLauncher = { tvSettingsHelper.openHomeLauncherPicker() },
                        onResetAllSettings = {
                            scope.launch { settingsRepository.resetAll() }
                        },
                        updateState = updateState,
                        onCheckUpdate = { checkForUpdate(announce = false) },
                        onInstallUpdate = {
                            (updateState as? UpdateState.Available)?.let { installUpdate(it.info) }
                        },
                        onSearchCities = { query -> weatherRepository.searchCities(query) },
                        onBack = { currentRoute = ScreenRoute.HOME }
                    )
                }

                val availableUpdate = updateState as? UpdateState.Available
                if (showUpdateDialog && availableUpdate != null) {
                    AlertDialog(
                        onDismissRequest = { showUpdateDialog = false },
                        title = { Text("Доступно обновление ${availableUpdate.info.versionName}") },
                        text = {
                            Text(
                                "Сейчас установлена версия ${BuildConfig.VERSION_NAME}. Скачать и установить новую? Загрузка займёт меньше минуты, потом Android попросит подтвердить установку."
                            )
                        },
                        confirmButton = {
                            Button(onClick = {
                                showUpdateDialog = false
                                installUpdate(availableUpdate.info)
                            }) {
                                Text("Обновить")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showUpdateDialog = false }) {
                                Text("Позже")
                            }
                        }
                    )
                }

                if (showInstallPermissionDialog) {
                    AlertDialog(
                        onDismissRequest = { showInstallPermissionDialog = false },
                        title = { Text("Нужно разрешение на установку") },
                        text = {
                            Text(
                                "Android не даёт лаунчеру ставить обновления, пока вы это не разрешите. Нажмите «Открыть настройки» и включите разрешение для VAL STUDIO TV. Потом вернитесь и нажмите «Обновить» ещё раз. Если окно настроек не открылось: Настройки ТВ → Безопасность и ограничения → Неизвестные источники → VAL STUDIO TV."
                            )
                        },
                        confirmButton = {
                            Button(onClick = {
                                showInstallPermissionDialog = false
                                openUnknownSourcesSettings()
                            }) { Text("Открыть настройки") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showInstallPermissionDialog = false }) { Text("Закрыть") }
                        }
                    )
                }

                if (showUpdateProgress) {
                    val st = updateState
                    AlertDialog(
                        onDismissRequest = { if (st !is UpdateState.Downloading) showUpdateProgress = false },
                        title = {
                            Text(
                                when (st) {
                                    is UpdateState.Downloading -> "Скачиваю обновление…"
                                    UpdateState.Installing -> "Подтвердите установку"
                                    is UpdateState.Error -> "Не получилось обновиться"
                                    else -> "Обновление"
                                }
                            )
                        },
                        text = {
                            Text(
                                when (st) {
                                    is UpdateState.Downloading -> "Загружено ${st.percent}%"
                                    UpdateState.Installing -> "Файл скачан. Сейчас Android покажет окно установки — нажмите «Установить»."
                                    is UpdateState.Error -> st.message
                                    else -> ""
                                }
                            )
                        },
                        confirmButton = {
                            if (st !is UpdateState.Downloading) {
                                TextButton(onClick = { showUpdateProgress = false }) { Text("Закрыть") }
                            }
                        }
                    )
                }

                if (showHomeDialog) {
                    AlertDialog(
                        onDismissRequest = { showHomeDialog = false },
                        title = { Text("Назначить VAL STUDIO TV домашним экраном") },
                        text = {
                            Text(
                                "Чтобы лаунчер открывался автоматически при включении телевизора и по кнопке Home, выберите VAL STUDIO TV в системном диалоге выбора домашнего приложения."
                            )
                        },
                        confirmButton = {
                            Button(onClick = {
                                showHomeDialog = false
                                scope.launch {
                                    settingsRepository.updateSettings { it.copy(homeSetupPromptDismissed = true) }
                                }
                                tvSettingsHelper.openHomeLauncherPicker()
                            }) {
                                Text("Выбрать")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                showHomeDialog = false
                                scope.launch {
                                    settingsRepository.updateSettings { it.copy(homeSetupPromptDismissed = true) }
                                }
                            }) {
                                Text("Позже")
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Home button pressed while the launcher is already running (singleTask).
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            routeState.value = ScreenRoute.HOME
        }
    }

    private fun enableImmersiveTvMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
