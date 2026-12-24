package com.valstudio.tv.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.valstudio.tv.data.model.ClockFont
import com.valstudio.tv.data.model.ClockPosition
import com.valstudio.tv.data.model.LauncherSettings
import com.valstudio.tv.data.model.WallpaperPreset
import com.valstudio.tv.data.model.WeatherState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "val_studio_tv_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val CLOCK_SIZE = floatPreferencesKey("clock_size")
        val CLOCK_FONT = stringPreferencesKey("clock_font")
        val CLOCK_COLOR = longPreferencesKey("clock_color")
        val CLOCK_OPACITY = floatPreferencesKey("clock_opacity")
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val CLOCK_POSITION = stringPreferencesKey("clock_position")

        val SHOW_WEATHER = booleanPreferencesKey("show_weather")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val WEATHER_LAT = doublePreferencesKey("weather_lat")
        val WEATHER_LON = doublePreferencesKey("weather_lon")

        val CACHED_TEMP = doublePreferencesKey("cached_temp")
        val CACHED_CODE = longPreferencesKey("cached_code")
        val CACHED_DESC = stringPreferencesKey("cached_desc")
        val CACHED_TIME = longPreferencesKey("cached_time")

        val DOCK_PACKAGES = stringPreferencesKey("dock_packages")
        val DOCK_ICON_SIZE = floatPreferencesKey("dock_icon_size")
        val DOCK_OPACITY = floatPreferencesKey("dock_opacity")

        val SHOW_WIFI = booleanPreferencesKey("show_wifi")
        val SHOW_CLOCK = booleanPreferencesKey("show_clock")
        val SHOW_CALENDAR = booleanPreferencesKey("show_calendar")
        val SHOW_NY_TIMER = booleanPreferencesKey("show_new_year_timer")
        val GLASS_TILES = booleanPreferencesKey("glass_icon_tiles")
        val SNOW_EFFECT = booleanPreferencesKey("snow_effect")
        val SHOW_VPN = booleanPreferencesKey("show_vpn")

        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER = stringPreferencesKey("custom_wallpaper")
        val ACCENT_COLOR = longPreferencesKey("accent_color")
        val HOME_PROMPT_DISMISSED = booleanPreferencesKey("home_prompt_dismissed")
        val AUTO_UPDATE = booleanPreferencesKey("auto_update_check")
    }

    val settingsFlow: Flow<LauncherSettings> = context.dataStore.data.map { prefs ->
        val rawPackages = prefs[Keys.DOCK_PACKAGES] ?: ""
        LauncherSettings(
            clockSizeSp = prefs[Keys.CLOCK_SIZE] ?: 84f,
            clockFont = prefs[Keys.CLOCK_FONT]?.let { runCatching { ClockFont.valueOf(it) }.getOrNull() } ?: ClockFont.OUTFIT,
            clockColorHex = prefs[Keys.CLOCK_COLOR] ?: 0xFFF8FAFC,
            clockOpacity = prefs[Keys.CLOCK_OPACITY] ?: 0.96f,
            is24HourFormat = prefs[Keys.IS_24_HOUR] ?: true,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: false,
            clockPosition = prefs[Keys.CLOCK_POSITION]?.let { runCatching { ClockPosition.valueOf(it) }.getOrNull() } ?: ClockPosition.CENTER,
            showWeather = prefs[Keys.SHOW_WEATHER] ?: true,
            weatherCity = prefs[Keys.WEATHER_CITY] ?: "Москва",
            weatherLat = prefs[Keys.WEATHER_LAT] ?: 55.7558,
            weatherLon = prefs[Keys.WEATHER_LON] ?: 37.6173,
            dockPackages = if (rawPackages.isBlank()) emptyList() else rawPackages.split("|").filter { it.isNotBlank() },
            dockIconSizeDp = prefs[Keys.DOCK_ICON_SIZE] ?: 64f,
            dockOpacity = prefs[Keys.DOCK_OPACITY] ?: 0.42f,
            showWifiIndicator = prefs[Keys.SHOW_WIFI] ?: true,
            showClock = prefs[Keys.SHOW_CLOCK] ?: true,
            showCalendar = prefs[Keys.SHOW_CALENDAR] ?: true,
            showNewYearTimer = prefs[Keys.SHOW_NY_TIMER] ?: true,
            glassIconTiles = prefs[Keys.GLASS_TILES] ?: true,
            snowEffect = prefs[Keys.SNOW_EFFECT] ?: true,
            showVpnIndicator = prefs[Keys.SHOW_VPN] ?: true,
            wallpaperPreset = prefs[Keys.WALLPAPER_PRESET]?.let { runCatching { WallpaperPreset.valueOf(it) }.getOrNull() } ?: WallpaperPreset.AUTO,
            customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER],
            accentColorHex = prefs[Keys.ACCENT_COLOR] ?: 0xFF38BDF8,
            homeSetupPromptDismissed = prefs[Keys.HOME_PROMPT_DISMISSED] ?: false,
            autoUpdateCheck = prefs[Keys.AUTO_UPDATE] ?: true
        )
    }

    val cachedWeatherFlow: Flow<WeatherState?> = context.dataStore.data.map { prefs ->
        val temp = prefs[Keys.CACHED_TEMP] ?: return@map null
        WeatherState(
            temperatureC = temp,
            weatherCode = (prefs[Keys.CACHED_CODE] ?: 0L).toInt(),
            description = prefs[Keys.CACHED_DESC] ?: "Ясно",
            cityName = prefs[Keys.WEATHER_CITY] ?: "Москва",
            lastUpdatedMillis = prefs[Keys.CACHED_TIME] ?: 0L,
            isOfflineFallback = true
        )
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.dataStore.edit { prefs ->
            val current = LauncherSettings(
                clockSizeSp = prefs[Keys.CLOCK_SIZE] ?: 84f,
                clockFont = prefs[Keys.CLOCK_FONT]?.let { runCatching { ClockFont.valueOf(it) }.getOrNull() } ?: ClockFont.OUTFIT,
                clockColorHex = prefs[Keys.CLOCK_COLOR] ?: 0xFFF8FAFC,
                clockOpacity = prefs[Keys.CLOCK_OPACITY] ?: 0.96f,
                is24HourFormat = prefs[Keys.IS_24_HOUR] ?: true,
                showSeconds = prefs[Keys.SHOW_SECONDS] ?: false,
                clockPosition = prefs[Keys.CLOCK_POSITION]?.let { runCatching { ClockPosition.valueOf(it) }.getOrNull() } ?: ClockPosition.CENTER,
                showWeather = prefs[Keys.SHOW_WEATHER] ?: true,
                weatherCity = prefs[Keys.WEATHER_CITY] ?: "Москва",
                weatherLat = prefs[Keys.WEATHER_LAT] ?: 55.7558,
                weatherLon = prefs[Keys.WEATHER_LON] ?: 37.6173,
                dockPackages = (prefs[Keys.DOCK_PACKAGES] ?: "").split("|").filter { it.isNotBlank() },
                dockIconSizeDp = prefs[Keys.DOCK_ICON_SIZE] ?: 64f,
                dockOpacity = prefs[Keys.DOCK_OPACITY] ?: 0.42f,
                showWifiIndicator = prefs[Keys.SHOW_WIFI] ?: true,
            showClock = prefs[Keys.SHOW_CLOCK] ?: true,
            showCalendar = prefs[Keys.SHOW_CALENDAR] ?: true,
            showNewYearTimer = prefs[Keys.SHOW_NY_TIMER] ?: true,
            glassIconTiles = prefs[Keys.GLASS_TILES] ?: true,
            snowEffect = prefs[Keys.SNOW_EFFECT] ?: true,
                showVpnIndicator = prefs[Keys.SHOW_VPN] ?: true,
                wallpaperPreset = prefs[Keys.WALLPAPER_PRESET]?.let { runCatching { WallpaperPreset.valueOf(it) }.getOrNull() } ?: WallpaperPreset.AUTO,
                customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER],
                accentColorHex = prefs[Keys.ACCENT_COLOR] ?: 0xFF38BDF8,
                homeSetupPromptDismissed = prefs[Keys.HOME_PROMPT_DISMISSED] ?: false,
            autoUpdateCheck = prefs[Keys.AUTO_UPDATE] ?: true
            )
            val next = transform(current)
            prefs[Keys.CLOCK_SIZE] = next.clockSizeSp
            prefs[Keys.CLOCK_FONT] = next.clockFont.name
            prefs[Keys.CLOCK_COLOR] = next.clockColorHex
            prefs[Keys.CLOCK_OPACITY] = next.clockOpacity
            prefs[Keys.IS_24_HOUR] = next.is24HourFormat
            prefs[Keys.SHOW_SECONDS] = next.showSeconds
            prefs[Keys.CLOCK_POSITION] = next.clockPosition.name
            prefs[Keys.SHOW_WEATHER] = next.showWeather
            prefs[Keys.WEATHER_CITY] = next.weatherCity
            prefs[Keys.WEATHER_LAT] = next.weatherLat
            prefs[Keys.WEATHER_LON] = next.weatherLon
            prefs[Keys.DOCK_PACKAGES] = next.dockPackages.joinToString("|")
            prefs[Keys.DOCK_ICON_SIZE] = next.dockIconSizeDp
            prefs[Keys.DOCK_OPACITY] = next.dockOpacity
            prefs[Keys.SHOW_WIFI] = next.showWifiIndicator
            prefs[Keys.SHOW_CLOCK] = next.showClock
            prefs[Keys.SHOW_CALENDAR] = next.showCalendar
            prefs[Keys.SHOW_NY_TIMER] = next.showNewYearTimer
            prefs[Keys.GLASS_TILES] = next.glassIconTiles
            prefs[Keys.SNOW_EFFECT] = next.snowEffect
            prefs[Keys.SHOW_VPN] = next.showVpnIndicator
            prefs[Keys.WALLPAPER_PRESET] = next.wallpaperPreset.name
            if (next.customWallpaperPath != null) {
                prefs[Keys.CUSTOM_WALLPAPER] = next.customWallpaperPath
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER)
            }
            prefs[Keys.ACCENT_COLOR] = next.accentColorHex
            prefs[Keys.HOME_PROMPT_DISMISSED] = next.homeSetupPromptDismissed
            prefs[Keys.AUTO_UPDATE] = next.autoUpdateCheck
        }
    }

    suspend fun cacheWeather(state: WeatherState) {
        val temp = state.temperatureC ?: return
        context.dataStore.edit { prefs ->
            prefs[Keys.CACHED_TEMP] = temp
            prefs[Keys.CACHED_CODE] = state.weatherCode.toLong()
            prefs[Keys.CACHED_DESC] = state.description
            prefs[Keys.CACHED_TIME] = state.lastUpdatedMillis
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }
}
