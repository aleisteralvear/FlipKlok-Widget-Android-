package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.WeatherData

/**
 * High-fidelity Vintage Circular Radio Tuner Gauge with deep chrome bezel,
 * convex glass glare highlight, deep black dial face, and crisp typography.
 */
@Composable
fun CircularRadioGauge(
    diameter: Dp = 94.dp,
    bandLabel: String, // e.g. "MHz" or "kHz"
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(diameter)
                .shadow(6.dp, CircleShape, ambientColor = Color.Black, spotColor = Color.Black)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onClick
                        )
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            // Background Canvas: Polished Chrome Bezel + Glass Lens Reflection
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)

                // 1. Outer Dark Shadow Bezel Ring
                drawCircle(
                    color = Color(0xFF14161C),
                    radius = radius,
                    center = center
                )

                // 2. Heavy Chrome Bezel (Sweep gradient + linear shine)
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color(0xFFE4E8F0),
                            Color(0xFF6C7382),
                            Color(0xFFF6F8FB),
                            Color(0xFF4C5260),
                            Color(0xFFFFFFFF),
                            Color(0xFF6C7382),
                            Color(0xFFE4E8F0)
                        ),
                        center = center
                    ),
                    radius = radius - 1.dp.toPx(),
                    center = center
                )

                // 3. Inner Bezel Ridge Chamfer
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF262933), Color(0xFF101217)),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    ),
                    radius = radius - 3.5.dp.toPx(),
                    center = center
                )

                // 4. Polished Inner Silver Lip
                drawCircle(
                    color = Color(0xFFD4DAE6),
                    radius = radius - 4.5.dp.toPx(),
                    center = center,
                    style = Stroke(width = 0.8.dp.toPx())
                )

                // 5. Deep Obsidian Dial Face
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF181A22), Color(0xFF090A0D)),
                        center = center,
                        radius = radius - 5.dp.toPx()
                    ),
                    radius = radius - 5.dp.toPx(),
                    center = center
                )

                // 6. Subtle Convex Curved Glass Reflection Highlight (top arc)
                drawArc(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x33FFFFFF), Color(0x00FFFFFF)),
                        startY = 5.dp.toPx(),
                        endY = radius * 0.85f
                    ),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(5.dp.toPx(), 5.dp.toPx()),
                    size = Size(size.width - 10.dp.toPx(), (size.height - 10.dp.toPx()) * 0.65f)
                )
            }

            // Gauge Center Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                content()
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        // Band Label below the circular bezel (e.g. MHz or kHz)
        Text(
            text = bandLabel,
            fontFamily = PanasonicFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            color = Color(0xFF2E323E)
        )
    }
}

/**
 * Dual Retro Gauge Panel matching the user's reference image:
 * Left: Temperature + Textual Condition + 3D Cloud icon (with MHz at bottom)
 * Right: RAIN + Precipitation Chance % (with kHz at bottom)
 */
@Composable
fun RetroGaugePair(
    weather: WeatherData,
    onLeftGaugeClick: () -> Unit,
    onRightGaugeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // --- LEFT GAUGE: ACTUAL LOCATION, TEMPERATURE, CONDITION + 3D CLOUD ---
        CircularRadioGauge(
            diameter = 94.dp,
            bandLabel = "MHz",
            onClick = onLeftGaugeClick,
            modifier = Modifier.testTag("left_temperature_gauge")
        ) {
            // Actual Location (e.g. SAN ANTONIO)
            Text(
                text = weather.locationName.substringBefore(",").trim().uppercase(),
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                letterSpacing = 0.8.sp,
                color = Color(0xFFADB4C4),
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.testTag("gauge_location_text")
            )

            // Temperature with degree unit (e.g. 72°c)
            Text(
                text = "${weather.temperature.toInt()}${weather.unit.lowercase()}",
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
                letterSpacing = 0.3.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("gauge_temp_text")
            )

            // Textual weather condition (e.g. CLOUDY)
            Text(
                text = weather.conditionText.uppercase(),
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                letterSpacing = 0.6.sp,
                color = Color(0xFFDCDFE7),
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.testTag("gauge_condition_text")
            )

            Spacer(modifier = Modifier.height(1.dp))

            // 3D Soft Cloud Illustration
            Image(
                painter = painterResource(id = R.drawable.img_weather_cloud),
                contentDescription = "Weather condition illustration",
                modifier = Modifier
                    .size(width = 36.dp, height = 20.dp)
                    .clip(RoundedCornerShape(3.dp)),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.size(10.dp))

        // --- RIGHT GAUGE: RAIN & CHANCE PERCENTAGE ---
        CircularRadioGauge(
            diameter = 94.dp,
            bandLabel = "kHz",
            onClick = onRightGaugeClick,
            modifier = Modifier.testTag("right_rain_gauge")
        ) {
            Text(
                text = "RAIN",
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp,
                color = Color(0xFFADB4C4),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Always-on Rain Percentage (0-100%)
            Text(
                text = "${weather.rainChance}%",
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                letterSpacing = 0.5.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("gauge_rain_chance_text")
            )
        }
    }
}
