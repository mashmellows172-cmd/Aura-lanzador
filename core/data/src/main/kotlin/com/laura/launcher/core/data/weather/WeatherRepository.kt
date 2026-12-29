package com.laura.launcher.core.data.weather

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

data class HourlyForecastPoint(
    val hourLabel: String,
    val tempC: Int,
    val rainProbPct: Int,
    val isRainy: Boolean,
)

data class WeatherState(
    val tempC: Int = 22,
    val windKmh: Int = 12,
    val humidityPct: Int = 45,
    val rainProbPct: Int = 10,
    val conditionLabel: String = "DESPEJADO",
    val hourly: List<HourlyForecastPoint> = emptyList(),
    val isLoaded: Boolean = false,
)

@Serializable
private data class OpenMeteoResponse(
    val current: CurrentWeather? = null,
    val hourly: HourlyWeather? = null,
)

@Serializable
private data class CurrentWeather(
    val temperature_2m: Double = 22.0,
    val weather_code: Int = 0,
    val wind_speed_10m: Double = 10.0,
    val relative_humidity_2m: Int = 45,
)

@Serializable
private data class HourlyWeather(
    val time: List<String> = emptyList(),
    val temperature_2m: List<Double> = emptyList(),
    val precipitation_probability: List<Int> = emptyList(),
    val weather_code: List<Int> = emptyList(),
)

@Singleton
class WeatherRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val http = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    private val _weather = MutableStateFlow(WeatherState())
    val weather: StateFlow<WeatherState> = _weather.asStateFlow()

    @Volatile
    var lastFetchTimeMs: Long = 0L
        private set

    suspend fun refreshWeatherIfStale(minIntervalMs: Long = 15 * 60_000L) {
        val now = System.currentTimeMillis()
        if (_weather.value.isLoaded && now - lastFetchTimeMs < minIntervalMs) return
        refresh()
    }

    @SuppressLint("MissingPermission")
    suspend fun refresh() = withContext(Dispatchers.IO) {
        val hasCoarseLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        val (lat, lon) = if (hasCoarseLocation) {
            runCatching {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                val loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                if (loc != null) loc.latitude to loc.longitude else -33.45 to -70.66
            }.getOrDefault(-33.45 to -70.66)
        } else {
            -33.45 to -70.66
        }

        runCatching {
            val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,weather_code,wind_speed_10m,relative_humidity_2m" +
                "&hourly=temperature_2m,precipitation_probability,weather_code&forecast_hours=6&timezone=auto"
            val req = Request.Builder().url(url).get().build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use
                val body = resp.body?.string().orEmpty()
                val parsed = json.decodeFromString<OpenMeteoResponse>(body)
                val cur = parsed.current ?: return@use
                val rain = parsed.hourly?.precipitation_probability?.firstOrNull() ?: 0
                val hourlyPoints = parsed.hourly?.let { h ->
                    h.time.indices.take(5).map { idx ->
                        val rawTime = h.time.getOrNull(idx).orEmpty()
                        val hourPart = rawTime.substringAfter('T', "").take(2)
                        val label = if (idx == 0) "AHORA" else if (hourPart.isNotEmpty()) "${hourPart}h" else "+${idx}h"
                        val hTemp = h.temperature_2m.getOrNull(idx)?.roundToInt() ?: cur.temperature_2m.roundToInt()
                        val hRain = (h.precipitation_probability.getOrNull(idx) ?: rain).coerceIn(0, 100)
                        val hCode = h.weather_code.getOrNull(idx) ?: cur.weather_code
                        val hRainy = hRain >= 45 || hCode in setOf(51, 53, 55, 61, 63, 65, 80, 81, 82, 95, 96, 99)
                        HourlyForecastPoint(
                            hourLabel = label,
                            tempC = hTemp,
                            rainProbPct = hRain,
                            isRainy = hRainy,
                        )
                    }
                }.orEmpty()
                _weather.value = WeatherState(
                    tempC = cur.temperature_2m.roundToInt(),
                    windKmh = cur.wind_speed_10m.roundToInt(),
                    humidityPct = cur.relative_humidity_2m,
                    rainProbPct = rain.coerceIn(0, 100),
                    conditionLabel = wmoToLabel(cur.weather_code),
                    hourly = hourlyPoints,
                    isLoaded = true,
                )
                lastFetchTimeMs = System.currentTimeMillis()
            }
        }
    }

    private fun wmoToLabel(code: Int): String = when (code) {
        0 -> "DESPEJADO"
        1, 2, 3 -> "NUBLADO"
        45, 48 -> "NIEBLA"
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> "LLUVIA"
        71, 73, 75 -> "NIEVE"
        95, 96, 99 -> "TORMENTA"
        else -> "VARIABLE"
    }
}
