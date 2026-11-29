package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.util.SoundEffectHelper

val PanasonicFontFamily = FontFamily(
    Font(R.font.panasonic_flip_font, FontWeight.Bold)
)

/**
 * An individual split-flap leaf plate displaying a single digit character (0-9)
 * with authentic 3D rotation, top brass clip, horizontal crease, side pivot notches,
 * and pitch-varied flip audio.
 */
@Composable
fun SingleFlipPlate(
    targetChar: Char,
    plateIndex: Int,
    durationMs: Int,
    isSoundEnabled: Boolean,
    modifier: Modifier = Modifier,
    plateWidth: Dp = 38.dp,
    plateHeight: Dp = 80.dp,
    fontSize: Int = 54,
    amPmLabel: String? = null
) {
    var previousChar by remember { mutableStateOf(targetChar) }
    var currentChar by remember { mutableStateOf(targetChar) }
    val flipProgress = remember { Animatable(1f) }

    LaunchedEffect(targetChar) {
        if (targetChar != currentChar) {
            previousChar = currentChar
            currentChar = targetChar

            if (isSoundEnabled) {
                val staggerMs = (plateIndex * 18L)
                SoundEffectHelper.playPlateFlip(plateIndex = plateIndex, timingStaggerMs = staggerMs)
            }

            flipProgress.snapTo(0f)
            flipProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = durationMs.coerceIn(120, 750),
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    val halfHeight = plateHeight / 2
    val cardBg = Color(0xFF111216)
    val cardBorder = Color(0xFF262933)
    val textColor = Color.White

    Box(
        modifier = modifier
            .size(width = plateWidth, height = plateHeight)
            .shadow(4.dp, RoundedCornerShape(4.dp), ambientColor = Color.Black, spotColor = Color.Black)
            .background(cardBg, RoundedCornerShape(4.dp))
            .border(0.8.dp, cardBorder, RoundedCornerShape(4.dp))
            .testTag("flip_plate_$plateIndex")
    ) {
        // Static Background: Bottom half showing NEW (currentChar)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(halfHeight)
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
        ) {
            HalfPlateContent(
                char = currentChar,
                isTopHalf = false,
                plateHeight = plateHeight,
                fontSize = fontSize,
                textColor = textColor
            )
        }

        // Static Background: Top half showing OLD (previousChar) until flip crosses 90 deg
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(halfHeight)
                .align(Alignment.TopCenter)
                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
        ) {
            HalfPlateContent(
                char = if (flipProgress.value < 0.5f) previousChar else currentChar,
                isTopHalf = true,
                plateHeight = plateHeight,
                fontSize = fontSize,
                textColor = textColor
            )
        }

        // Animated Flap
        if (flipProgress.value < 1f) {
            if (flipProgress.value < 0.5f) {
                // Top flap falling forward (0 to -90 deg)
                val rotationAngle = -flipProgress.value * 180f
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(halfHeight)
                        .align(Alignment.TopCenter)
                        .graphicsLayer {
                            rotationX = rotationAngle
                            cameraDistance = 16f * density
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        }
                        .background(cardBg, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .border(0.8.dp, cardBorder, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                ) {
                    HalfPlateContent(
                        char = previousChar,
                        isTopHalf = true,
                        plateHeight = plateHeight,
                        fontSize = fontSize,
                        textColor = textColor
                    )

                    val shadowAlpha = (flipProgress.value * 1.5f).coerceIn(0f, 0.65f)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = shadowAlpha))
                    )
                }
            } else {
                // Bottom flap swinging down into place (+90 to 0 deg)
                val rotationAngle = 180f - (flipProgress.value * 180f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(halfHeight)
                        .align(Alignment.BottomCenter)
                        .graphicsLayer {
                            rotationX = rotationAngle
                            cameraDistance = 16f * density
                            transformOrigin = TransformOrigin(0.5f, 0f)
                        }
                        .background(cardBg, RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                        .border(0.8.dp, cardBorder, RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                        .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                ) {
                    HalfPlateContent(
                        char = currentChar,
                        isTopHalf = false,
                        plateHeight = plateHeight,
                        fontSize = fontSize,
                        textColor = textColor
                    )

                    val lightAlpha = ((1f - flipProgress.value) * 0.7f).coerceIn(0f, 0.5f)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = lightAlpha))
                    )
                }
            }
        }

        // Horizontal Split Seam Crease
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.4.dp)
                .align(Alignment.Center)
                .background(Color(0xFF07080A))
        )

        // Side Pivot Hinges / Notches
        Box(
            modifier = Modifier
                .size(width = 2.dp, height = 5.dp)
                .align(Alignment.CenterStart)
                .background(Color(0xFF08090C), RoundedCornerShape(topEnd = 1.dp, bottomEnd = 1.dp))
        )
        Box(
            modifier = Modifier
                .size(width = 2.dp, height = 5.dp)
                .align(Alignment.CenterEnd)
                .background(Color(0xFF08090C), RoundedCornerShape(topStart = 1.dp, bottomStart = 1.dp))
        )

        // Top Golden / Brass Retaining Clip
        Box(
            modifier = Modifier
                .size(width = 8.dp, height = 3.dp)
                .align(Alignment.TopCenter)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFB88E3E), Color(0xFFF3D58C), Color(0xFFA07B30))
                    ),
                    shape = RoundedCornerShape(bottomStart = 1.5.dp, bottomEnd = 1.5.dp)
                )
        )

        // AM / PM watermark in bottom left (Plate 0)
        if (amPmLabel != null) {
            Text(
                text = amPmLabel,
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                letterSpacing = 0.5.sp,
                color = Color(0xFFD0D5E2),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 3.dp, bottom = 2.5.dp)
            )
        }
    }
}

/**
 * Half-Plate character renderer precisely clipped at the split line.
 */
@Composable
private fun HalfPlateContent(
    char: Char,
    isTopHalf: Boolean,
    plateHeight: Dp,
    fontSize: Int,
    textColor: Color
) {
    val halfHeight = plateHeight / 2
    val textMeasurer = androidx.compose.ui.text.rememberTextMeasurer()
    val textStyle = androidx.compose.ui.text.TextStyle(
        fontFamily = PanasonicFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = fontSize.sp,
        letterSpacing = (-1).sp,
        color = textColor
    )
    val textLayoutResult = remember(char, fontSize) {
        textMeasurer.measure(
            text = char.toString(),
            style = textStyle
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(halfHeight)
            .clipToBounds()
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val totalPlateHeightPx = plateHeight.toPx()
            val fullPlateTopY = (totalPlateHeightPx - textLayoutResult.size.height) / 2f
            val fullPlateLeftX = (size.width - textLayoutResult.size.width) / 2f
            val targetY = if (isTopHalf) fullPlateTopY else (fullPlateTopY - size.height)

            clipRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height
            ) {
                // Subtle horizontal paper/matte leaf lines
                drawLine(
                    color = Color(0x0EFFFFFF),
                    start = Offset(0f, size.height * 0.45f),
                    end = Offset(size.width, size.height * 0.45f),
                    strokeWidth = 1f
                )

                drawText(
                    textLayoutResult = textLayoutResult,
                    topLeft = Offset(fullPlateLeftX, targetY)
                )
            }
        }
    }
}

/**
 * Knurled Bronze/Brass Thumbwheel cylinder located between hours and minutes plates,
 * visible exactly like the physical unit in the user's reference photograph.
 */
@Composable
fun KnurledBrassWheel(
    height: Dp = 66.dp,
    width: Dp = 10.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .background(Color(0xFF090A0D), RoundedCornerShape(2.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Draw bronze/brass metallic cylinder body
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF3E2D18),
                        Color(0xFF9E7C44),
                        Color(0xFFE2C485),
                        Color(0xFF7A5C2B),
                        Color(0xFF332412)
                    )
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )

            // Draw knurled teeth / ribbing across the cylinder
            val ribCount = 12
            val ribSpacing = size.height / (ribCount + 1)
            for (i in 1..ribCount) {
                val y = i * ribSpacing
                drawLine(
                    color = Color(0x77000000),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.2.dp.toPx()
                )
                drawLine(
                    color = Color(0x55FFF2CC),
                    start = Offset(0f, y + 1.dp.toPx()),
                    end = Offset(size.width, y + 1.dp.toPx()),
                    strokeWidth = 0.8.dp.toPx()
                )
            }
        }
    }
}

/**
 * The Complete Upper Panasonic Flip Clock Chamber matching the uploaded image:
 * - 4 Split Flap Plates:
 *   - Plate 0: Hour Tens (shows AM/PM)
 *   - Plate 1: Hour Ones
 *   - Knurled Brass Thumbwheel in center!
 *   - Plate 2: Minute Tens
 *   - Plate 3: Minute Ones
 * - Directly underneath: Recessed black location badge (e.g. "SAN ANTONIO, TX")
 */
@Composable
fun PanasonicFlipDisplayRow(
    hours: String,
    minutes: String,
    amPm: String,
    is24H: Boolean,
    dateText: String,
    durationMs: Int,
    isSoundEnabled: Boolean,
    modifier: Modifier = Modifier,
    onDateClick: () -> Unit = {}
) {
    val hPadded = hours.padStart(2, '0')
    val mPadded = minutes.padStart(2, '0')

    val hTens = hPadded.getOrNull(0) ?: '1'
    val hOnes = hPadded.getOrNull(1) ?: '2'
    val mTens = mPadded.getOrNull(0) ?: '0'
    val mOnes = mPadded.getOrNull(1) ?: '0'

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 4 Flip Plates with Central Knurled Wheel
        Row(
            modifier = Modifier.padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Plate 0: Hours Tens (with AM/PM)
            SingleFlipPlate(
                targetChar = hTens,
                plateIndex = 0,
                durationMs = durationMs,
                isSoundEnabled = isSoundEnabled,
                plateWidth = 38.dp,
                plateHeight = 80.dp,
                fontSize = 54,
                amPmLabel = if (!is24H) amPm else null
            )

            Spacer(modifier = Modifier.width(2.5.dp))

            // Plate 1: Hours Ones
            SingleFlipPlate(
                targetChar = hOnes,
                plateIndex = 1,
                durationMs = durationMs,
                isSoundEnabled = isSoundEnabled,
                plateWidth = 38.dp,
                plateHeight = 80.dp,
                fontSize = 54
            )

            Spacer(modifier = Modifier.width(4.dp))

            // Knurled Brass Cylinder separating Hours & Minutes
            KnurledBrassWheel(
                height = 66.dp,
                width = 10.dp
            )

            Spacer(modifier = Modifier.width(4.dp))

            // Plate 2: Minutes Tens
            SingleFlipPlate(
                targetChar = mTens,
                plateIndex = 2,
                durationMs = durationMs,
                isSoundEnabled = isSoundEnabled,
                plateWidth = 38.dp,
                plateHeight = 80.dp,
                fontSize = 54
            )

            Spacer(modifier = Modifier.width(2.5.dp))

            // Plate 3: Minutes Ones
            SingleFlipPlate(
                targetChar = mOnes,
                plateIndex = 3,
                durationMs = durationMs,
                isSoundEnabled = isSoundEnabled,
                plateWidth = 38.dp,
                plateHeight = 80.dp,
                fontSize = 54
            )
        }

        Spacer(modifier = Modifier.height(5.dp))

        // Recessed Date Pill Badge (e.g. SATURDAY, SEP 5) directly below the flip cards in former location position
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(2.5.dp))
                .background(Color(0xFF0A0B0E))
                .border(0.8.dp, Color(0xFF323642), RoundedCornerShape(2.5.dp))
                .clickable(onClick = onDateClick)
                .padding(horizontal = 10.dp, vertical = 2.dp)
                .testTag("date_pill_badge"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = dateText.uppercase(),
                fontFamily = PanasonicFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                letterSpacing = 1.2.sp,
                color = Color(0xFFD4D8E4),
                maxLines = 1
            )
        }
    }
}
