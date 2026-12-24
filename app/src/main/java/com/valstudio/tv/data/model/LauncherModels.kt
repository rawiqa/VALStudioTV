package com.valstudio.tv.data.model

import android.graphics.drawable.Drawable

enum class ScreenRoute {
    HOME,
    APP_DRAWER,
    SETTINGS
}

enum class ClockFont(val label: String) {
    OUTFIT("Современный без засечек"),
    SANS("Системный нейтральный"),
    SERIF("Классический с засечками"),
    MONO("Цифровой моноширинный")
}

enum class ClockPosition(val label: String) {
    CENTER("По центру"),
    TOP_CENTER("Сверху по центру"),
    LEFT("Слева"),
    RIGHT("Справа")
}

enum class WallpaperPreset(val id: String, val title: String) {
    AUTO("auto", "Авто — по времени года"),
    WINTER("winter", "Зима"),
    SPRING("spring", "Весна"),
    SUMMER("summer", "Лето"),
    AUTUMN("autumn", "Осень")
}

data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
    val isTvApp: Boolean
)

data class WeatherState(
    val temperatureC: Double? = null,
    val weatherCode: Int = 0,
    val description: String = "Нет данных",
    val cityName: String = "Москва",
    val lastUpdatedMillis: Long = 0L,
    val isOfflineFallback: Boolean = false,
    val isLoading: Boolean = false
)

data class NetworkState(
    val isWifiConnected: Boolean = false,
    val isVpnActive: Boolean = false,
    val hasInternet: Boolean = false
)

data class LauncherSettings(
    val clockSizeSp: Float = 84f,
    val clockFont: ClockFont = ClockFont.OUTFIT,
    val clockColorHex: Long = 0xFFF8FAFC,
    val clockOpacity: Float = 0.96f,
    val is24HourFormat: Boolean = true,
    val showSeconds: Boolean = false,
    val clockPosition: ClockPosition = ClockPosition.CENTER,
    val showWeather: Boolean = true,
    val weatherCity: String = "Москва",
    val weatherLat: Double = 55.7558,
    val weatherLon: Double = 37.6173,
    val dockPackages: List<String> = emptyList(),
    val dockIconSizeDp: Float = 64f,
    val dockOpacity: Float = 0.42f,
    val showWifiIndicator: Boolean = true,
    val showVpnIndicator: Boolean = true,
    val showClock: Boolean = true,
    val showCalendar: Boolean = true,
    val showNewYearTimer: Boolean = true,
    val glassIconTiles: Boolean = true,
    val snowEffect: Boolean = true,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.AUTO,
    val customWallpaperPath: String? = null,
    val accentColorHex: Long = 0xFF38BDF8,
    val homeSetupPromptDismissed: Boolean = false,
    val autoUpdateCheck: Boolean = true
)
