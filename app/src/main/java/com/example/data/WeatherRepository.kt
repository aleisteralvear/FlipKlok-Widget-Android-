package com.example.data

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.util.SoundEffectHelper
import com.example.widget.WidgetTimeSyncHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

class WeatherRepository private constructor(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val _weatherState = MutableStateFlow(loadCachedWeather())
    val weatherState: StateFlow<WeatherData> = _weatherState.asStateFlow()

    private val _is24HourFormat = MutableStateFlow(prefs.getBoolean(KEY_IS_24H, false))
    val is24HourFormat: StateFlow<Boolean> = _is24HourFormat.asStateFlow()

    private val _isSoundEnabled = MutableStateFlow(prefs.getBoolean(KEY_SOUND_ENABLED, true))
    val isSoundEnabled: StateFlow<Boolean> = _isSoundEnabled.asStateFlow()

    private val _isCelsius = MutableStateFlow(prefs.getBoolean(KEY_IS_CELSIUS, true)) // Defaults to °C matching user reference photo 72°c
    val isCelsius: StateFlow<Boolean> = _isCelsius.asStateFlow()

    // Flip speed level from 1 (Flow/Slow) to 9 (Fast snap), default 5
    private val _flipSpeedLevel = MutableStateFlow(prefs.getInt(KEY_FLIP_SPEED_LEVEL, DEFAULT_SPEED_LEVEL))
    val flipSpeedLevel: StateFlow<Int> = _flipSpeedLevel.asStateFlow()

    companion object {
        private const val TAG = "WeatherRepository"
        private const val PREFS_NAME = "panasonic_flip_prefs"

        private const val KEY_LOC_NAME = "loc_name"
        private const val KEY_LAT = "lat"
        private const val KEY_LON = "lon"
        private const val KEY_TEMP = "temp"
        private const val KEY_UNIT = "unit"
        private const val KEY_CONDITION = "condition"
        private const val KEY_RAIN_CHANCE = "rain_chance"
        private const val KEY_IS_DAY = "is_day"
        private const val KEY_LAST_UPDATE = "last_update"
        private const val KEY_IS_24H = "is_24h"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_IS_CELSIUS = "is_celsius"
        private const val KEY_FLIP_SPEED_LEVEL = "flip_speed_level"

        const val DEFAULT_SPEED_LEVEL = 5 // Center 12 o'clock dial position (authentic speed ~380ms)

        @Volatile
        private var instance: WeatherRepository? = null

        fun getInstance(context: Context): WeatherRepository {
            return instance ?: synchronized(this) {
                instance ?: WeatherRepository(context.applicationContext).also { instance = it }
            }
        }

        fun speedLevelToDurationMs(speedLevel: Int): Int {
            val clamped = speedLevel.coerceIn(1, 9)
            // 1 -> 680ms (slow flow), 5 -> 380ms (authentic vintage), 9 -> 140ms (rapid snap)
            return (680 - (clamped - 1) * 67).coerceIn(130, 700)
        }

        val PRESET_LOCATIONS = listOf(
            LocationItem("SAN ANTONIO", "USA", "TX", 29.4241, -98.4936),
            LocationItem("SAN FRANCISCO", "USA", "CA", 37.7749, -122.4194),
            LocationItem("NEW YORK", "USA", "NY", 40.7128, -74.0060),
            LocationItem("TOKYO", "JAPAN", "TOKYO", 35.6762, 139.6503),
            LocationItem("CHICAGO", "USA", "IL", 41.8781, -87.6298),
            LocationItem("LONDON", "UK", "ENGLAND", 51.5074, -0.1278),
            LocationItem("PARIS", "FRANCE", "ILE-DE-FRANCE", 48.8566, 2.3522),
            LocationItem("LOS ANGELES", "USA", "CA", 34.0522, -118.2437)
        )
    }

    private fun loadCachedWeather(): WeatherData {
        val name = prefs.getString(KEY_LOC_NAME, "SAN ANTONIO, TX") ?: "SAN ANTONIO, TX"
        val lat = prefs.getFloat(KEY_LAT, 29.4241f).toDouble()
        val lon = prefs.getFloat(KEY_LON, -98.4936f).toDouble()
        val temp = prefs.getFloat(KEY_TEMP, 72f).toDouble()
        val isC = prefs.getBoolean(KEY_IS_CELSIUS, true)
        val unit = prefs.getString(KEY_UNIT, if (isC) "°C" else "°F") ?: if (isC) "°C" else "°F"
        val condition = prefs.getString(KEY_CONDITION, "CLOUDY") ?: "CLOUDY"
        val rain = prefs.getInt(KEY_RAIN_CHANCE, 76)
        val isDay = prefs.getBoolean(KEY_IS_DAY, true)
        val lastUpdate = prefs.getLong(KEY_LAST_UPDATE, System.currentTimeMillis())

        return WeatherData(
            locationName = name,
            latitude = lat,
            longitude = lon,
            temperature = temp,
            unit = unit,
            conditionText = condition,
            rainChance = rain,
            isDay = isDay,
            lastUpdatedMillis = lastUpdate
        )
    }

    suspend fun refreshWeather(): Result<WeatherData> = withContext(Dispatchers.IO) {
        val current = _weatherState.value
        val useCelsius = _isCelsius.value
        val tempUnitParam = if (useCelsius) "celsius" else "fahrenheit"
        val unitSymbol = if (useCelsius) "°C" else "°F"

        val url = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=${current.latitude}" +
                "&longitude=${current.longitude}" +
                "&current=temperature_2m,weather_code,is_day" +
                "&hourly=precipitation_probability" +
                "&temperature_unit=$tempUnitParam" +
                "&forecast_days=1"

        try {
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("HTTP ${response.code}"))
            }

            val bodyString = response.body?.string() ?: return@withContext Result.failure(Exception("Empty body"))
            val json = JSONObject(bodyString)

            val currentObj = json.optJSONObject("current")
            val temp = currentObj?.optDouble("temperature_2m", current.temperature) ?: current.temperature
            val code = currentObj?.optInt("weather_code", 3) ?: 3
            val isDay = (currentObj?.optInt("is_day", 1) ?: 1) == 1
            val condition = WeatherData.weatherCodeToCondition(code, isDay)

            // Extract rain chance / precipitation probability
            var rainChance = current.rainChance
            val hourlyObj = json.optJSONObject("hourly")
            if (hourlyObj != null) {
                val probArray = hourlyObj.optJSONArray("precipitation_probability")
                if (probArray != null && probArray.length() > 0) {
                    val cal = java.util.Calendar.getInstance()
                    val currentHour = cal.get(java.util.Calendar.HOUR_OF_DAY).coerceIn(0, probArray.length() - 1)
                    rainChance = probArray.optInt(currentHour, rainChance)
                }
            }

            val updated = current.copy(
                temperature = temp,
                unit = unitSymbol,
                conditionText = condition,
                rainChance = rainChance.coerceIn(0, 100),
                isDay = isDay,
                lastUpdatedMillis = System.currentTimeMillis()
            )

            // Save to prefs
            prefs.edit()
                .putString(KEY_LOC_NAME, updated.locationName)
                .putFloat(KEY_LAT, updated.latitude.toFloat())
                .putFloat(KEY_LON, updated.longitude.toFloat())
                .putFloat(KEY_TEMP, updated.temperature.toFloat())
                .putString(KEY_UNIT, updated.unit)
                .putString(KEY_CONDITION, updated.conditionText)
                .putInt(KEY_RAIN_CHANCE, updated.rainChance)
                .putBoolean(KEY_IS_DAY, updated.isDay)
                .putLong(KEY_LAST_UPDATE, updated.lastUpdatedMillis)
                .apply()

            _weatherState.value = updated

            // Notify homescreen widgets
            WidgetTimeSyncHelper.syncAll(context)

            Result.success(updated)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching weather", e)
            Result.failure(e)
        }
    }

    suspend fun setLocation(item: LocationItem) {
        val current = _weatherState.value
        val updated = current.copy(
            locationName = item.displayLabel,
            latitude = item.latitude,
            longitude = item.longitude
        )
        prefs.edit()
            .putString(KEY_LOC_NAME, updated.locationName)
            .putFloat(KEY_LAT, updated.latitude.toFloat())
            .putFloat(KEY_LON, updated.longitude.toFloat())
            .apply()

        _weatherState.value = updated
        refreshWeather()
    }

    suspend fun detectCurrentLocationViaGps(): Result<LocationItem> = withContext(Dispatchers.IO) {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            return@withContext Result.failure(SecurityException("Location permission not granted"))
        }

        try {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return@withContext Result.failure(IllegalStateException("Location service unavailable"))

            val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            var bestLocation: Location? = null

            for (provider in providers) {
                if (locationManager.isProviderEnabled(provider)) {
                    val loc = locationManager.getLastKnownLocation(provider)
                    if (loc != null) {
                        if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                            bestLocation = loc
                        }
                    }
                }
            }

            if (bestLocation == null) {
                return@withContext Result.failure(Exception("No GPS fix available. Ensure GPS is enabled."))
            }

            // Reverse geocode to town/city name
            var cityName = "DETECTED LOCATION"
            var stateOrCountry = ""

            try {
                if (Geocoder.isPresent()) {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(bestLocation.latitude, bestLocation.longitude, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        cityName = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: "CURRENT LOCATION"
                        stateOrCountry = addr.adminArea ?: addr.countryName ?: ""
                    }
                }
            } catch (geoEx: Exception) {
                Log.w(TAG, "Geocoder lookup failed, using coordinates", geoEx)
            }

            val display = if (stateOrCountry.isNotBlank()) "$cityName, $stateOrCountry" else cityName
            val item = LocationItem(
                name = cityName,
                country = stateOrCountry,
                admin1 = stateOrCountry,
                latitude = bestLocation.latitude,
                longitude = bestLocation.longitude
            )

            setLocation(item)
            Result.success(item)
        } catch (e: Exception) {
            Log.e(TAG, "Failed GPS location detection", e)
            Result.failure(e)
        }
    }

    suspend fun searchLocations(query: String): List<LocationItem> = withContext(Dispatchers.IO) {
        if (query.trim().length < 2) return@withContext emptyList()
        try {
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=6&language=en&format=json"
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext emptyList()

            val body = response.body?.string() ?: return@withContext emptyList()
            val json = JSONObject(body)
            val results = json.optJSONArray("results") ?: return@withContext emptyList()

            val list = mutableListOf<LocationItem>()
            for (i in 0 until results.length()) {
                val obj = results.getJSONObject(i)
                list.add(
                    LocationItem(
                        name = obj.optString("name", "Unknown"),
                        country = obj.optString("country", ""),
                        admin1 = obj.optString("admin1", null),
                        latitude = obj.optDouble("latitude", 0.0),
                        longitude = obj.optDouble("longitude", 0.0)
                    )
                )
            }
            list
        } catch (e: Exception) {
            Log.e(TAG, "Search location error", e)
            emptyList()
        }
    }

    fun toggleCelsius() {
        val newC = !_isCelsius.value
        _isCelsius.value = newC
        prefs.edit().putBoolean(KEY_IS_CELSIUS, newC).apply()
        val current = _weatherState.value
        val newTemp = if (newC) {
            (current.temperature - 32.0) * 5.0 / 9.0
        } else {
            (current.temperature * 9.0 / 5.0) + 32.0
        }
        val updated = current.copy(
            temperature = newTemp,
            unit = if (newC) "°C" else "°F"
        )
        _weatherState.value = updated
        SoundEffectHelper.playMechanicalClick()
        WidgetTimeSyncHelper.syncAll(context)
    }

    fun toggle24Hour() {
        val newFormat = !_is24HourFormat.value
        _is24HourFormat.value = newFormat
        prefs.edit().putBoolean(KEY_IS_24H, newFormat).apply()
        SoundEffectHelper.playMechanicalClick()
        WidgetTimeSyncHelper.syncAll(context)
    }

    fun toggleSound() {
        val newSound = !_isSoundEnabled.value
        _isSoundEnabled.value = newSound
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, newSound).apply()
        SoundEffectHelper.playMechanicalClick()
        if (newSound) {
            SoundEffectHelper.playPlateFlip(plateIndex = 1)
        }
    }

    fun setFlipSpeedLevel(level: Int) {
        val clamped = level.coerceIn(1, 9)
        _flipSpeedLevel.value = clamped
        prefs.edit().putInt(KEY_FLIP_SPEED_LEVEL, clamped).apply()
        SoundEffectHelper.playMechanicalClick()
    }
}
