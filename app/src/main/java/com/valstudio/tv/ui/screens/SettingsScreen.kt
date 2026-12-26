package com.valstudio.tv.ui.screens

import com.valstudio.tv.ui.components.navThrottle
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.valstudio.tv.data.repository.CityOption
import com.valstudio.tv.data.update.UpdateState
import kotlinx.coroutines.delay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.input.key.onPreviewKeyEvent
import com.valstudio.tv.ui.components.QrDialog
import com.valstudio.tv.ui.components.CoffeeButton
import com.valstudio.tv.ui.components.CoffeeDialog
import com.valstudio.tv.ui.components.SeasonalWallpaper
import com.valstudio.tv.ui.components.glass3D
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.valstudio.tv.BuildConfig
import com.valstudio.tv.R
import com.valstudio.tv.data.model.AppInfo
import com.valstudio.tv.data.model.ClockFont
import com.valstudio.tv.data.model.ClockPosition
import com.valstudio.tv.data.model.LauncherSettings
import com.valstudio.tv.data.model.WallpaperPreset

enum class SettingsSection(val title: String) {
    APPEARANCE("Внешний вид и обои"),
    CLOCK("Часы и дата"),
    WEATHER("Погода"),
    DOCK("Панель приложений"),
    INDICATORS("Системные индикаторы"),
    TV_SETTINGS("Настройки телевизора"),
    SYSTEM("Система"),
    UPDATE("Обновление приложения"),
    ABOUT("О приложении")
}

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    installedApps: List<AppInfo>,
    dockPackages: List<String>,
    onToggleDockApp: (String) -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onResetWallpaper: () -> Unit,
    onRefreshWeather: () -> Unit,
    onRequestLocationWeather: () -> Unit,
    onOpenTvSettings: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenAppsSettings: () -> Unit,
    onOpenDeviceInfo: () -> Unit,
    onSetHomeLauncher: () -> Unit,
    onResetAllSettings: () -> Unit,
    updateState: UpdateState,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: () -> Unit,
    onSearchCities: suspend (String) -> List<CityOption>,
    onBack: () -> Unit,
    initialSection: SettingsSection = SettingsSection.APPEARANCE
) {
    var activeSection by remember { mutableStateOf(initialSection) }
    val accent = Color(settings.accentColorHex)
    val context = LocalContext.current
    var showCitySearch by remember { mutableStateOf(false) }
    var qrInfo by remember { mutableStateOf<QrInfo?>(null) }
    var showCoffee by remember { mutableStateOf(false) }

    val rightScroll = rememberScrollState()
    val rightScope = rememberCoroutineScope()
    val rightFocus = LocalFocusManager.current
    Box(modifier = Modifier.fillMaxSize()) {
    SeasonalWallpaper(settings)
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(36.dp),
        horizontalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        Column(
            modifier = Modifier
                .width(280.dp)
                .fillMaxHeight()
                .glass3D(cornerRadius = 28.dp, elevation = 24.dp, tint = 0.72f)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Настройки VAL STUDIO TV",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SettingsSection.entries.forEach { section ->
                    TvOptionRow(
                        title = section.title,
                        selected = activeSection == section,
                        accentColor = accent,
                        onClick = { activeSection = section }
                    )
                }
            }

            TvOptionRow(
                title = "На главный экран",
                selected = false,
                accentColor = accent,
                onClick = onBack
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .glass3D(cornerRadius = 28.dp, elevation = 24.dp, tint = 0.72f)
                .padding(28.dp)
                .onPreviewKeyEvent { e ->
                    // стрелка вверх/вниз на крайнем пункте: фокус двигаться некуда, поэтому докручиваем панель до края сами
                    if (e.type == KeyEventType.KeyDown && (e.key == Key.DirectionUp || e.key == Key.DirectionDown)) {
                        val up = e.key == Key.DirectionUp
                        if (!rightFocus.moveFocus(if (up) FocusDirection.Up else FocusDirection.Down)) {
                            rightScope.launch {
                                rightScroll.animateScrollTo(if (up) 0 else rightScroll.maxValue)
                            }
                        }
                        true
                    } else false
                }
                .verticalScroll(rightScroll),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = activeSection.title,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold
            )

            when (activeSection) {
                SettingsSection.APPEARANCE -> {
                    Text(text = "Встроенные обои", color = Color(0xFF94A3B8), fontSize = 14.sp)
                    WallpaperPreset.entries.forEach { preset ->
                        TvActionItem(
                            title = preset.title,
                            value = if (settings.customWallpaperPath == null && settings.wallpaperPreset == preset) "Выбрано" else "",
                            accentColor = accent,
                            onClick = {
                                onUpdateSettings { it.copy(wallpaperPreset = preset, customWallpaperPath = null) }
                            }
                        )
                    }
                    TvActionItem(
                        title = "Выбрать изображение с устройства",
                        value = if (settings.customWallpaperPath != null) "Установлено" else "Обзор",
                        accentColor = accent,
                        onClick = onPickCustomWallpaper
                    )
                    TvActionItem(
                        title = "Вернуть стандартные обои",
                        value = "Сброс",
                        accentColor = accent,
                        onClick = onResetWallpaper
                    )
                    TvStepperItem(
                        title = "Затемнение плашек (0% — прозрачные, 100% — чёрные)",
                        percent = Math.round(settings.dockOpacity * 100f),
                        accentColor = accent,
                        onChange = { p -> onUpdateSettings { it.copy(dockOpacity = p / 100f) } }
                    )
                    TvActionItem(
                        title = "Стеклянные плашки под значками (панель и «Все приложения»)",
                        value = if (settings.glassIconTiles) "Вкл" else "Выкл",
                        accentColor = accent,
                        onClick = { onUpdateSettings { it.copy(glassIconTiles = !it.glassIconTiles) } }
                    )
                    TvActionItem(
                        title = "Падающий снег на главном экране",
                        value = if (settings.snowEffect) "Вкл" else "Выкл",
                        accentColor = accent,
                        onClick = { onUpdateSettings { it.copy(snowEffect = !it.snowEffect) } }
                    )
                }

                SettingsSection.CLOCK -> {
                    TvActionItem(
                        title = "Часы на главном экране",
                        value = if (settings.showClock) "Вкл" else "Выкл",
                        accentColor = accent,
                        onClick = { onUpdateSettings { it.copy(showClock = !it.showClock) } }
                    )
                    TvActionItem(
                        title = "Календарь на главном экране",
                        value = if (settings.showCalendar) "Вкл" else "Выкл",
                        accentColor = accent,
                        onClick = { onUpdateSettings { it.copy(showCalendar = !it.showCalendar) } }
                    )
                    TvActionItem(
                        title = "Плашка с таймером под часами (Новый год / лето)",
                        value = if (settings.showNewYearTimer) "Вкл" else "Выкл",
                        accentColor = accent,
                        onClick = { onUpdateSettings { it.copy(showNewYearTimer = !it.showNewYearTimer) } }
                    )
                    TvActionItem(
                        title = "Размер часов",
                        value = "${settings.clockSizeSp.toInt()} sp",
                        accentColor = accent,
                        onClick = {
                            val next = if (settings.clockSizeSp >= 108f) 64f else settings.clockSizeSp + 12f
                            onUpdateSettings { it.copy(clockSizeSp = next) }
                        }
                    )
                    TvActionItem(
                        title = "Шрифт часов",
                        value = settings.clockFont.label,
                        accentColor = accent,
                        onClick = {
                            val entries = ClockFont.entries
                            val next = entries[(entries.indexOf(settings.clockFont) + 1) % entries.size]
                            onUpdateSettings { it.copy(clockFont = next) }
                        }
                    )
                    TvActionItem(
                        title = "Формат времени",
                        value = if (settings.is24HourFormat) "24 часа" else "12 часов",
                        accentColor = accent,
                        onClick = { onUpdateSettings { it.copy(is24HourFormat = !it.is24HourFormat) } }
                    )
                    TvActionItem(
                        title = "Показывать секунды",
                        value = if (settings.showSeconds) "Да" else "Нет",
                        accentColor = accent,
                        onClick = { onUpdateSettings { it.copy(showSeconds = !it.showSeconds) } }
                    )
                    TvActionItem(
                        title = "Положение часов на экране",
                        value = settings.clockPosition.label,
                        accentColor = accent,
                        onClick = {
                            val entries = ClockPosition.entries
                            val next = entries[(entries.indexOf(settings.clockPosition) + 1) % entries.size]
                            onUpdateSettings { it.copy(clockPosition = next) }
                        }
                    )
                    TvActionItem(
                        title = "Прозрачность часов",
                        value = "${(settings.clockOpacity * 100).toInt()}%",
                        accentColor = accent,
                        onClick = {
                            val next = if (settings.clockOpacity <= 0.55f) 0.96f else settings.clockOpacity - 0.15f
                            onUpdateSettings { it.copy(clockOpacity = next) }
                        }
                    )
                }

                SettingsSection.WEATHER -> {
                    TvActionItem(
                        title = "Найти свой город",
                        value = "Сейчас: ${settings.weatherCity}",
                        accentColor = accent,
                        onClick = { showCitySearch = true }
                    )
                    TvActionItem(
                        title = "Виджет погоды",
                        value = if (settings.showWeather) "Включён" else "Отключён",
                        accentColor = accent,
                        onClick = { onUpdateSettings { it.copy(showWeather = !it.showWeather) } }
                    )
                    val presets = listOf(
                        Triple("Москва", 55.7558, 37.6173),
                        Triple("Санкт-Петербург", 59.9311, 30.3609),
                        Triple("Екатеринбург", 56.8389, 60.6057),
                        Triple("Казань", 55.7961, 49.1064),
                        Triple("Новосибирск", 55.0084, 82.9357)
                    )
                    presets.forEach { (city, lat, lon) ->
                        TvActionItem(
                            title = city,
                            value = if (settings.weatherCity == city) "Текущий" else "",
                            accentColor = accent,
                            onClick = {
                                onUpdateSettings {
                                    it.copy(weatherCity = city, weatherLat = lat, weatherLon = lon)
                                }
                            }
                        )
                    }
                    TvActionItem(
                        title = "Определить по местоположению",
                        value = "GPS / Сеть",
                        accentColor = accent,
                        onClick = onRequestLocationWeather
                    )
                    TvActionItem(
                        title = "Обновить погоду сейчас",
                        value = "Open-Meteo",
                        accentColor = accent,
                        onClick = onRefreshWeather
                    )
                }

                SettingsSection.DOCK -> {
                    TvActionItem(
                        title = "Размер иконок панели",
                        value = "${settings.dockIconSizeDp.toInt()} dp",
                        accentColor = accent,
                        onClick = {
                            val next = when {
                                settings.dockIconSizeDp < 60f -> 64f
                                settings.dockIconSizeDp < 74f -> 76f
                                else -> 52f
                            }
                            onUpdateSettings { it.copy(dockIconSizeDp = next) }
                        }
                    )
                    Text(
                        text = "Приложения в нижней панели (нажмите для добавления или удаления):",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp
                    )
                    installedApps.forEach { app ->
                        val inDock = dockPackages.contains(app.packageName)
                        TvActionItem(
                            title = app.label,
                            value = if (inDock) "В панели" else "Добавить",
                            accentColor = accent,
                            onClick = { onToggleDockApp(app.packageName) }
                        )
                    }
                }

                SettingsSection.INDICATORS -> {
                    TvActionItem(
                        title = "Показывать индикатор Wi-Fi",
                        value = if (settings.showWifiIndicator) "Вкл" else "Выкл",
                        accentColor = accent,
                        onClick = { onUpdateSettings { it.copy(showWifiIndicator = !it.showWifiIndicator) } }
                    )
                    TvActionItem(
                        title = "Показывать индикатор VPN",
                        value = if (settings.showVpnIndicator) "Вкл" else "Выкл",
                        accentColor = accent,
                        onClick = { onUpdateSettings { it.copy(showVpnIndicator = !it.showVpnIndicator) } }
                    )
                }

                SettingsSection.TV_SETTINGS -> {
                    TvActionItem(
                        title = "Системные настройки Android TV",
                        value = "Открыть",
                        accentColor = accent,
                        onClick = onOpenTvSettings
                    )
                    TvActionItem(
                        title = "Настройки Wi-Fi и сети",
                        value = "Открыть",
                        accentColor = accent,
                        onClick = onOpenWifiSettings
                    )
                    TvActionItem(
                        title = "Приложения на телевизоре",
                        value = "Открыть",
                        accentColor = accent,
                        onClick = onOpenAppsSettings
                    )
                    TvActionItem(
                        title = "Об устройстве",
                        value = "Открыть",
                        accentColor = accent,
                        onClick = onOpenDeviceInfo
                    )
                    TvActionItem(
                        title = "Назначить VAL STUDIO TV домашним экраном",
                        value = "Home",
                        accentColor = accent,
                        onClick = onSetHomeLauncher
                    )
                }

                SettingsSection.SYSTEM -> {
                    TvActionItem(
                        title = "Приложение",
                        value = "VAL STUDIO TV",
                        accentColor = accent,
                        onClick = {}
                    )
                    TvActionItem(
                        title = "Версия лаунчера",
                        value = BuildConfig.VERSION_NAME,
                        accentColor = accent,
                        onClick = {}
                    )
                    TvActionItem(
                        title = "Сбросить настройки лаунчера",
                        value = "Сброс",
                        accentColor = accent,
                        onClick = onResetAllSettings
                    )
                }

                SettingsSection.UPDATE -> {
                    TvActionItem(
                        title = "Установленная версия",
                        value = BuildConfig.VERSION_NAME,
                        accentColor = accent,
                        onClick = {}
                    )
                    val statusText = when (updateState) {
                        UpdateState.Idle -> "Нажмите для проверки"
                        UpdateState.Checking -> "Проверяем…"
                        is UpdateState.UpToDate -> "У вас последняя версия"
                        is UpdateState.Available -> "Доступна ${updateState.info.versionName}"
                        is UpdateState.Downloading -> "Загрузка ${updateState.percent}%"
                        UpdateState.Installing -> "Установка…"
                        is UpdateState.Error -> updateState.message
                    }
                    TvActionItem(
                        title = "Проверить обновления",
                        value = statusText,
                        accentColor = accent,
                        onClick = onCheckUpdate
                    )
                    if (updateState is UpdateState.Available) {
                        TvActionItem(
                            title = "Обновить до версии ${updateState.info.versionName}",
                            value = "Скачать и установить",
                            accentColor = accent,
                            onClick = onInstallUpdate
                        )
                        Text(
                            text = "Что нового:\n" + com.valstudio.tv.data.update.formatReleaseNotes(updateState.info.notes),
                            color = Color(0xFFCBD5E1),
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                    TvActionItem(
                        title = "Проверять обновления при запуске",
                        value = if (settings.autoUpdateCheck) "Вкл" else "Выкл",
                        accentColor = accent,
                        onClick = { onUpdateSettings { it.copy(autoUpdateCheck = !it.autoUpdateCheck) } }
                    )
                    Text(
                        text = "Обновление скачивается с GitHub (раздел Releases). В конце Android покажет окно установки — нажмите «Установить». Если система спросит разрешение на установку из этого приложения, включите его один раз. Настройки лаунчера при обновлении сохраняются.",
                        color = Color(0xFF64748B),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                SettingsSection.ABOUT -> {
                    Text(
                        text = "VAL STUDIO TV",
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Лаунчер для Android TV · версия ${BuildConfig.VERSION_NAME}",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Автор и разработчик",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                    Text(
                        text = "Александр Митин",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    TvLinkItem(
                        title = "GitHub",
                        value = "QR-код · github.com/rawiqa/VALStudioTV",
                        accentColor = accent,
                        showGithubLogo = true,
                        onClick = {
                            qrInfo = QrInfo(R.drawable.qr_github, "GitHub: VAL STUDIO TV", "Наведите камеру телефона на QR-код, чтобы открыть репозиторий", GITHUB_URL)
                        }
                    )
                    TvLinkItem(
                        title = "Почта",
                        value = EMAIL,
                        accentColor = accent,
                        onClick = {
                            openExternal(
                                context,
                                Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$EMAIL")),
                                EMAIL
                            )
                        }
                    )
                    TvLinkItem(
                        title = "Telegram",
                        value = "QR-код · t.me/rawiqa",
                        accentColor = accent,
                        onClick = {
                            qrInfo = QrInfo(R.drawable.qr_telegram, "Telegram автора", "Наведите камеру телефона на QR-код, чтобы написать мне в Telegram", TELEGRAM_URL)
                        }
                    )
                    Text(
                        text = "Другое приложение от автора",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 14.dp)
                    )
                    TvLinkItem(
                        title = "Lazybones — пульт для ТВ на телефон",
                        value = "Показать QR-код",
                        accentColor = accent,
                        onClick = {
                            qrInfo = QrInfo(R.drawable.qr_lazybones, "Lazybones — пульт для ТВ", "Наведите камеру телефона на QR-код, чтобы скачать пульт", LAZYBONES_URL)
                        }
                    )
                    Text(
                        text = "Бесплатный пульт для Smart TV. Нажмите, наведите камеру телефона на QR-код, и страница скачивания откроется на телефоне.",
                        color = Color(0xFF64748B),
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Идеи, ошибки и пожелания — пишите на почту или в Telegram. Лицензия MIT.",
                        color = Color(0xFF64748B),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Text(
                        text = "Поддержать автора",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 14.dp)
                    )
                    CoffeeButton(onClick = { showCoffee = true })
                }
            }
        }
    }
    }

    qrInfo?.let { info ->
        QrDialog(
            imageRes = info.imageRes,
            title = info.title,
            caption = info.caption,
            link = info.link,
            onDismiss = { qrInfo = null }
        )
    }

    if (showCoffee) {
        CoffeeDialog(onDismiss = { showCoffee = false })
    }

    if (showCitySearch) {
        CitySearchDialog(
            accentColor = accent,
            onSearch = onSearchCities,
            onSelect = { city ->
                onUpdateSettings {
                    it.copy(weatherCity = city.name, weatherLat = city.latitude, weatherLon = city.longitude)
                }
                showCitySearch = false
            },
            onDismiss = { showCitySearch = false }
        )
    }
}

@Composable
private fun TvOptionRow(
    title: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .then(if (focused) Modifier.border(2.dp, Color.White, RoundedCornerShape(14.dp)) else Modifier)
            .then(if (selected) Modifier.glass3D(cornerRadius = 14.dp, elevation = 0.dp, tint = 0.2f) else Modifier)
            .background(if (selected) accentColor.copy(alpha = 0.16f) else Color.Transparent)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = if (selected || focused) Color.White else Color(0xFFCBD5E1),
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

/** Строка с регулировкой: стрелки влево/вправо меняют значение на 5%, OK прибавляет 10% по кругу. */
@Composable
private fun TvStepperItem(
    title: String,
    percent: Int,
    accentColor: Color,
    onChange: (Int) -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionLeft -> { onChange((percent - 5).coerceIn(0, 100)); true }
                        Key.DirectionRight -> { onChange((percent + 5).coerceIn(0, 100)); true }
                        else -> false
                    }
                } else false
            }
            .onFocusChanged { focused = it.isFocused }
            .clickable { onChange(if (percent >= 100) 0 else (percent + 10).coerceAtMost(100)) }
            .then(if (focused) Modifier.border(2.dp, Color.White, RoundedCornerShape(14.dp)) else Modifier)
            .glass3D(cornerRadius = 14.dp, elevation = 0.dp, tint = 0.2f)
            .background(if (focused) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontSize = 15.sp)
            Text(
                text = "◀ ▶ — шаг 5%, OK — +10%",
                color = Color(0xFF64748B),
                fontSize = 12.sp
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.White.copy(alpha = 0.15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(percent / 100f)
                        .background(accentColor)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "$percent%", color = accentColor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TvActionItem(
    title: String,
    value: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .then(if (focused) Modifier.border(2.dp, Color.White, RoundedCornerShape(14.dp)) else Modifier)
            .glass3D(cornerRadius = 14.dp, elevation = 0.dp, tint = 0.2f)
            .background(if (focused) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, color = Color.White, fontSize = 15.sp)
        if (value.isNotEmpty()) {
            Text(text = value, color = accentColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

private const val GITHUB_URL = "https://github.com/rawiqa/VALStudioTV"
private const val TELEGRAM_URL = "https://t.me/rawiqa"
private data class QrInfo(
    @androidx.annotation.DrawableRes val imageRes: Int,
    val title: String,
    val caption: String,
    val link: String
)

private const val LAZYBONES_URL = "https://github.com/rawiqa/Lazybones/releases/latest"
private const val EMAIL = "rawiqa@gmail.com"

private fun openExternal(context: android.content.Context, intent: Intent, fallbackText: String) {
    try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        // На многих телевизорах нет браузера или почтового клиента — просто показываем адрес.
        Toast.makeText(context, fallbackText, Toast.LENGTH_LONG).show()
    }
}

@Composable
private fun TvLinkItem(
    title: String,
    value: String,
    accentColor: Color,
    showGithubLogo: Boolean = false,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
            .then(if (focused) Modifier.border(2.dp, Color.White, RoundedCornerShape(14.dp)) else Modifier)
            .glass3D(cornerRadius = 14.dp, elevation = 0.dp, tint = 0.2f)
            .background(if (focused) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showGithubLogo) {
                Image(
                    painter = painterResource(id = R.drawable.ic_github),
                    contentDescription = "GitHub",
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(text = title, color = Color.White, fontSize = 15.sp)
        }
        Text(text = value, color = accentColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun CitySearchDialog(
    accentColor: Color,
    onSearch: suspend (String) -> List<CityOption>,
    onSelect: (CityOption) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<CityOption>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var searched by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(query) {
        if (query.trim().length < 2) {
            results = emptyList()
            searched = false
            loading = false
            return@LaunchedEffect
        }
        loading = true
        delay(450)
        results = onSearch(query)
        searched = true
        loading = false
    }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (e: IllegalStateException) {
            // The field is not attached yet; the user can focus it manually.
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier.navThrottle()
                .width(680.dp)
                .glass3D(cornerRadius = 28.dp, elevation = 0.dp, tint = 0.9f)
                .padding(26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Поиск города",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Начните вводить название (от 2 букв). Когда найдёте нужный город — выберите его из списка.",
                color = Color(0xFF94A3B8),
                fontSize = 13.sp
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                placeholder = { Text("Например: Ухта", color = Color(0xFF64748B)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.moveFocus(FocusDirection.Down) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                    cursorColor = accentColor
                )
            )
            when {
                loading -> Text("Ищем…", color = Color(0xFF94A3B8), fontSize = 14.sp)
                searched && results.isEmpty() -> Text(
                    "Ничего не найдено. Попробуйте другое написание.",
                    color = Color(0xFF94A3B8),
                    fontSize = 14.sp
                )
            }
            results.forEach { city ->
                val details = listOf(city.region, city.country).filter { it.isNotBlank() }.joinToString(", ")
                TvActionItem(
                    title = city.name,
                    value = details,
                    accentColor = accentColor,
                    onClick = { onSelect(city) }
                )
            }
            TvActionItem(
                title = "Закрыть",
                value = "",
                accentColor = accentColor,
                onClick = onDismiss
            )
        }
    }
}
