package com.example.data

data class WeatherData(
    val locationName: String = "SAN FRANCISCO, CA",
    val latitude: Double = 37.7749,
    val longitude: Double = -122.4194,
    val temperature: Double = 72.0,
    val unit: String = "°F",
    val conditionText: String = "PARTLY CLOUDY",
    val rainChance: Int = 20, // 0 to 100 percent
    val isDay: Boolean = true,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
) {
    val formattedTemp: String
        get() = "${Math.round(temperature)}$unit"

    val formattedRainChance: String
        get() = "RAIN: $rainChance%"

    companion object {
        fun weatherCodeToCondition(code: Int, isDay: Boolean): String {
            return when (code) {
                0 -> if (isDay) "SUNNY" else "CLEAR"
                1 -> if (isDay) "MOSTLY SUNNY" else "MOSTLY CLEAR"
                2 -> "PARTLY CLOUDY"
                3 -> "OVERCAST"
                45, 48 -> "FOG"
                51, 53 -> "LIGHT DRIZZLE"
                55 -> "DENSE DRIZZLE"
                56, 57 -> "FREEZING DRIZZLE"
                61 -> "LIGHT RAIN"
                63 -> "MODERATE RAIN"
                65 -> "HEAVY RAIN"
                66, 67 -> "FREEZING RAIN"
                71 -> "LIGHT SNOW"
                73 -> "MODERATE SNOW"
                75 -> "HEAVY SNOW"
                77 -> "SNOW GRAINS"
                80, 81 -> "RAIN SHOWERS"
                82 -> "VIOLENT SHOWERS"
                85, 86 -> "SNOW SHOWERS"
                95 -> "THUNDERSTORM"
                96, 99 -> "HAIL THUNDERSTORM"
                else -> "OVERCAST"
            }
        }
    }
}

data class LocationItem(
    val name: String,
    val country: String,
    val admin1: String? = null,
    val latitude: Double,
    val longitude: Double
) {
    val displayLabel: String
        get() {
            return if (!admin1.isNullOrBlank()) {
                "${name.uppercase()}, ${admin1.uppercase()}"
            } else if (country.isNotBlank()) {
                "${name.uppercase()}, ${country.uppercase()}"
            } else {
                name.uppercase()
            }
        }
}
