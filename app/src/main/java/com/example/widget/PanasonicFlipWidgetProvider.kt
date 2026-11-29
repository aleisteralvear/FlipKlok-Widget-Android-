package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.WeatherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class PanasonicFlipWidgetProvider : AppWidgetProvider() {

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle?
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
        if (action == ACTION_REFRESH_WEATHER) {
            CoroutineScope(Dispatchers.IO).launch {
                WeatherRepository.getInstance(context).refreshWeather()
                WidgetTimeSyncHelper.syncAll(context)
            }
        } else if (
            action == Intent.ACTION_TIME_TICK ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED ||
            action == ACTION_TICK
        ) {
            WidgetTimeSyncHelper.syncAll(context)
        }
    }

    companion object {
        const val ACTION_REFRESH_WEATHER = "com.aistudio.panasonicflip.ACTION_REFRESH_WEATHER"
        const val ACTION_TICK = "com.aistudio.panasonicflip.ACTION_TICK"

        fun scheduleNextMinuteTick(context: Context) {
            WidgetTimeSyncHelper.scheduleNextMinuteTick(
                context = context.applicationContext,
                receiverClass = PanasonicFlipWidgetProvider::class.java,
                action = ACTION_TICK,
                requestCode = WidgetTimeSyncHelper.FULL_TICK_REQUEST_CODE
            )
        }

        fun cancelMinuteTick(context: Context) {
            WidgetTimeSyncHelper.cancelMinuteTick(
                context = context.applicationContext,
                receiverClass = PanasonicFlipWidgetProvider::class.java,
                action = ACTION_TICK,
                requestCode = WidgetTimeSyncHelper.FULL_TICK_REQUEST_CODE
            )
        }

        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, PanasonicFlipWidgetProvider::class.java)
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
            val weather = repo.weatherState.value
            val is24H = repo.is24HourFormat.value
            val isCelsius = repo.isCelsius.value
            val flipSpeedLevel = repo.flipSpeedLevel.value
            val isSoundEnabled = repo.isSoundEnabled.value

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

            val cityOnly = weather.locationName.substringBefore(",").trim().uppercase()
            val tempString = "${weather.temperature.toInt()}°${weather.unit.lowercase()}"
            val conditionString = weather.conditionText.uppercase()

            val views = RemoteViews(context.packageName, R.layout.widget_panasonic_flip)

            try {
                // 1. Procedural Walnut Wood Grain Cheeks (with wavy fibers & lacquer sheen)
                val leftWoodBmp = PanasonicWidgetRenderer.renderWoodCheek(widthPx = 28, heightPx = 260, isLeft = true)
                val rightWoodBmp = PanasonicWidgetRenderer.renderWoodCheek(widthPx = 28, heightPx = 260, isLeft = false)
                views.setImageViewBitmap(R.id.widget_wood_left, leftWoodBmp)
                views.setImageViewBitmap(R.id.widget_wood_right, rightWoodBmp)

                // 2. Flip Clock Chamber (4 split flap plates + custom font + center knurled thumbwheel)
                val flipBmp = PanasonicWidgetRenderer.renderFlipChamber(
                    context = context,
                    hTens = hTens,
                    hOnes = hOnes,
                    mTens = mTens,
                    mOnes = mOnes,
                    amPm = amPmString,
                    is24H = is24H,
                    widthPx = 480,
                    heightPx = 200
                )
                views.setImageViewBitmap(R.id.widget_flip_display_img, flipBmp)

                // 3. Top Control Knobs (FLIP SPEED & FLIP SOUND machined aluminum dials - Embiggened)
                val topKnobsBmp = PanasonicWidgetRenderer.renderTopKnobs(
                    context = context,
                    flipSpeedLevel = flipSpeedLevel,
                    isSoundEnabled = isSoundEnabled,
                    widthPx = 140,
                    heightPx = 200
                )
                views.setImageViewBitmap(R.id.widget_top_knobs_img, topKnobsBmp)

                // 4. Recessed Date Pill Badge (custom retro font)
                val dateBmp = PanasonicWidgetRenderer.renderDatePill(
                    context = context,
                    dateText = dateString,
                    widthPx = 360,
                    heightPx = 44
                )
                views.setImageViewBitmap(R.id.widget_date_pill_img, dateBmp)

                // 5. Thumb Sliders (SET ALARM & SET LOC - Embiggened)
                val slidersBmp = PanasonicWidgetRenderer.renderSliders(
                    context = context,
                    widthPx = 130,
                    heightPx = 190
                )
                views.setImageViewBitmap(R.id.widget_sliders_img, slidersBmp)

                // 6. Left Circular Radio Gauge (MHz: City, Temp, Condition, Cloud - Embiggened)
                val leftGaugeBmp = PanasonicWidgetRenderer.renderLeftGauge(
                    context = context,
                    location = cityOnly,
                    tempString = tempString,
                    condition = conditionString,
                    sizePx = 220
                )
                views.setImageViewBitmap(R.id.widget_gauge_left_img, leftGaugeBmp)

                // 7. Right Circular Radio Gauge (kHz: RAIN, Rain Chance % - Embiggened)
                val rightGaugeBmp = PanasonicWidgetRenderer.renderRightGauge(
                    context = context,
                    rainChance = weather.rainChance,
                    sizePx = 220
                )
                views.setImageViewBitmap(R.id.widget_gauge_right_img, rightGaugeBmp)

                // 8. Lower Right Knobs (TUNING & SET DEG °F | °C - Embiggened)
                val bottomKnobsBmp = PanasonicWidgetRenderer.renderBottomKnobs(
                    context = context,
                    isCelsius = isCelsius,
                    widthPx = 130,
                    heightPx = 190
                )
                views.setImageViewBitmap(R.id.widget_bottom_knobs_img, bottomKnobsBmp)

                // 9. PANALOGIC Metal Plate Badge & Vintage Circular Emblem
                val badgeBmp = PanasonicWidgetRenderer.renderBadgeRow(
                    context = context,
                    widthPx = 360,
                    heightPx = 34
                )
                views.setImageViewBitmap(R.id.widget_panalogic_badge_img, badgeBmp)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // Tap on clock launches the main app
            val appIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingAppIntent = PendingIntent.getActivity(
                context,
                0,
                appIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_clock_click_area, pendingAppIntent)
            views.setOnClickPendingIntent(R.id.widget_root, pendingAppIntent)

            // Tap on weather area triggers weather refresh broadcast
            val refreshIntent = Intent(context, PanasonicFlipWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_WEATHER
            }
            val pendingRefreshIntent = PendingIntent.getBroadcast(
                context,
                1,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_weather_click_area, pendingRefreshIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
