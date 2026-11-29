package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WeatherData

/**
 * Textual Weather & Rain Chance Readout adhering strictly to:
 * 1. Textual weather descriptions only (NO weather icons)
 * 2. Crisp, high-contrast monochrome palette for supreme readability
 * 3. Separate always-on Rain Chance percentage (0-100%)
 * 4. Authentic Panasonic retro industrial typography
 */
@Composable
fun WeatherReadout(
    weather: WeatherData,
    onLocationClick: () -> Unit,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val panelBg = Color(0xFF0F1014)
    val panelBorder = Color(0xFF2E323D)
    val textPrimary = Color(0xFFFFFFFF)
    val textSecondary = Color(0xFFB0B6C4)
    val badgeBg = Color(0xFF1E2028)
    val badgeBorder = Color(0xFF484E5E)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(panelBg, RoundedCornerShape(12.dp))
            .border(1.5.dp, panelBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("weather_readout_panel")
    ) {
        // Row 1: Location & Tap to Change affordance
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onLocationClick)
                .testTag("location_selector_click"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "LOCATION",
                    fontFamily = PanasonicFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp,
                    color = textSecondary
                )
                Text(
                    text = weather.locationName.uppercase(),
                    fontFamily = PanasonicFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 0.5.sp,
                    color = textPrimary
                )
            }

            // High-contrast badge indicating tap to change location
            Box(
                modifier = Modifier
                    .background(badgeBg, RoundedCornerShape(4.dp))
                    .border(1.dp, badgeBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "CHANGE",
                    fontFamily = PanasonicFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                    color = textPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        // Horizontal divider line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFF242732))
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Row 2: Temperature & Textual Weather Condition (STRICTLY NO ICONS)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Temperature Display
            Column {
                Text(
                    text = "TEMPERATURE",
                    fontFamily = PanasonicFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp,
                    color = textSecondary
                )
                Text(
                    text = weather.formattedTemp,
                    fontFamily = PanasonicFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 38.sp,
                    letterSpacing = 1.sp,
                    color = textPrimary,
                    modifier = Modifier.testTag("weather_temp_text")
                )
            }

            // Textual Condition (Sunny, Partly Cloudy, Overcast, Fog, Rain, etc.)
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "CONDITIONS",
                    fontFamily = PanasonicFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp,
                    color = textSecondary
                )
                Text(
                    text = weather.conditionText.uppercase(),
                    fontFamily = PanasonicFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    letterSpacing = 1.2.sp,
                    color = textPrimary,
                    modifier = Modifier.testTag("weather_condition_text")
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Row 3: Separate ALWAYS-ON Rain Chance Percentage (0 - 100%)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(badgeBg, RoundedCornerShape(8.dp))
                .border(1.dp, badgeBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("rain_chance_section")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PRECIPITATION CHANCE (ALWAYS ON)",
                    fontFamily = PanasonicFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                    color = textSecondary
                )

                Text(
                    text = "${weather.rainChance}%",
                    fontFamily = PanasonicFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    letterSpacing = 1.sp,
                    color = textPrimary,
                    modifier = Modifier.testTag("rain_chance_percentage_text")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Monochrome segmented retro bar graph (10 segments representing 0-100%)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val activeSegments = (weather.rainChance / 10).coerceIn(0, 10)
                for (i in 0 until 10) {
                    val isActive = i < activeSegments
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .background(
                                color = if (isActive) Color(0xFFFFFFFF) else Color(0xFF262934),
                                shape = RoundedCornerShape(1.dp)
                            )
                    )
                }
            }
        }
    }
}
