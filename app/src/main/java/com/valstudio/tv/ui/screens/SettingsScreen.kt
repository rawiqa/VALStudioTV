package com.valstudio.tv.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Text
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
import com.valstudio.tv.data.model.SantaPosition
import com.valstudio.tv.data.model.WallpaperPreset

private enum class SettingsSection(val title: String) {
    APPEARANCE("Внешний вид и обои"),
    CLOCK("Часы и дата"),
    WEATHER("Погода"),
    DOCK("Панель приложений"),
    INDICATORS("Системные индикаторы"),
    TV_SETTINGS("Настройки телевизора"),
    SYSTEM("Система"),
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
    onBack: () -> Unit
) {
    var activeSection by remember { mutableStateOf(SettingsSection.APPEARANCE) }
    val accent = Color(settings.accentColorHex)
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E17))
            .padding(36.dp),
        horizontalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        Column(
            modifier = Modifier
                .width(280.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF111827))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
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

            SettingsSection.entries.forEach { section ->
                TvOptionRow(
                    title = section.title,
                    selected = activeSection == section,
                    accentColor = accent,
                    onClick = { activeSection = section }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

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
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF111827))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                .padding(28.dp)
                .verticalScroll(rememberScrollState()),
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
                    TvActionItem(
                        title = "Дед Мороз на главном экране",
                        value = if (settings.showSanta) "Включён" else "Отключён",
                        accentColor = accent,
                        onClick = { onUpdateSettings { it.copy(showSanta = !it.showSanta) } }
                    )
                    TvActionItem(
                        title = "Положение Деда Мороза",
                        value = settings.santaPosition.label,
                        accentColor = accent,
                        onClick = {
                            val entries = SantaPosition.entries
                            val next = entries[(entries.indexOf(settings.santaPosition) + 1) % entries.size]
                            onUpdateSettings { it.copy(santaPosition = next) }
                        }
                    )
                    TvActionItem(
                        title = "Прозрачность нижней панели",
                        value = "${(settings.dockOpacity * 100).toInt()}%",
                        accentColor = accent,
                        onClick = {
                            val next = if (settings.dockOpacity >= 0.7f) 0.25f else settings.dockOpacity + 0.15f
                            onUpdateSettings { it.copy(dockOpacity = next) }
                        }
                    )
                }

                SettingsSection.CLOCK -> {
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
                        value = "github.com/rawiqa/VALStudioTV",
                        accentColor = accent,
                        showGithubLogo = true,
                        onClick = { openExternal(context, Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL)), GITHUB_URL) }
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
                        value = "t.me/rawiqa",
                        accentColor = accent,
                        onClick = { openExternal(context, Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_URL)), TELEGRAM_URL) }
                    )
                    Text(
                        text = "Идеи, ошибки и пожелания — пишите на почту или в Telegram. Лицензия MIT.",
                        color = Color(0xFF64748B),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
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
            .border(
                width = if (focused) 2.dp else 0.dp,
                color = if (focused) accentColor else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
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
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) accentColor else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(14.dp)
            )
            .background(if (focused) Color.White.copy(alpha = 0.09f) else Color(0xFF161F30))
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
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) accentColor else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(14.dp)
            )
            .background(if (focused) Color.White.copy(alpha = 0.09f) else Color(0xFF161F30))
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
