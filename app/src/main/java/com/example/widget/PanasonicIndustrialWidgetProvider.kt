package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.AlarmClock
import android.widget.RemoteViews
import com.example.R
import com.example.data.WeatherRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Third Widget Option:
 * Industrial Brushed Steel Flip Clock with corner Phillips screws, side louvers,
 * split-flap digits with brass retaining clips, and riveted bottom date nameplate.
 * Tapping anywhere on this widget opens the default Android Set Alarm application.
 */
class PanasonicIndustrialWidgetProvider : AppWidgetProvider() {

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle?
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateAppWidget(context, appWidgetManager, appWidgetId)
        scheduleNextMinuteTick(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
        scheduleNextMinuteTick(context)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scheduleNextMinuteTick(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        cancelMinuteTick(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == Intent.ACTION_TIME_TICK ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED ||
            action == ACTION_INDUSTRIAL_TICK
        ) {
            WidgetTimeSyncHelper.syncAll(context)
        }
    }

    companion object {
        const val ACTION_INDUSTRIAL_TICK = "com.aistudio.panasonicflip.ACTION_INDUSTRIAL_TICK"

        fun scheduleNextMinuteTick(context: Context) {
            WidgetTimeSyncHelper.scheduleNextMinuteTick(
                context = context.applicationContext,
                receiverClass = PanasonicIndustrialWidgetProvider::class.java,
                action = ACTION_INDUSTRIAL_TICK,
                requestCode = WidgetTimeSyncHelper.INDUSTRIAL_TICK_REQUEST_CODE
            )
        }

        fun cancelMinuteTick(context: Context) {
            WidgetTimeSyncHelper.cancelMinuteTick(
                context = context.applicationContext,
                receiverClass = PanasonicIndustrialWidgetProvider::class.java,
                action = ACTION_INDUSTRIAL_TICK,
                requestCode = WidgetTimeSyncHelper.INDUSTRIAL_TICK_REQUEST_CODE
            )
        }

        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, PanasonicIndustrialWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            for (id in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, id)
            }
        }

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val repo = WeatherRepository.getInstance(context)
            val is24H = repo.is24HourFormat.value

            val calendar = Calendar.getInstance()
            val rawHour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)
            val isPm = rawHour >= 12

            val hourString = if (is24H) {
                String.format(Locale.US, "%02d", rawHour)
            } else {
                val h = when {
                    rawHour == 0 -> 12
                    rawHour > 12 -> rawHour - 12
                    else -> rawHour
                }
                String.format(Locale.US, "%02d", h)
            }
            val minuteString = String.format(Locale.US, "%02d", minute)
            val amPmString = if (is24H) "" else if (isPm) "PM" else "AM"

            val hTens = hourString.getOrNull(0)?.toString() ?: "1"
            val hOnes = hourString.getOrNull(1)?.toString() ?: "2"
            val mTens = minuteString.getOrNull(0)?.toString() ?: "0"
            val mOnes = minuteString.getOrNull(1)?.toString() ?: "0"

            val dateFormat = SimpleDateFormat("EEEE, MMM d", Locale.US)
            val dateString = dateFormat.format(calendar.time).uppercase()

            val views = RemoteViews(context.packageName, R.layout.widget_panasonic_industrial)

            try {
                val industrialClockBmp = PanasonicWidgetRenderer.renderIndustrialClockChamber(
                    context = context,
                    hTens = hTens,
                    hOnes = hOnes,
                    mTens = mTens,
                    mOnes = mOnes,
                    amPm = amPmString,
                    is24H = is24H,
                    dateText = dateString,
                    widthPx = 880,
                    heightPx = 410
                )
                views.setImageViewBitmap(R.id.widget_industrial_chamber_img, industrialClockBmp)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // Tapping on this widget opens the default Android Set Alarm application
            val setAlarmIntent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val showAlarmsIntent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val targetIntent = if (setAlarmIntent.resolveActivity(context.packageManager) != null) {
                setAlarmIntent
            } else {
                showAlarmsIntent
            }

            val pendingAlarmIntent = PendingIntent.getActivity(
                context,
                203,
                targetIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            views.setOnClickPendingIntent(R.id.widget_industrial_root, pendingAlarmIntent)
            views.setOnClickPendingIntent(R.id.widget_industrial_chamber_img, pendingAlarmIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
