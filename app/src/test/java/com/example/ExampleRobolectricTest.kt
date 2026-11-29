package com.example

import android.app.AlarmManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.widget.PanasonicClockWidgetProvider
import com.example.widget.PanasonicFlipWidgetProvider
import com.example.widget.PanasonicIndustrialWidgetProvider
import com.example.widget.PanasonicWidgetRenderer
import com.example.widget.WidgetTimeSyncHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Panasonic Flip", appName)
  }

  @Test
  fun `computeNextMinuteTriggerMillis aligns to exact next minute plus 50ms`() {
    val baseMinute = 1_700_000_040_000L // divisible by 60_000
    val trigger = WidgetTimeSyncHelper.computeNextMinuteTriggerMillis(baseMinute + 59_990L)
    assertEquals(baseMinute + 60_050L, trigger)

    val triggerAtStart = WidgetTimeSyncHelper.computeNextMinuteTriggerMillis(baseMinute)
    assertEquals(baseMinute + 60_050L, triggerAtStart)
  }

  @Test
  fun `scheduleNextMinuteTick registers alarm for all three widget providers`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val shadowAlarm = shadowOf(alarmManager)

    PanasonicFlipWidgetProvider.scheduleNextMinuteTick(context)
    assertEquals(1, shadowAlarm.scheduledAlarms.size)

    PanasonicClockWidgetProvider.scheduleNextMinuteTick(context)
    assertEquals(2, shadowAlarm.scheduledAlarms.size)

    PanasonicIndustrialWidgetProvider.scheduleNextMinuteTick(context)
    assertEquals(3, shadowAlarm.scheduledAlarms.size)
  }

  @Test
  fun `renderIndustrialClockChamber produces expected crisp bitmap`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val bmp = PanasonicWidgetRenderer.renderIndustrialClockChamber(
      context = context,
      hTens = "0",
      hOnes = "9",
      mTens = "2",
      mOnes = "8",
      amPm = "AM",
      is24H = false,
      dateText = "THURSDAY, NOV 26"
    )
    assertNotNull(bmp)
    assertEquals(880, bmp.width)
    assertEquals(410, bmp.height)
  }
}
