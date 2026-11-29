package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build

object WidgetTimeSyncHelper {

    const val FULL_TICK_REQUEST_CODE = 4040
    const val CLOCK_TICK_REQUEST_CODE = 4050
    const val INDUSTRIAL_TICK_REQUEST_CODE = 4060

    /**
     * Computes the exact epoch millis of the start of the next wall-clock minute (+50ms safety margin
     * so Calendar.getInstance() is guaranteed to read the new minute).
     */
    fun computeNextMinuteTriggerMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        return ((nowMillis / 60_000L) + 1L) * 60_000L + 50L
    }

    fun hasActiveWidgets(context: Context, providerClass: Class<*>): Boolean {
        return try {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, providerClass))
            ids.isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    fun canScheduleExactAlarmsCompat(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return try {
            alarmManager.canScheduleExactAlarms()
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Updates all placed instances of both widgets to current system phone time
     * and reschedules exact next-minute wakeups for active widgets.
     */
    fun syncAll(context: Context) {
        val appContext = context.applicationContext

        if (hasActiveWidgets(appContext, PanasonicFlipWidgetProvider::class.java)) {
            PanasonicFlipWidgetProvider.updateAllWidgets(appContext)
            scheduleNextMinuteTick(
                context = appContext,
                receiverClass = PanasonicFlipWidgetProvider::class.java,
                action = PanasonicFlipWidgetProvider.ACTION_TICK,
                requestCode = FULL_TICK_REQUEST_CODE
            )
        } else {
            cancelMinuteTick(
                context = appContext,
                receiverClass = PanasonicFlipWidgetProvider::class.java,
                action = PanasonicFlipWidgetProvider.ACTION_TICK,
                requestCode = FULL_TICK_REQUEST_CODE
            )
        }

        if (hasActiveWidgets(appContext, PanasonicClockWidgetProvider::class.java)) {
            PanasonicClockWidgetProvider.updateAllWidgets(appContext)
            scheduleNextMinuteTick(
                context = appContext,
                receiverClass = PanasonicClockWidgetProvider::class.java,
                action = PanasonicClockWidgetProvider.ACTION_CLOCK_TICK,
                requestCode = CLOCK_TICK_REQUEST_CODE
            )
        } else {
            cancelMinuteTick(
                context = appContext,
                receiverClass = PanasonicClockWidgetProvider::class.java,
                action = PanasonicClockWidgetProvider.ACTION_CLOCK_TICK,
                requestCode = CLOCK_TICK_REQUEST_CODE
            )
        }

        if (hasActiveWidgets(appContext, PanasonicIndustrialWidgetProvider::class.java)) {
            PanasonicIndustrialWidgetProvider.updateAllWidgets(appContext)
            scheduleNextMinuteTick(
                context = appContext,
                receiverClass = PanasonicIndustrialWidgetProvider::class.java,
                action = PanasonicIndustrialWidgetProvider.ACTION_INDUSTRIAL_TICK,
                requestCode = INDUSTRIAL_TICK_REQUEST_CODE
            )
        } else {
            cancelMinuteTick(
                context = appContext,
                receiverClass = PanasonicIndustrialWidgetProvider::class.java,
                action = PanasonicIndustrialWidgetProvider.ACTION_INDUSTRIAL_TICK,
                requestCode = INDUSTRIAL_TICK_REQUEST_CODE
            )
        }
    }

    fun scheduleNextMinuteTick(
        context: Context,
        receiverClass: Class<*>,
        action: String,
        requestCode: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, receiverClass).apply {
            this.action = action
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAtMillis = computeNextMinuteTriggerMillis()

        try {
            val useExact = canScheduleExactAlarmsCompat(context)
            if (useExact) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else {
                // Graceful fallback if exact alarms are revoked/restricted by user or OEM
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            }
        } catch (_: SecurityException) {
            // Fallback to inexact allow-while-idle alarm if SecurityException is raised
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } catch (_: Exception) {
            }
        } catch (_: Exception) {
        }
    }

    fun cancelMinuteTick(
        context: Context,
        receiverClass: Class<*>,
        action: String,
        requestCode: Int
    ) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, receiverClass).apply {
                this.action = action
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        } catch (_: Exception) {
        }
    }
}
