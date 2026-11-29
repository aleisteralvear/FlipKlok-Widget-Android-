package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.example.data.WeatherData
import com.example.ui.RetroGaugePair
import com.example.ui.theme.PanasonicFlipTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    composeTestRule.setContent {
      PanasonicFlipTheme {
        Box(modifier = Modifier.padding(16.dp)) {
          RetroGaugePair(
            weather = WeatherData(
              locationName = "SAN FRANCISCO, CA",
              temperature = 72.0,
              unit = "°F",
              conditionText = "PARTLY CLOUDY",
              rainChance = 20
            ),
            onLeftGaugeClick = {},
            onRightGaugeClick = {}
          )
        }
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }

  @Test
  fun flip_display_screenshot() {
    composeTestRule.setContent {
      PanasonicFlipTheme {
        Box(modifier = Modifier.padding(16.dp)) {
          com.example.ui.PanasonicFlipDisplayRow(
            hours = "12",
            minutes = "38",
            amPm = "PM",
            is24H = false,
            dateText = "SATURDAY, SEP 5",
            durationMs = 250,
            isSoundEnabled = false
          )
        }
      }
    }

    composeTestRule.waitForIdle()

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/flip_display.png")
  }

  @Test
  fun cabinet_chassis_screenshot() {
    composeTestRule.setContent {
      PanasonicFlipTheme {
        Box(modifier = Modifier.padding(8.dp)) {
          com.example.ui.PanasonicCabinetChassis(
            hours = "12",
            minutes = "38",
            amPm = "PM",
            is24H = false,
            dateText = "SATURDAY, SEP 5",
            locationName = "SAN ANTONIO, TX",
            flipSpeedLevel = 5,
            durationMs = 250,
            isSoundEnabled = true,
            isCelsius = false,
            weather = WeatherData(
              locationName = "SAN ANTONIO, TX",
              temperature = 72.0,
              unit = "°F",
              conditionText = "CLOUDY",
              rainChance = 20
            ),
            isRefreshing = false,
            isAlarmSliderActive = false,
            isLocSliderActive = false,
            onSpeedDialClick = {},
            onSoundDialClick = {},
            onAlarmSwitchClick = {},
            onLocSwitchClick = {},
            onLeftGaugeClick = {},
            onRightGaugeClick = {},
            onSetDegClick = {},
            onDateClick = {},
            onLocationClick = {},
            onClockFaceTap = {}
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/cabinet_chassis.png")
  }
}
