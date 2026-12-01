package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class WeatherState(
    val isOnline: Boolean = false,
    val isLoading: Boolean = false,
    val city: String = "",
    val temperatureC: Double? = null,
    val conditionLabel: String = "Mode Offline",
    val windKmh: Double? = null,
    val lastUpdatedLabel: String = ""
)

object WeatherService {
    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun fetchWeather(context: Context, city: String): WeatherState = withContext(Dispatchers.IO) {
        val online = isNetworkAvailable(context)
        if (!online) {
            return@withContext WeatherState(
                isOnline = false,
                city = city,
                conditionLabel = "Offline — fitur cuaca memerlukan koneksi internet"
            )
        }
        val cleanCity = city.trim().ifEmpty { "Jakarta" }
        try {
            val encoded = URLEncoder.encode(cleanCity, "UTF-8")
            val geoUrl = URL("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=id&format=json")
            val geoJson = fetchUrl(geoUrl)
            val results = JSONObject(geoJson).optJSONArray("results")
            if (results == null || results.length() == 0) {
                return@withContext WeatherState(
                    isOnline = true,
                    city = cleanCity,
                    conditionLabel = "Kota tidak ditemukan"
                )
            }
            val first = results.getJSONObject(0)
            val lat = first.getDouble("latitude")
            val lon = first.getDouble("longitude")
            val resolvedName = first.optString("name", cleanCity)

            val weatherUrl = URL("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current_weather=true")
            val weatherJson = JSONObject(fetchUrl(weatherUrl))
            val current = weatherJson.getJSONObject("current_weather")
            val temp = current.getDouble("temperature")
            val wind = current.optDouble("windspeed", 0.0)
            val code = current.optInt("weathercode", 0)
            WeatherState(
                isOnline = true,
                isLoading = false,
                city = resolvedName,
                temperatureC = temp,
                conditionLabel = wmoCodeToIndonesian(code),
                windKmh = wind,
                lastUpdatedLabel = Formatters.formatTime(System.currentTimeMillis())
            )
        } catch (_: Exception) {
            WeatherState(
                isOnline = false,
                city = cleanCity,
                conditionLabel = "Cuaca tidak tersedia (periksa koneksi internet)"
            )
        }
    }

    private fun fetchUrl(url: URL): String {
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 4500
            readTimeout = 4500
            requestMethod = "GET"
        }
        return try {
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun wmoCodeToIndonesian(code: Int): String = when (code) {
        0 -> "Cerah"
        1, 2 -> "Cerah Berawan"
        3 -> "Berawan"
        45, 48 -> "Berkabut"
        51, 53, 55 -> "Gerimis"
        61, 63, 65 -> "Hujan"
        80, 81, 82 -> "Hujan Lebat"
        95, 96, 99 -> "Hujan Petir"
        else -> "Berawan"
    }
}
