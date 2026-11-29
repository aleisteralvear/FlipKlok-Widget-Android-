package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.SoundEffectHelper
import kotlin.math.cos
import kotlin.math.sin

/**
 * Realistic Machined Aluminum Knob with radial metallic highlights,
 * central bevel, circular knurling rim, and engraved pointer groove.
 */
@Composable
fun MachinedKnob(
    angle: Float,
    diameter: Dp = 38.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedAngle by animateFloatAsState(
        targetValue = angle,
        animationSpec = tween(durationMillis = 280),
        label = "knob_angle"
    )

    Box(
        modifier = modifier
            .size(diameter)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Outer dark bezel drop shadow ring
            drawCircle(
                color = Color(0xFF181A20),
                radius = radius,
                center = center
            )

            // Machined outer ring with brushed radial aluminum gradient
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color(0xFFE6E9EE),
                        Color(0xFF8A909E),
                        Color(0xFFF0F3F8),
                        Color(0xFF717786),
                        Color(0xFFE6E9EE),
                        Color(0xFF8A909E),
                        Color(0xFFF0F3F8),
                        Color(0xFF717786),
                        Color(0xFFE6E9EE)
                    ),
                    center = center
                ),
                radius = radius - 1.dp.toPx(),
                center = center
            )

            // Knurled rim fine ring
            drawCircle(
                color = Color(0x33000000),
                radius = radius - 2.dp.toPx(),
                center = center,
                style = Stroke(width = 0.8.dp.toPx())
            )

            // Inner chamfer bevel
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFB8BFCB), Color(0xFF6B7280)),
                    center = center,
                    radius = radius * 0.75f
                ),
                radius = radius * 0.78f,
                center = center
            )

            // Center spun metal hub
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color(0xFFCCD2DC),
                        Color(0xFF9AA1AE),
                        Color(0xFFE8ECF2),
                        Color(0xFF888F9D),
                        Color(0xFFCCD2DC)
                    ),
                    center = center
                ),
                radius = radius * 0.58f,
                center = center
            )

            // Tiny center rivet
            drawCircle(
                color = Color(0xFF3B404E),
                radius = radius * 0.12f,
                center = center
            )

            // Engraved pointer notch rotated to angle
            rotate(degrees = animatedAngle, pivot = center) {
                val lineStart = Offset(center.x, center.y - radius * 0.35f)
                val lineEnd = Offset(center.x, center.y - radius + 1.5.dp.toPx())

                // Shadow under notch
                drawLine(
                    color = Color(0x80000000),
                    start = Offset(lineStart.x + 0.5f, lineStart.y),
                    end = Offset(lineEnd.x + 0.5f, lineEnd.y),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Black indicator notch
                drawLine(
                    color = Color(0xFF15171D),
                    start = lineStart,
                    end = lineEnd,
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/**
 * Machined Winged Switch Knob (used for SET DEG with °F / °C selection).
 * Has rectangular protruding wings on both sides like a vintage rotary toggle switch.
 */
@Composable
fun WingedSwitchKnob(
    isCelsius: Boolean,
    diameter: Dp = 38.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // °F is left (-45 deg), °C is right (+45 deg)
    val targetAngle = if (isCelsius) 45f else -45f
    val animatedAngle by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = tween(durationMillis = 260),
        label = "winged_angle"
    )

    Box(
        modifier = modifier
            .size(diameter)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Circular base ring
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color(0xFFE0E4EB),
                        Color(0xFF888F9E),
                        Color(0xFFEFF2F7),
                        Color(0xFF7A818F),
                        Color(0xFFE0E4EB)
                    ),
                    center = center
                ),
                radius = radius * 0.85f,
                center = center
            )
            drawCircle(
                color = Color(0xFF262A34),
                radius = radius * 0.85f,
                center = center,
                style = Stroke(width = 0.8.dp.toPx())
            )

            // Draw rotated wings
            rotate(degrees = animatedAngle, pivot = center) {
                val wingLength = radius * 0.95f
                val wingWidth = radius * 0.32f

                // Wing shadow
                drawRoundRect(
                    color = Color(0x66000000),
                    topLeft = Offset(center.x - wingLength, center.y - wingWidth / 2f + 1f),
                    size = androidx.compose.ui.geometry.Size(wingLength * 2f, wingWidth),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )

                // Wing aluminum body
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFCDD3DE), Color(0xFF767C8A), Color(0xFF4C5260))
                    ),
                    topLeft = Offset(center.x - wingLength, center.y - wingWidth / 2f),
                    size = androidx.compose.ui.geometry.Size(wingLength * 2f, wingWidth),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )

                // Wing center ridge line
                drawLine(
                    color = Color(0xFFFFFFFF),
                    start = Offset(center.x - wingLength + 1.dp.toPx(), center.y),
                    end = Offset(center.x + wingLength - 1.dp.toPx(), center.y),
                    strokeWidth = 0.8.dp.toPx()
                )

                // Center knob cap
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFB8BFCB), Color(0xFF565D6C)),
                        center = center,
                        radius = radius * 0.45f
                    ),
                    radius = radius * 0.45f,
                    center = center
                )
            }
        }
    }
}

/**
 * Vertical Knurled Slide Switch (used for SET ALARM and SET LOC).
 * Features a recessed vertical slot track with a machined chrome slide lever.
 */
@Composable
fun ThumbSlider(
    label: String,
    subLabel: String? = null,
    isActive: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Thumb position in slot: active moves thumb to lower/upper detent
    val thumbOffsetFraction by animateFloatAsState(
        targetValue = if (isActive) 0.68f else 0.32f,
        animationSpec = tween(durationMillis = 200),
        label = "thumb_pos"
    )

    Column(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontFamily = PanasonicFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.8.sp,
            color = Color(0xFF2B2E38)
        )
        if (subLabel != null) {
            Text(
                text = subLabel,
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = Color(0xFF2B2E38)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Vertical Track Slot (Embiggened for prominent tactile presence)
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(52.dp)
                .background(Color(0xFF0B0C0E), RoundedCornerShape(3.dp))
                .shadow(2.dp, RoundedCornerShape(3.dp), ambientColor = Color.Black)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackWidth = size.width
                val trackHeight = size.height

                // Inner slot shadow
                drawLine(
                    color = Color(0xFF000000),
                    start = Offset(1.dp.toPx(), 1.dp.toPx()),
                    end = Offset(1.dp.toPx(), trackHeight - 1.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx()
                )

                // Lever thumb
                val thumbH = 17.dp.toPx()
                val thumbW = trackWidth - 3.dp.toPx()
                val thumbY = (trackHeight - thumbH) * thumbOffsetFraction
                val thumbX = 1.5.dp.toPx()

                // Machined thumb body
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE8ECF2),
                            Color(0xFFBDC4D0),
                            Color(0xFF5A6170),
                            Color(0xFF3B404E)
                        )
                    ),
                    topLeft = Offset(thumbX, thumbY),
                    size = androidx.compose.ui.geometry.Size(thumbW, thumbH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )

                // Knurled thumb ridges (horizontal ribs)
                val ribY1 = thumbY + thumbH * 0.28f
                val ribY2 = thumbY + thumbH * 0.50f
                val ribY3 = thumbY + thumbH * 0.72f

                drawLine(
                    color = Color(0xFF21252D),
                    start = Offset(thumbX + 1.dp.toPx(), ribY1),
                    end = Offset(thumbX + thumbW - 1.dp.toPx(), ribY1),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = Color(0xFF21252D),
                    start = Offset(thumbX + 1.dp.toPx(), ribY2),
                    end = Offset(thumbX + thumbW - 1.dp.toPx(), ribY2),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = Color(0xFF21252D),
                    start = Offset(thumbX + 1.dp.toPx(), ribY3),
                    end = Offset(thumbX + thumbW - 1.dp.toPx(), ribY3),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }
    }
}

/**
 * Top Right "FLIP SPEED" Dial assembly with radial ticks from 1 to 9.
 * Clicking opens a modal where user enters 1-9 (5 default).
 * When set, dial pointer rotates to that position (-120 deg for 1, 0 deg for 5, +120 deg for 9).
 */
@Composable
fun FlipSpeedDial(
    speedLevel: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 9 positions: from -120° (speed 1) to +120° (speed 9)
    val targetAngle = -120f + ((speedLevel.coerceIn(1, 9) - 1) * 30f)

    Column(
        modifier = modifier.testTag("flip_speed_dial_container"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "FLIP SPEED",
            fontFamily = PanasonicFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            letterSpacing = 0.8.sp,
            color = Color(0xFFC0C7D5)
        )

        Spacer(modifier = Modifier.height(2.dp))

        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            // Radial Tick Marks (9 ticks for speeds 1 to 9)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f

                for (i in 1..9) {
                    val angleDeg = -120f + (i - 1) * 30f
                    val angleRad = Math.toRadians((angleDeg - 90).toDouble())

                    val tickStartR = radius - 0.5.dp.toPx()
                    val tickLen = if (i == 5 || i == 1 || i == 9) 4.5.dp.toPx() else 3.dp.toPx()
                    val tickEndR = tickStartR - tickLen

                    val startX = (center.x + tickStartR * cos(angleRad)).toFloat()
                    val startY = (center.y + tickStartR * sin(angleRad)).toFloat()
                    val endX = (center.x + tickEndR * cos(angleRad)).toFloat()
                    val endY = (center.y + tickEndR * sin(angleRad)).toFloat()

                    drawLine(
                        color = if (i == speedLevel) Color(0xFFFFFFFF) else Color(0xFF888F9E),
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = if (i == 5 || i == speedLevel) 1.5.dp.toPx() else 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Knob
            MachinedKnob(
                angle = targetAngle,
                diameter = 38.dp,
                onClick = onClick,
                modifier = Modifier.testTag("flip_speed_knob")
            )
        }
    }
}

/**
 * Top Right "FLIP SOUND" Dial assembly with OFF / ON positions.
 * Clicking toggles flip sound, and dial pointer rotates to point to OFF or ON.
 */
@Composable
fun FlipSoundDial(
    isSoundEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // OFF = -45 deg, ON = +45 deg
    val targetAngle = if (isSoundEnabled) 45f else -45f

    Column(
        modifier = modifier.testTag("flip_sound_dial_container"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "FLIP SOUND",
            fontFamily = PanasonicFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            letterSpacing = 0.8.sp,
            color = Color(0xFFC0C7D5)
        )

        Spacer(modifier = Modifier.height(2.dp))

        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            // OFF and ON labels at -45° and +45°
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f

                // OFF tick (-45°)
                val radOff = Math.toRadians((-45.0 - 90.0))
                val sOffX = (center.x + (radius - 0.5.dp.toPx()) * cos(radOff)).toFloat()
                val sOffY = (center.y + (radius - 0.5.dp.toPx()) * sin(radOff)).toFloat()
                val eOffX = (center.x + (radius - 4.5.dp.toPx()) * cos(radOff)).toFloat()
                val eOffY = (center.y + (radius - 4.5.dp.toPx()) * sin(radOff)).toFloat()
                drawLine(
                    color = if (!isSoundEnabled) Color.White else Color(0xFF888F9E),
                    start = Offset(sOffX, sOffY),
                    end = Offset(eOffX, eOffY),
                    strokeWidth = 1.6.dp.toPx()
                )

                // ON tick (+45°)
                val radOn = Math.toRadians((45.0 - 90.0))
                val sOnX = (center.x + (radius - 0.5.dp.toPx()) * cos(radOn)).toFloat()
                val sOnY = (center.y + (radius - 0.5.dp.toPx()) * sin(radOn)).toFloat()
                val eOnX = (center.x + (radius - 4.5.dp.toPx()) * cos(radOn)).toFloat()
                val eOnY = (center.y + (radius - 4.5.dp.toPx()) * sin(radOn)).toFloat()
                drawLine(
                    color = if (isSoundEnabled) Color.White else Color(0xFF888F9E),
                    start = Offset(sOnX, sOnY),
                    end = Offset(eOnX, eOnY),
                    strokeWidth = 1.6.dp.toPx()
                )
            }

            // OFF text on left, ON text on right
            Text(
                text = "OFF",
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = if (!isSoundEnabled) Color.White else Color(0xFF888F9E),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 1.dp)
            )

            Text(
                text = "ON",
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = if (isSoundEnabled) Color.White else Color(0xFF888F9E),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 1.dp)
            )

            // Knob
            MachinedKnob(
                angle = targetAngle,
                diameter = 38.dp,
                onClick = onClick,
                modifier = Modifier.testTag("flip_sound_knob")
            )
        }
    }
}

/**
 * Bottom Right "TUNING" Dial assembly with radial ticks.
 * "Tuning does nothing." When clicked, rotates with authentic tuner knob feel and sound.
 */
@Composable
fun TuningDial(
    modifier: Modifier = Modifier
) {
    var tuningAngle by remember { mutableFloatStateOf(-30f) }

    Column(
        modifier = modifier.testTag("tuning_dial_container"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TUNING",
            fontFamily = PanasonicFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            letterSpacing = 0.8.sp,
            color = Color(0xFF2B2E38)
        )

        Spacer(modifier = Modifier.height(2.dp))

        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            // Radio tuning dial tick marks
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f

                for (a in -120..120 step 30) {
                    val rad = Math.toRadians((a - 90).toDouble())
                    val sX = (center.x + (radius - 0.5.dp.toPx()) * cos(rad)).toFloat()
                    val sY = (center.y + (radius - 0.5.dp.toPx()) * sin(rad)).toFloat()
                    val eX = (center.x + (radius - 3.5.dp.toPx()) * cos(rad)).toFloat()
                    val eY = (center.y + (radius - 3.5.dp.toPx()) * sin(rad)).toFloat()
                    drawLine(
                        color = Color(0xFF4B505E),
                        start = Offset(sX, sY),
                        end = Offset(eX, eY),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }

            MachinedKnob(
                angle = tuningAngle,
                diameter = 38.dp,
                onClick = {
                    tuningAngle = (tuningAngle + 35f) % 360f
                    SoundEffectHelper.playMechanicalClick()
                },
                modifier = Modifier.testTag("tuning_knob")
            )
        }
    }
}

/**
 * Bottom Right "SET DEG" Dial assembly with °F and °C.
 * Winged switch knob rotates to point to °F or °C on click.
 */
@Composable
fun SetDegDial(
    isCelsius: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.testTag("set_deg_dial_container"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "SET DEG",
            fontFamily = PanasonicFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            letterSpacing = 0.8.sp,
            color = Color(0xFF2B2E38)
        )

        Spacer(modifier = Modifier.height(2.dp))

        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center
        ) {
            // °F on left, °C on right
            Text(
                text = "°F",
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                color = if (!isCelsius) Color(0xFF16181F) else Color(0xFF757D8E),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 1.dp)
            )

            Text(
                text = "°C",
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                color = if (isCelsius) Color(0xFF16181F) else Color(0xFF757D8E),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 1.dp)
            )

            WingedSwitchKnob(
                isCelsius = isCelsius,
                diameter = 38.dp,
                onClick = onClick,
                modifier = Modifier.testTag("set_deg_knob")
            )
        }
    }
}
