package com.example.ui

import java.text.SimpleDateFormat
import java.util.Locale
import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.WeatherRepository
import com.example.util.SoundEffectHelper
import com.example.widget.WidgetTimeSyncHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun RetroClockScreen(
    weatherRepository: WeatherRepository,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val weather by weatherRepository.weatherState.collectAsState()
    val is24H by weatherRepository.is24HourFormat.collectAsState()
    val isSoundEnabled by weatherRepository.isSoundEnabled.collectAsState()
    val isCelsius by weatherRepository.isCelsius.collectAsState()
    val flipSpeedLevel by weatherRepository.flipSpeedLevel.collectAsState()

    val flipDurationMs = WeatherRepository.speedLevelToDurationMs(flipSpeedLevel)

    // Dialog visibility states
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showAlarmDialog by remember { mutableStateOf(false) }
    var showLocationDialog by remember { mutableStateOf(false) }

    // Interactive slider switch animation states
    var isAlarmSliderActive by remember { mutableStateOf(false) }
    var isLocSliderActive by remember { mutableStateOf(false) }

    var isRefreshingWeather by remember { mutableStateOf(false) }

    // Real-time clock states
    var hoursString by remember { mutableStateOf("12") }
    var minutesString by remember { mutableStateOf("00") }
    var amPmString by remember { mutableStateOf("PM") }
    var dateString by remember { mutableStateOf("") }

    // Brief tap-to-flip preview offset that automatically returns to real phone time
    var testMinuteOffset by remember { mutableIntStateOf(0) }
    var resumeSyncTick by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Keep screen on while viewing clock
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Force immediate phone-time sync whenever app resumes
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                testMinuteOffset = 0
                resumeSyncTick++
                WidgetTimeSyncHelper.syncAll(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Automatically snap tap-to-flip preview back to exact phone time
    LaunchedEffect(testMinuteOffset) {
        if (testMinuteOffset != 0) {
            delay(1200L)
            testMinuteOffset = 0
        }
    }

    // Real-time Clock Loop aligned to exact second boundaries
    LaunchedEffect(is24H, testMinuteOffset, resumeSyncTick) {
        val dateFormat = SimpleDateFormat("EEEE, MMM d", Locale.US)
        var lastSyncedMinute = -1
        while (true) {
            val nowMs = System.currentTimeMillis()
            val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
            if (testMinuteOffset != 0) {
                cal.add(Calendar.MINUTE, testMinuteOffset)
            }
            val rawHour = cal.get(Calendar.HOUR_OF_DAY)
            val min = cal.get(Calendar.MINUTE)
            val isPm = rawHour >= 12

            val h = if (is24H) {
                String.format(Locale.US, "%02d", rawHour)
            } else {
                val h12 = if (rawHour % 12 == 0) 12 else rawHour % 12
                String.format(Locale.US, "%02d", h12)
            }
            val m = String.format(Locale.US, "%02d", min)
            val ap = if (isPm) "PM" else "AM"

            hoursString = h
            minutesString = m
            amPmString = ap
            dateString = dateFormat.format(cal.time).uppercase()

            if (testMinuteOffset == 0 && lastSyncedMinute != -1 && min != lastSyncedMinute) {
                WidgetTimeSyncHelper.syncAll(context)
            }
            if (testMinuteOffset == 0) {
                lastSyncedMinute = min
            }

            // Sleep precisely until the start of the next second (+25ms margin)
            val delayToNextSecond = (1000L - (nowMs % 1000L)) + 25L
            delay(delayToNextSecond)
        }
    }

    // Background weather refresh loop (every 20 minutes)
    LaunchedEffect(Unit) {
        while (true) {
            weatherRepository.refreshWeather()
            delay(20 * 60 * 1000L)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090A0E))
            .statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // THE COMPLETE PHYSICAL RETRO CLOCK CHASSIS
            PanasonicCabinetChassis(
                hours = hoursString,
                minutes = minutesString,
                amPm = amPmString,
                is24H = is24H,
                dateText = dateString,
                locationName = weather.locationName,
                flipSpeedLevel = flipSpeedLevel,
                durationMs = flipDurationMs,
                isSoundEnabled = isSoundEnabled,
                isCelsius = isCelsius,
                weather = weather,
                isRefreshing = isRefreshingWeather,
                isAlarmSliderActive = isAlarmSliderActive,
                isLocSliderActive = isLocSliderActive,
                onSpeedDialClick = {
                    SoundEffectHelper.playMechanicalClick()
                    showSpeedDialog = true
                },
                onSoundDialClick = {
                    weatherRepository.toggleSound()
                },
                onAlarmSwitchClick = {
                    SoundEffectHelper.playMechanicalClick()
                    isAlarmSliderActive = !isAlarmSliderActive
                    showAlarmDialog = true
                },
                onLocSwitchClick = {
                    SoundEffectHelper.playMechanicalClick()
                    isLocSliderActive = !isLocSliderActive
                    showLocationDialog = true
                },
                onLeftGaugeClick = {
                    showLocationDialog = true
                },
                onRightGaugeClick = {
                    if (!isRefreshingWeather) {
                        coroutineScope.launch {
                            isRefreshingWeather = true
                            weatherRepository.refreshWeather()
                            isRefreshingWeather = false
                        }
                    }
                },
                onSetDegClick = {
                    weatherRepository.toggleCelsius()
                },
                onDateClick = {
                    SoundEffectHelper.playMechanicalClick()
                },
                onLocationClick = {
                    showLocationDialog = true
                },
                onClockFaceTap = {
                    // Tap clock face to advance minute test flip
                    testMinuteOffset += 1
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 4x3 Widget Format Badge & Hint
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF141720))
                        .border(1.dp, Color(0xFF2E3342), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "4x3 HOMESCREEN WIDGET",
                        fontFamily = PanasonicFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.5.sp,
                        letterSpacing = 1.sp,
                        color = Color(0xFF9AA4B8)
                    )
                }

                Text(
                    text = "TAP FACE TO FLIP • TAP CONTROLS TO SET",
                    fontFamily = PanasonicFontFamily,
                    fontSize = 8.5.sp,
                    letterSpacing = 1.sp,
                    color = Color(0xFF555B6C)
                )
            }
        }

        // --- POPUP DIALOGS ---

        // 1. FLIP SPEED INPUT BOX (1 - 9)
        if (showSpeedDialog) {
            SpeedDialog(
                currentSpeed = flipSpeedLevel,
                onSpeedSelected = { newSpeed ->
                    weatherRepository.setFlipSpeedLevel(newSpeed)
                },
                onDismiss = { showSpeedDialog = false }
            )
        }

        // 2. SET ALARM (Auto-Set with bundled retro alarm sound)
        if (showAlarmDialog) {
            AlarmDialog(
                onDismiss = {
                    showAlarmDialog = false
                    isAlarmSliderActive = false
                }
            )
        }

        // 3. SET LOCATION (Manual or GPS Detect)
        if (showLocationDialog) {
            LocationDialog(
                currentLocation = weather.locationName,
                onLocationSelected = { loc ->
                    coroutineScope.launch {
                        weatherRepository.setLocation(loc)
                    }
                },
                onDismiss = {
                    showLocationDialog = false
                    isLocSliderActive = false
                },
                weatherRepository = weatherRepository
            )
        }
    }
}

/**
 * The Complete Physical Enclosure replicating the reference image:
 * - Real Walnut Wood Grain Cheeks (Left & Right) with organic fiber waves & lacquer shine
 * - Outer Chrome Framing Bevel
 * - Top Piano Black Gloss Display Chamber with 4 flip plates + central knurled wheel + speed/sound knobs
 * - Recessed location pill below flip cards
 * - Lower Horizontal Brushed Aluminum Faceplate with sliders, dual circular gauges, tuning knob, and winged deg switch
 * - Bottom Rubber Feet and PANALOGIC Metal Badge
 * - Compact 4x3 Android Homescreen Dimensions (336dp max width, ~235dp height)
 */
@Composable
fun PanasonicCabinetChassis(
    hours: String,
    minutes: String,
    amPm: String,
    is24H: Boolean,
    dateText: String,
    locationName: String,
    flipSpeedLevel: Int,
    durationMs: Int,
    isSoundEnabled: Boolean,
    isCelsius: Boolean,
    weather: com.example.data.WeatherData,
    isRefreshing: Boolean,
    isAlarmSliderActive: Boolean,
    isLocSliderActive: Boolean,
    onSpeedDialClick: () -> Unit,
    onSoundDialClick: () -> Unit,
    onAlarmSwitchClick: () -> Unit,
    onLocSwitchClick: () -> Unit,
    onLeftGaugeClick: () -> Unit,
    onRightGaugeClick: () -> Unit,
    onSetDegClick: () -> Unit,
    onDateClick: () -> Unit,
    onLocationClick: () -> Unit,
    onClockFaceTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cabinetShape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .widthIn(max = 376.dp)
            .fillMaxWidth()
            .shadow(16.dp, cabinetShape, ambientColor = Color.Black, spotColor = Color.Black)
            .background(Color(0xFF1B1D24), cabinetShape)
            .border(1.5.dp, Brush.verticalGradient(listOf(Color(0xFFD6DCE6), Color(0xFF5A6070), Color(0xFF22252D))), cabinetShape),
        contentAlignment = Alignment.Center
    ) {
        // Outer cabinet frame with wood grain side panels matching chassis height
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Wood Grain Cheek
            WoodGrainCheek(
                width = 15.dp,
                isLeft = true,
                modifier = Modifier
                    .width(15.dp)
                    .fillMaxHeight()
            )

            // Central Machine Body (Chrome Bezel Bordered)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(Color(0xFF0F1014))
                    .border(0.8.dp, Color(0xFF383C49))
            ) {
                // ==========================================
                // 1. TOP HALF: PIANO BLACK DISPLAY CHAMBER
                // ==========================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF191B22), Color(0xFF0B0C10), Color(0xFF040507))
                            )
                        )
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    // Subtle acrylic glass diagonal sheen
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawLine(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0x18FFFFFF), Color(0x00FFFFFF)),
                                start = Offset(0f, 0f),
                                end = Offset(size.width * 0.7f, size.height)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height * 0.6f),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left & Center: Flip Clock Chamber (interactive on tap to test flip)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onClockFaceTap
                                )
                        ) {
                            PanasonicFlipDisplayRow(
                                hours = hours,
                                minutes = minutes,
                                amPm = amPm,
                                is24H = is24H,
                                dateText = dateText,
                                durationMs = durationMs,
                                isSoundEnabled = isSoundEnabled,
                                onDateClick = onDateClick
                            )
                        }

                        // Right: Top Control Dials (FLIP SPEED & FLIP SOUND)
                        Column(
                            modifier = Modifier
                                .padding(end = 4.dp, top = 0.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // FLIP SPEED Dial (Opens 1-9 dialog, pointer rotates to position)
                            FlipSpeedDial(
                                speedLevel = flipSpeedLevel,
                                onClick = onSpeedDialClick
                            )

                            // FLIP SOUND Dial (Toggles OFF / ON, pointer rotates)
                            FlipSoundDial(
                                isSoundEnabled = isSoundEnabled,
                                onClick = onSoundDialClick
                            )
                        }
                    }
                }

                // Center Horizontal Bezel Dividing Seam
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFF040507), Color(0xFF4B5160), Color(0xFF171920))
                            )
                        )
                )

                // ==========================================
                // 2. BOTTOM HALF: BRUSHED ALUMINUM FACEPLATE
                // ==========================================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFC8CED9), Color(0xFF9CA4B3), Color(0xFFBAC1CF), Color(0xFF888FA0))
                            )
                        )
                ) {
                    // Brushed metal fine horizontal striations
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val stripeSpacing = 2.dp.toPx()
                        var y = 0f
                        while (y < size.height) {
                            val alpha = if ((y / stripeSpacing).toInt() % 2 == 0) 0.07f else 0.02f
                            drawLine(
                                color = Color.White.copy(alpha = alpha),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 0.8f
                            )
                            y += stripeSpacing
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Main Row: Left Sliders, Center Gauges, Right Knobs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // --- LEFT: VERTICAL THUMB SLIDERS (SET ALARM & SET LOC) ---
                            Column(
                                modifier = Modifier.padding(start = 2.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // SET ALARM Slider Switch
                                ThumbSlider(
                                    label = "SET",
                                    subLabel = "ALARM",
                                    isActive = isAlarmSliderActive,
                                    onClick = onAlarmSwitchClick,
                                    modifier = Modifier.testTag("set_alarm_slider")
                                )

                                // SET LOC Slider Switch
                                ThumbSlider(
                                    label = "SET",
                                    subLabel = "LOC",
                                    isActive = isLocSliderActive,
                                    onClick = onLocSwitchClick,
                                    modifier = Modifier.testTag("set_loc_slider")
                                )
                            }

                            // --- CENTER: DUAL CIRCULAR RETRO GAUGES ---
                            Box(contentAlignment = Alignment.Center) {
                                RetroGaugePair(
                                    weather = weather,
                                    onLeftGaugeClick = onLeftGaugeClick,
                                    onRightGaugeClick = onRightGaugeClick,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )

                                if (isRefreshing) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            // --- RIGHT: TUNING KNOB & SET DEG WINGED SWITCH ---
                            Column(
                                modifier = Modifier.padding(end = 2.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // TUNING Dial (Does nothing, rotates on click)
                                TuningDial()

                                // SET DEG Dial (°F / °C Winged Switch)
                                SetDegDial(
                                    isCelsius = isCelsius,
                                    onClick = onSetDegClick
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(5.dp))

                        // Bottom Metal Badge: PANALOGIC (Embossed black plate with white retro typography)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.width(24.dp))

                            // Central Badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(2.5.dp))
                                    .background(Color(0xFF101216))
                                    .border(1.dp, Color(0xFF6A7182), RoundedCornerShape(2.5.dp))
                                    .padding(horizontal = 16.dp, vertical = 2.5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "PANALOGIC",
                                    fontFamily = PanasonicFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    letterSpacing = 2.5.sp,
                                    color = Color.White
                                )
                            }

                            // Retro Panasonic Square Emblem Badge in bottom right corner
                            Box(
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .size(16.dp)
                                    .background(Color(0xFF181B22), RoundedCornerShape(2.dp))
                                    .border(0.8.dp, Color(0xFF555B6C), RoundedCornerShape(2.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(11.dp)) {
                                    drawCircle(
                                        color = Color(0xFFD0D5E2),
                                        radius = size.minDimension / 2.2f,
                                        style = Stroke(width = 1.dp.toPx())
                                    )
                                    drawLine(
                                        color = Color(0xFFD0D5E2),
                                        start = Offset(1.5.dp.toPx(), size.height / 2f),
                                        end = Offset(size.width - 1.5.dp.toPx(), size.height / 2f),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Right Wood Grain Cheek
            WoodGrainCheek(
                width = 15.dp,
                isLeft = false,
                modifier = Modifier
                    .width(15.dp)
                    .fillMaxHeight()
            )
        }

        // Small Black Rubber Foot Pads at bottom left and bottom right
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, bottom = 0.dp)
                .size(width = 18.dp, height = 3.dp)
                .background(Color(0xFF08090C), RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 0.dp)
                .size(width = 18.dp, height = 3.dp)
                .background(Color(0xFF08090C), RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
        )
    }
}

/**
 * Procedural Natural Walnut Wood Grain Side Panel with organic wood fibers,
 * warm amber-timber gradient, rounded outer edges, lacquer sheen, and chrome edge trim.
 */
@Composable
fun WoodGrainCheek(
    width: Dp,
    isLeft: Boolean,
    modifier: Modifier = Modifier
) {
    val cornerShape = if (isLeft) {
        RoundedCornerShape(topStart = 9.dp, bottomStart = 9.dp)
    } else {
        RoundedCornerShape(topEnd = 9.dp, bottomEnd = 9.dp)
    }

    Box(
        modifier = modifier
            .clip(cornerShape)
            .background(
                brush = Brush.horizontalGradient(
                    colors = if (isLeft) {
                        listOf(Color(0xFF2E170C), Color(0xFF5E341B), Color(0xFF422312), Color(0xFF26140B))
                    } else {
                        listOf(Color(0xFF26140B), Color(0xFF422312), Color(0xFF5E341B), Color(0xFF2E170C))
                    }
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Natural Wood Grain fibers (subtle organic wavy lines)
            val fiberCount = 22
            val spacing = h / (fiberCount + 1)

            for (i in 1..fiberCount) {
                val yBase = i * spacing
                val path = Path().apply {
                    moveTo(0f, yBase)
                    cubicTo(
                        w * 0.3f, yBase - 4.dp.toPx(),
                        w * 0.7f, yBase + 4.dp.toPx(),
                        w, yBase
                    )
                }
                drawPath(
                    path = path,
                    color = Color(0x28190B04),
                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // 2. Outer Edge Bevel Lacquer Sheen Highlight
            val highlightX = if (isLeft) 1.5.dp.toPx() else w - 1.5.dp.toPx()
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x10FFA86B), Color(0x40FFBE88), Color(0x15FFA86B))
                ),
                start = Offset(highlightX, 4.dp.toPx()),
                end = Offset(highlightX, h - 4.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )

            // 3. Inner Chrome Transition Strip adjoining central chassis
            val chromeX = if (isLeft) w - 1.dp.toPx() else 1.dp.toPx()
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFE2E6EE), Color(0xFF6B7282), Color(0xFFCAD0DC))
                ),
                start = Offset(chromeX, 0f),
                end = Offset(chromeX, h),
                strokeWidth = 1.2.dp.toPx()
            )

            // 4. Recessed Inner Shadow adjoining central chassis
            val shadowX = if (isLeft) w - 2.5.dp.toPx() else 2.5.dp.toPx()
            drawLine(
                color = Color(0x77000000),
                start = Offset(shadowX, 0f),
                end = Offset(shadowX, h),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}
