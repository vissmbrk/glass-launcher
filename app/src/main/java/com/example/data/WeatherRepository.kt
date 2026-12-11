package com.example.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.example.model.HourlyForecastPoint
import com.example.model.WeatherState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class WeatherRepository(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val api: WeatherApiService = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(WeatherApiService::class.java)

    fun hasCoarseLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun fetchWeather(): WeatherState = withContext(Dispatchers.IO) {
        val hasPermission = hasCoarseLocationPermission()
        val coords = if (hasPermission) resolveLastKnownLocation() else null
        val lat = coords?.first ?: -6.2088 // Default Jakarta fallback when permission/GPS unavailable
        val lon = coords?.second ?: 106.8456
        val cityLabel = if (coords != null) {
            resolveCityName(lat, lon) ?: "My Location"
        } else {
            "Local Weather"
        }

        val response = runCatching { api.getForecast(latitude = lat, longitude = lon) }.getOrNull()
        if (response?.current == null) {
            return@withContext WeatherState(
                temperatureC = null,
                highC = null,
                lowC = null,
                conditionLabel = if (hasPermission) "Tap to refresh" else "Tap for location",
                locationLabel = cityLabel,
                weatherCode = 1,
                isDay = true,
                hourly = emptyList(),
                isLoading = false,
                hasLocationPermission = hasPermission
            )
        }

        val currentTemp = response.current.temperature2m?.roundToInt()
        val weatherCode = response.current.weatherCode ?: 0
        val isDay = (response.current.isDay ?: 1) == 1
        val highTemp = response.daily?.temperature2mMax?.firstOrNull()?.roundToInt()
        val lowTemp = response.daily?.temperature2mMin?.firstOrNull()?.roundToInt()

        val hourlyList = buildList {
            val h = response.hourly
            if (h != null) {
                val count = minOf(h.time.size, h.temperature2m.size, h.weatherCode.size)
                val stepStart = 0
                val stepEnd = minOf(count, stepStart + 6)
                for (i in stepStart until stepEnd) {
                    val rawTime = h.time[i]
                    val hourLabel = rawTime.substringAfter('T', rawTime).take(5)
                    add(
                        HourlyForecastPoint(
                            hourLabel = if (i == 0) "Now" else hourLabel,
                            temperatureC = h.temperature2m[i].roundToInt(),
                            weatherCode = h.weatherCode[i],
                            isDay = h.isDay.getOrNull(i)?.let { it == 1 } ?: isDay
                        )
                    )
                }
            }
        }

        WeatherState(
            temperatureC = currentTemp,
            highC = highTemp,
            lowC = lowTemp,
            conditionLabel = wmoCodeToCondition(weatherCode),
            locationLabel = cityLabel,
            weatherCode = weatherCode,
            isDay = isDay,
            hourly = hourlyList,
            isLoading = false,
            hasLocationPermission = hasPermission
        )
    }

    @Suppress("MissingPermission")
    private fun resolveLastKnownLocation(): Pair<Double, Double>? {
        if (!hasCoarseLocationPermission()) return null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = lm.getProviders(true)
        var bestLocation: Location? = null
        for (provider in providers) {
            val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                bestLocation = loc
            }
        }
        return bestLocation?.let { it.latitude to it.longitude }
    }

    @Suppress("DEPRECATION")
    private fun resolveCityName(lat: Double, lon: Double): String? {
        return runCatching {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            addresses?.firstOrNull()?.let { addr ->
                addr.locality ?: addr.subAdminArea ?: addr.adminArea
            }
        }.getOrNull()
    }

    companion object {
        fun wmoCodeToCondition(code: Int): String = when (code) {
            0 -> "Clear"
            1 -> "Mostly Clear"
            2 -> "Partly Cloudy"
            3 -> "Cloudy"
            45, 48 -> "Foggy"
            51, 53, 55, 56, 57 -> "Drizzle"
            61, 63, 65, 66, 67, 80, 81, 82 -> "Rain"
            71, 73, 75, 77, 85, 86 -> "Snow"
            95, 96, 99 -> "Thunderstorm"
            else -> "Fair"
        }
    }
}
