package com.example

import com.example.data.WeatherData
import com.example.data.WeatherRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun testSpeedLevelMapping() {
        // Speed 5 is authentic vintage default ~412ms
        assertEquals(412, WeatherRepository.speedLevelToDurationMs(5))
        // Speed 1 is slower flow (~680ms)
        assertEquals(680, WeatherRepository.speedLevelToDurationMs(1))
        // Speed 9 is fastest snap (~144ms)
        assertTrue(WeatherRepository.speedLevelToDurationMs(9) <= 150)
        // Out of bounds clamped safely
        assertEquals(680, WeatherRepository.speedLevelToDurationMs(0))
        assertEquals(WeatherRepository.speedLevelToDurationMs(9), WeatherRepository.speedLevelToDurationMs(15))
    }

    @Test
    fun testWeatherCodeCondition() {
        assertEquals("SUNNY", WeatherData.weatherCodeToCondition(0, isDay = true))
        assertEquals("CLEAR", WeatherData.weatherCodeToCondition(0, isDay = false))
        assertEquals("PARTLY CLOUDY", WeatherData.weatherCodeToCondition(2, isDay = true))
        assertEquals("OVERCAST", WeatherData.weatherCodeToCondition(3, isDay = true))
        assertEquals("MODERATE RAIN", WeatherData.weatherCodeToCondition(63, isDay = true))
        assertEquals("MODERATE SNOW", WeatherData.weatherCodeToCondition(73, isDay = true))
        assertEquals("THUNDERSTORM", WeatherData.weatherCodeToCondition(95, isDay = true))
    }
}
