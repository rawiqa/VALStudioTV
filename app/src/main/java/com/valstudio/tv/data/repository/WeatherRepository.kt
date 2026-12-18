package com.valstudio.tv.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.valstudio.tv.data.model.WeatherState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class CityOption(
    val name: String,
    val country: String,
    val region: String = "",
    val latitude: Double,
    val longitude: Double
)

class WeatherRepository(private val context: Context) {

    suspend fun fetchCurrentWeather(
        cityName: String,
        lat: Double,
        lon: Double
    ): Result<WeatherState> = withContext(Dispatchers.IO) {
        runCatching {
            val urlStr =
                "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code&timezone=auto"
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
            }
            try {
                conn.inputStream.bufferedReader().use { reader ->
                    val json = JSONObject(reader.readText())
                    val current = json.getJSONObject("current")
                    val temp = current.getDouble("temperature_2m")
                    val code = current.getInt("weather_code")
                    WeatherState(
                        temperatureC = temp,
                        weatherCode = code,
                        description = mapWmoCodeToRussian(code),
                        cityName = cityName,
                        lastUpdatedMillis = System.currentTimeMillis(),
                        isOfflineFallback = false,
                        isLoading = false
                    )
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    suspend fun searchCities(query: String): List<CityOption> = withContext(Dispatchers.IO) {
        if (query.trim().length < 2) return@withContext emptyList()
        runCatching {
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            val urlStr =
                "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=10&language=ru&format=json"
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
            }
            try {
                conn.inputStream.bufferedReader().use { reader ->
                    val json = JSONObject(reader.readText())
                    val results = json.optJSONArray("results") ?: return@use emptyList<CityOption>()
                    buildList {
                        for (i in 0 until results.length()) {
                            val item = results.getJSONObject(i)
                            add(
                                CityOption(
                                    name = item.getString("name"),
                                    country = item.optString("country", ""),
                                    region = item.optString("admin1", ""),
                                    latitude = item.getDouble("latitude"),
                                    longitude = item.getDouble("longitude")
                                )
                            )
                        }
                    }
                }
            } finally {
                conn.disconnect()
            }
        }.getOrDefault(emptyList())
    }

    fun getLastKnownCoordinates(): Pair<Double, Double>? {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return null

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
        for (provider in providers) {
            val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
            if (loc != null) {
                return loc.latitude to loc.longitude
            }
        }
        return null
    }

    private fun mapWmoCodeToRussian(code: Int): String = when (code) {
        0 -> "Ясно"
        1, 2 -> "Малооблачно"
        3 -> "Пасмурно"
        45, 48 -> "Туман"
        51, 53, 55 -> "Морось"
        61, 63, 65 -> "Дождь"
        66, 67 -> "Ледяной дождь"
        71, 73, 75, 77 -> "Снег"
        80, 81, 82 -> "Ливень"
        85, 86 -> "Снегопад"
        95, 96, 99 -> "Гроза"
        else -> "Переменная облачность"
    }
}
