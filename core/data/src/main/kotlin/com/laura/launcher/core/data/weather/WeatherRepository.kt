package com.laura.launcher.core.data.weather

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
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

data class WeatherState(
    val tempC: Int = 22,
    val windKmh: Int = 12,
    val humidityPct: Int = 45,
    val rainProbPct: Int = 10,
    val conditionLabel: String = "DESPEJADO",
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
    val precipitation_probability: List<Int> = emptyList(),
)

@Singleton
class WeatherRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val http = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    private val _weather = MutableStateFlow(WeatherState())
    val weather: StateFlow<WeatherState> = _weather.asStateFlow()

    @SuppressLint("MissingPermission")
    suspend fun refresh() = withContext(Dispatchers.IO) {
        val (lat, lon) = runCatching {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            if (loc != null) loc.latitude to loc.longitude else -33.45 to -70.66
        }.getOrDefault(-33.45 to -70.66)

        runCatching {
            val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,weather_code,wind_speed_10m,relative_humidity_2m" +
                "&hourly=precipitation_probability&forecast_hours=3&timezone=auto"
            val req = Request.Builder().url(url).get().build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use
                val body = resp.body?.string().orEmpty()
                val parsed = json.decodeFromString<OpenMeteoResponse>(body)
                val cur = parsed.current ?: return@use
                val rain = parsed.hourly?.precipitation_probability?.firstOrNull() ?: 0
                _weather.value = WeatherState(
                    tempC = cur.temperature_2m.roundToInt(),
                    windKmh = cur.wind_speed_10m.roundToInt(),
                    humidityPct = cur.relative_humidity_2m,
                    rainProbPct = rain.coerceIn(0, 100),
                    conditionLabel = wmoToLabel(cur.weather_code),
                    isLoaded = true,
                )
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
