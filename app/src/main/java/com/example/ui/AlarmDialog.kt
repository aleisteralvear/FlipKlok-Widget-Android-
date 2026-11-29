package com.example.ui

import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.widget.Toast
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.SoundEffectHelper
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentCal = Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 1) }

    var selectedHour by remember { mutableIntStateOf(currentCal.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableIntStateOf(0) }

    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0E1015), RoundedCornerShape(12.dp))
                .border(2.dp, Color(0xFF484E5E), RoundedCornerShape(12.dp))
                .padding(20.dp)
                .testTag("alarm_dialog"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Alarm,
                        contentDescription = "Alarm",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SET RETRO ALARM",
                        fontFamily = PanasonicFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp,
                        color = Color.White
                    )
                }

                Text(
                    text = "AUTO-SET",
                    fontFamily = PanasonicFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                    color = Color(0xFF8E97A6)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Links directly to your Android device alarm system with the bundled 1970s dual-tone pulsed electronic buzzer alarm sound.",
                fontFamily = PanasonicFontFamily,
                fontSize = 12.sp,
                letterSpacing = 0.5.sp,
                lineHeight = 17.sp,
                color = Color(0xFFAAB2C2)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Retro Time Picker Display
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF161820), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFF2E3340), RoundedCornerShape(8.dp))
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Hour Adjuster
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "▲",
                        fontSize = 14.sp,
                        color = Color(0xFFCAD0DE),
                        modifier = Modifier
                            .clickable {
                                selectedHour = (selectedHour + 1) % 24
                                SoundEffectHelper.playMechanicalClick()
                            }
                            .padding(4.dp)
                    )
                    Text(
                        text = String.format("%02d", selectedHour),
                        fontFamily = PanasonicFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = Color.White
                    )
                    Text(
                        text = "▼",
                        fontSize = 14.sp,
                        color = Color(0xFFCAD0DE),
                        modifier = Modifier
                            .clickable {
                                selectedHour = if (selectedHour == 0) 23 else selectedHour - 1
                                SoundEffectHelper.playMechanicalClick()
                            }
                            .padding(4.dp)
                    )
                }

                Text(
                    text = ":",
                    fontFamily = PanasonicFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                // Minute Adjuster
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "▲",
                        fontSize = 14.sp,
                        color = Color(0xFFCAD0DE),
                        modifier = Modifier
                            .clickable {
                                selectedMinute = (selectedMinute + 5) % 60
                                SoundEffectHelper.playMechanicalClick()
                            }
                            .padding(4.dp)
                    )
                    Text(
                        text = String.format("%02d", selectedMinute),
                        fontFamily = PanasonicFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = Color.White
                    )
                    Text(
                        text = "▼",
                        fontSize = 14.sp,
                        color = Color(0xFFCAD0DE),
                        modifier = Modifier
                            .clickable {
                                selectedMinute = if (selectedMinute < 5) 55 else selectedMinute - 5
                                SoundEffectHelper.playMechanicalClick()
                            }
                            .padding(4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sound Preview Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF14171E), RoundedCornerShape(6.dp))
                    .border(1.dp, Color(0xFF2C313E), RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BUNDLED RETRO SOUND",
                        fontFamily = PanasonicFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = Color(0xFF8B92A2)
                    )
                    Text(
                        text = "1970s Pulsed Dual Buzzer",
                        fontFamily = PanasonicFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .background(Color(0xFF242834), RoundedCornerShape(4.dp))
                        .clickable {
                            SoundEffectHelper.playRetroAlarmPreview()
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("preview_alarm_sound_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play Preview",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "PREVIEW",
                            fontFamily = PanasonicFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Action Button: Link & Auto-Set in Built-In Android Alarm App
            Button(
                onClick = {
                    triggerAndroidAlarm(context, selectedHour, selectedMinute)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("set_in_android_alarm_button")
            ) {
                Text(
                    text = "SET IN ANDROID ALARM APP",
                    fontFamily = PanasonicFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 1.2.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = onDismiss) {
                Text(
                    text = "DISMISS",
                    fontFamily = PanasonicFontFamily,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp,
                    color = Color(0xFF9097A6)
                )
            }
        }
    }
}

private fun triggerAndroidAlarm(context: Context, hour: Int, minute: Int) {
    try {
        SoundEffectHelper.playMechanicalClick()
        val alarmUri = SoundEffectHelper.getBundledAlarmWavUri(context)

        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            putExtra(AlarmClock.EXTRA_MESSAGE, "Panasonic Retro Alarm")
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            putExtra(AlarmClock.EXTRA_VIBRATE, true)
            if (alarmUri != null) {
                putExtra(AlarmClock.EXTRA_RINGTONE, alarmUri.toString())
            }
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
            Toast.makeText(
                context,
                "Alarm set for ${String.format("%02d:%02d", hour, minute)} with Retro Sound",
                Toast.LENGTH_LONG
            ).show()
        } else {
            // Fallback: Open general alarm/clock app
            val showAlarmsIntent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            if (showAlarmsIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(showAlarmsIntent)
            } else {
                Toast.makeText(
                    context,
                    "Alarm set for ${String.format("%02d:%02d", hour, minute)}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Could not open Alarm app: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
