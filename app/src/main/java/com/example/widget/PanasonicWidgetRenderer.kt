package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.R
import kotlin.math.cos
import kotlin.math.sin

object PanasonicWidgetRenderer {

    private var cachedTypeface: Typeface? = null

    fun getTypeface(context: Context): Typeface {
        if (cachedTypeface == null) {
            cachedTypeface = try {
                ResourcesCompat.getFont(context, R.font.panasonic_flip_font) ?: Typeface.MONOSPACE
            } catch (_: Exception) {
                Typeface.MONOSPACE
            }
        }
        return cachedTypeface ?: Typeface.MONOSPACE
    }

    /**
     * Render the 4 split-flap flip plates + center knurled brass thumbwheel
     * matching the app's PanasonicFlipDisplayRow.
     */
    fun renderFlipChamber(
        context: Context,
        hTens: String,
        hOnes: String,
        mTens: String,
        mOnes: String,
        amPm: String,
        is24H: Boolean,
        widthPx: Int = 480,
        heightPx: Int = 200
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val typeface = getTypeface(context)

        val plateWidth = 92f
        val plateHeight = 180f
        val plateCorner = 8f
        val plateGap = 7f
        val wheelWidth = 24f
        val wheelHeight = 150f

        val totalRowWidth = (plateWidth * 4) + (plateGap * 2) + wheelWidth + 24f
        var currentX = (widthPx - totalRowWidth) / 2f
        val plateTopY = (heightPx - plateHeight) / 2f

        val digits = listOf(hTens, hOnes, mTens, mOnes)

        for (i in 0..3) {
            if (i == 2) {
                // Insert Knurled Brass Thumbwheel between hours and minutes
                currentX += 8f
                drawKnurledWheel(
                    canvas = canvas,
                    x = currentX,
                    topY = (heightPx - wheelHeight) / 2f,
                    width = wheelWidth,
                    height = wheelHeight
                )
                currentX += wheelWidth + 12f
            }

            val digit = digits[i]
            val showAmPm = (i == 0 && !is24H && amPm.isNotEmpty())
            val showJapan = (i == 3)

            drawSinglePlate(
                canvas = canvas,
                x = currentX,
                topY = plateTopY,
                width = plateWidth,
                height = plateHeight,
                corner = plateCorner,
                digit = digit,
                amPmLabel = if (showAmPm) amPm else null,
                showJapan = showJapan,
                typeface = typeface
            )

            currentX += plateWidth + (if (i == 0) plateGap else 0f)
        }

        return bitmap
    }

    private fun drawSinglePlate(
        canvas: Canvas,
        x: Float,
        topY: Float,
        width: Float,
        height: Float,
        corner: Float,
        digit: String,
        amPmLabel: String?,
        showJapan: Boolean,
        typeface: Typeface
    ) {
        val rect = RectF(x, topY, x + width, topY + height)
        val midY = topY + height / 2f

        // 1. Drop Shadow
        val shadowPaint = Paint().apply {
            color = Color.argb(130, 0, 0, 0)
            isAntiAlias = true
        }
        canvas.drawRoundRect(RectF(x, topY + 4f, x + width, topY + height + 5f), corner, corner, shadowPaint)

        // 2. Card Background with subtle top-to-bottom matte leaf gradient
        val cardPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                x, topY, x, topY + height,
                intArrayOf(Color.rgb(20, 22, 28), Color.rgb(13, 14, 18), Color.rgb(8, 9, 12)),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, corner, corner, cardPaint)

        // 3. Card Outer Border
        val borderPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 1.8f
            color = Color.rgb(44, 48, 60)
        }
        canvas.drawRoundRect(rect, corner, corner, borderPaint)

        // 4. Centered Retro Digit
        val digitPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.WHITE
            textSize = height * 0.72f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        val textBounds = Rect()
        digitPaint.getTextBounds(digit, 0, digit.length, textBounds)
        val textX = x + width / 2f
        val textY = midY + (textBounds.height() / 2f) - textBounds.bottom
        canvas.drawText(digit, textX, textY, digitPaint)

        // 5. Horizontal Center Crease / Split Seam
        val seamShadowPaint = Paint().apply {
            color = Color.argb(230, 4, 5, 7)
            strokeWidth = 3f
            isAntiAlias = true
        }
        canvas.drawLine(x + 1f, midY, x + width - 1f, midY, seamShadowPaint)

        val seamLightPaint = Paint().apply {
            color = Color.argb(35, 255, 255, 255)
            strokeWidth = 1f
            isAntiAlias = true
        }
        canvas.drawLine(x + 1f, midY + 1.8f, x + width - 1f, midY + 1.8f, seamLightPaint)

        // 6. Side Pivot Hinges / Notches
        val hingePaint = Paint().apply {
            color = Color.rgb(6, 7, 9)
            isAntiAlias = true
        }
        canvas.drawRect(x, midY - 6f, x + 3.5f, midY + 6f, hingePaint)
        canvas.drawRect(x + width - 3.5f, midY - 6f, x + width, midY + 6f, hingePaint)

        // 7. Top Golden / Brass Retaining Clip
        val clipWidth = 18f
        val clipHeight = 7f
        val clipX = x + (width - clipWidth) / 2f
        val clipRect = RectF(clipX, topY, clipX + clipWidth, topY + clipHeight)
        val clipPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                clipX, topY, clipX + clipWidth, topY,
                intArrayOf(Color.rgb(184, 142, 62), Color.rgb(243, 213, 140), Color.rgb(160, 123, 48)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(clipRect, 3f, 3f, clipPaint)

        // 8. AM/PM indicator on Plate 0
        if (amPmLabel != null) {
            val amPmPaint = Paint().apply {
                isAntiAlias = true
                this.typeface = typeface
                color = Color.rgb(208, 213, 226)
                textSize = 19f
                isFakeBoldText = true
            }
            canvas.drawText(amPmLabel, x + 7f, topY + height - 9f, amPmPaint)
        }

        // 9. JAPAN Vintage stamp on Plate 3
        if (showJapan) {
            val japanPaint = Paint().apply {
                isAntiAlias = true
                this.typeface = typeface
                color = Color.rgb(85, 95, 115)
                textSize = 14f
                textAlign = Paint.Align.RIGHT
                isFakeBoldText = true
            }
            canvas.drawText("JAPAN", x + width - 7f, topY + 22f, japanPaint)
        }
    }

    private fun drawKnurledWheel(
        canvas: Canvas,
        x: Float,
        topY: Float,
        width: Float,
        height: Float
    ) {
        val rect = RectF(x, topY, x + width, topY + height)
        val wheelPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                x, topY, x + width, topY,
                intArrayOf(
                    Color.rgb(62, 45, 24),
                    Color.rgb(158, 124, 68),
                    Color.rgb(226, 196, 133),
                    Color.rgb(122, 92, 43),
                    Color.rgb(51, 36, 18)
                ),
                floatArrayOf(0f, 0.25f, 0.5f, 0.8f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, 4f, 4f, wheelPaint)

        // Rib knurled teeth
        val ribCount = 13
        val ribSpacing = height / (ribCount + 1)
        val darkRibPaint = Paint().apply {
            color = Color.argb(160, 0, 0, 0)
            strokeWidth = 2.2f
            isAntiAlias = true
        }
        val lightRibPaint = Paint().apply {
            color = Color.argb(130, 255, 245, 210)
            strokeWidth = 1.2f
            isAntiAlias = true
        }

        for (i in 1..ribCount) {
            val y = topY + (i * ribSpacing)
            canvas.drawLine(x, y, x + width, y, darkRibPaint)
            canvas.drawLine(x, y + 1.5f, x + width, y + 1.5f, lightRibPaint)
        }
    }

    /**
     * Render the recessed Date Pill Badge matching the in-app date badge.
     */
    fun renderDatePill(
        context: Context,
        dateText: String,
        widthPx: Int = 360,
        heightPx: Int = 46
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val typeface = getTypeface(context)

        val pillRect = RectF(2f, 2f, widthPx - 2f, heightPx - 2f)

        // Background pill
        val bgPaint = Paint().apply {
            isAntiAlias = true
            color = Color.rgb(10, 11, 14)
        }
        canvas.drawRoundRect(pillRect, 8f, 8f, bgPaint)

        // Border
        val borderPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.rgb(50, 54, 66)
        }
        canvas.drawRoundRect(pillRect, 8f, 8f, borderPaint)

        // Date text
        val textPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.rgb(212, 216, 228)
            textSize = 21f
            letterSpacing = 0.08f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        val bounds = Rect()
        textPaint.getTextBounds(dateText, 0, dateText.length, bounds)
        val y = (heightPx / 2f) + (bounds.height() / 2f) - bounds.bottom
        canvas.drawText(dateText, widthPx / 2f, y, textPaint)

        return bitmap
    }

    /**
     * Render Top Knobs (FLIP SPEED & FLIP SOUND) with embiggened dials.
     */
    fun renderTopKnobs(
        context: Context,
        flipSpeedLevel: Int = 5,
        isSoundEnabled: Boolean = true,
        widthPx: Int = 140,
        heightPx: Int = 200
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val typeface = getTypeface(context)

        val labelPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.rgb(182, 191, 206)
            textSize = 19f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        // 1. FLIP SPEED
        canvas.drawText("FLIP SPEED", widthPx / 2f, 22f, labelPaint)
        val speedAngle = -60f + ((flipSpeedLevel - 1) * 15f)
        drawMachinedKnob(canvas, widthPx / 2f, 62f, radius = 34f, angleDeg = speedAngle)

        // 2. FLIP SOUND
        canvas.drawText("FLIP SOUND", widthPx / 2f, 124f, labelPaint)
        val soundAngle = if (isSoundEnabled) 35f else -35f
        drawMachinedKnob(canvas, widthPx / 2f, 162f, radius = 34f, angleDeg = soundAngle)

        return bitmap
    }

    private fun drawMachinedKnob(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        angleDeg: Float
    ) {
        // Outer bezel drop shadow
        val shadowPaint = Paint().apply {
            color = Color.argb(130, 0, 0, 0)
            isAntiAlias = true
        }
        canvas.drawCircle(cx, cy + 2.5f, radius + 1.5f, shadowPaint)

        // Sweep gradient outer machined aluminum ring
        val ringPaint = Paint().apply {
            isAntiAlias = true
            shader = SweepGradient(
                cx, cy,
                intArrayOf(
                    Color.rgb(230, 233, 238),
                    Color.rgb(138, 144, 158),
                    Color.rgb(240, 243, 248),
                    Color.rgb(113, 119, 134),
                    Color.rgb(230, 233, 238)
                ),
                null
            )
        }
        canvas.drawCircle(cx, cy, radius, ringPaint)

        // Inner chamfer
        val chamferPaint = Paint().apply {
            isAntiAlias = true
            shader = RadialGradient(
                cx, cy, radius * 0.75f,
                intArrayOf(Color.WHITE, Color.rgb(184, 191, 203), Color.rgb(107, 114, 128)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius * 0.78f, chamferPaint)

        // Spun center hub
        val hubPaint = Paint().apply {
            isAntiAlias = true
            shader = SweepGradient(
                cx, cy,
                intArrayOf(
                    Color.rgb(204, 210, 220),
                    Color.rgb(154, 161, 174),
                    Color.rgb(232, 236, 242),
                    Color.rgb(136, 143, 157),
                    Color.rgb(204, 210, 220)
                ),
                null
            )
        }
        canvas.drawCircle(cx, cy, radius * 0.58f, hubPaint)

        // Pointer notch rotated
        val rad = Math.toRadians(angleDeg.toDouble() - 90.0)
        val startX = (cx + cos(rad) * (radius * 0.35f)).toFloat()
        val startY = (cy + sin(rad) * (radius * 0.35f)).toFloat()
        val endX = (cx + cos(rad) * (radius * 0.88f)).toFloat()
        val endY = (cy + sin(rad) * (radius * 0.88f)).toFloat()

        val notchPaint = Paint().apply {
            color = Color.rgb(24, 26, 32)
            strokeWidth = 3.5f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }
        canvas.drawLine(startX, startY, endX, endY, notchPaint)
    }

    /**
     * Render Left Circular Radio Gauge (MHz) with Location, Temp, Condition, Cloud illustration.
     */
    fun renderLeftGauge(
        context: Context,
        location: String,
        tempString: String,
        condition: String,
        sizePx: Int = 220
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val typeface = getTypeface(context)

        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val radius = (sizePx / 2f) - 6f

        drawGaugeChassis(canvas, cx, cy, radius)

        // City Text (e.g. SAN ANTONIO)
        val cityPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.rgb(173, 180, 196)
            textSize = 22f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val safeCity = if (location.length > 12) location.take(11) + "…" else location
        canvas.drawText(safeCity, cx, cy - 36f, cityPaint)

        // Temperature (e.g. 72°c)
        val tempPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.WHITE
            textSize = 50f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText(tempString, cx, cy + 10f, tempPaint)

        // Weather Condition (e.g. CLOUDY)
        val condPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.rgb(220, 223, 231)
            textSize = 20f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText(condition, cx, cy + 36f, condPaint)

        // Cloud icon
        try {
            val cloudBmp = BitmapFactory.decodeResource(context.resources, R.drawable.img_weather_cloud)
            if (cloudBmp != null) {
                val dstWidth = 52f
                val dstHeight = 26f
                val dstRect = RectF(cx - (dstWidth / 2f), cy + 45f, cx + (dstWidth / 2f), cy + 45f + dstHeight)
                canvas.drawBitmap(cloudBmp, null, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
            }
        } catch (_: Exception) {}

        // MHz text at bottom outside gauge or at bottom of dial
        val mhzPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.rgb(46, 50, 62)
            textSize = 19f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("MHz", cx, sizePx - 3f, mhzPaint)

        return bitmap
    }

    /**
     * Render Right Circular Radio Gauge (kHz) with RAIN and percentage.
     */
    fun renderRightGauge(
        context: Context,
        rainChance: Int,
        sizePx: Int = 220
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val typeface = getTypeface(context)

        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val radius = (sizePx / 2f) - 6f

        drawGaugeChassis(canvas, cx, cy, radius)

        // RAIN Header
        val headerPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.rgb(173, 180, 196)
            textSize = 25f
            letterSpacing = 0.08f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("RAIN", cx, cy - 18f, headerPaint)

        // Rain percentage (e.g. 20%)
        val pctPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.WHITE
            textSize = 58f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("$rainChance%", cx, cy + 36f, pctPaint)

        // kHz label
        val khzPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.rgb(46, 50, 62)
            textSize = 19f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("kHz", cx, sizePx - 3f, khzPaint)

        return bitmap
    }

    private fun drawGaugeChassis(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        // Outer dark shadow
        val shadowPaint = Paint().apply {
            color = Color.rgb(20, 22, 28)
            isAntiAlias = true
        }
        canvas.drawCircle(cx, cy, radius, shadowPaint)

        // Heavy Chrome Bezel (Sweep gradient + linear shine)
        val chromePaint = Paint().apply {
            isAntiAlias = true
            shader = SweepGradient(
                cx, cy,
                intArrayOf(
                    Color.rgb(228, 232, 240),
                    Color.rgb(108, 115, 130),
                    Color.rgb(246, 248, 251),
                    Color.rgb(76, 82, 96),
                    Color.WHITE,
                    Color.rgb(108, 115, 130),
                    Color.rgb(228, 232, 240)
                ),
                null
            )
        }
        canvas.drawCircle(cx, cy, radius - 2f, chromePaint)

        // Inner Bezel Ridge Chamfer
        val chamferPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                cx - radius, cy - radius, cx + radius, cy + radius,
                intArrayOf(Color.rgb(38, 41, 51), Color.rgb(16, 18, 23)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius - 7f, chamferPaint)

        // Polished Inner Silver Lip
        val lipPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 1.8f
            color = Color.rgb(212, 218, 230)
        }
        canvas.drawCircle(cx, cy, radius - 9f, lipPaint)

        // Deep Obsidian Dial Face
        val dialPaint = Paint().apply {
            isAntiAlias = true
            shader = RadialGradient(
                cx, cy, radius - 10f,
                intArrayOf(Color.rgb(24, 26, 34), Color.rgb(9, 10, 13)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius - 10f, dialPaint)

        // Curved Glass Reflection Arc at Top
        val glarePaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                cx, cy - radius + 10f, cx, cy,
                intArrayOf(Color.argb(70, 255, 255, 255), Color.argb(0, 255, 255, 255)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawArc(
            RectF(cx - radius + 10f, cy - radius + 10f, cx + radius - 10f, cy + 5f),
            180f, 180f, true, glarePaint
        )
    }

    /**
     * Render Left Sliders (SET ALARM & SET LOC) with embiggened switches.
     */
    fun renderSliders(
        context: Context,
        isAlarmActive: Boolean = false,
        isLocActive: Boolean = false,
        widthPx: Int = 130,
        heightPx: Int = 190
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val typeface = getTypeface(context)

        val labelPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.rgb(38, 42, 52)
            textSize = 17f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        // SET ALARM
        canvas.drawText("SET", widthPx / 2f, 18f, labelPaint)
        canvas.drawText("ALARM", widthPx / 2f, 35f, labelPaint)
        drawSliderTrack(canvas, widthPx / 2f - 14f, 42f, width = 28f, height = 48f, isActive = isAlarmActive)

        // SET LOC
        canvas.drawText("SET", widthPx / 2f, 110f, labelPaint)
        canvas.drawText("LOC", widthPx / 2f, 127f, labelPaint)
        drawSliderTrack(canvas, widthPx / 2f - 14f, 134f, width = 28f, height = 48f, isActive = isLocActive)

        return bitmap
    }

    private fun drawSliderTrack(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        isActive: Boolean
    ) {
        val trackRect = RectF(x, y, x + width, y + height)
        val trackPaint = Paint().apply {
            isAntiAlias = true
            color = Color.rgb(10, 11, 14)
        }
        canvas.drawRoundRect(trackRect, 5f, 5f, trackPaint)

        val borderPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
            color = Color.rgb(60, 65, 78)
        }
        canvas.drawRoundRect(trackRect, 5f, 5f, borderPaint)

        // Thumb Lever
        val thumbHeight = 19f
        val thumbY = if (isActive) y + 2.5f else y + height - thumbHeight - 2.5f
        val thumbRect = RectF(x + 2f, thumbY, x + width - 2f, thumbY + thumbHeight)

        val thumbPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                x, thumbY, x + width, thumbY,
                intArrayOf(Color.rgb(180, 186, 198), Color.rgb(230, 235, 244), Color.rgb(140, 147, 160)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(thumbRect, 3.5f, 3.5f, thumbPaint)

        // Ridges on thumb
        val ridgePaint = Paint().apply {
            color = Color.argb(130, 0, 0, 0)
            strokeWidth = 1.8f
        }
        canvas.drawLine(x + 3.5f, thumbY + 5f, x + width - 3.5f, thumbY + 5f, ridgePaint)
        canvas.drawLine(x + 3.5f, thumbY + 9.5f, x + width - 3.5f, thumbY + 9.5f, ridgePaint)
        canvas.drawLine(x + 3.5f, thumbY + 14f, x + width - 3.5f, thumbY + 14f, ridgePaint)
    }

    /**
     * Render Lower Right Knobs (TUNING & SET DEG) with embiggened dials.
     */
    fun renderBottomKnobs(
        context: Context,
        isCelsius: Boolean = true,
        widthPx: Int = 130,
        heightPx: Int = 190
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val typeface = getTypeface(context)

        val labelPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.rgb(38, 42, 52)
            textSize = 17f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        // TUNING
        canvas.drawText("TUNING", widthPx / 2f, 18f, labelPaint)
        drawMachinedKnob(canvas, widthPx / 2f, 56f, radius = 32f, angleDeg = 120f)

        // SET DEG
        canvas.drawText("SET DEG", widthPx / 2f, 108f, labelPaint)
        val degToggleText = if (isCelsius) "°F | [°C]" else "[°F] | °C"
        val degPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.rgb(24, 27, 34)
            textSize = 17f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        drawMachinedKnob(canvas, widthPx / 2f, 146f, radius = 32f, angleDeg = if (isCelsius) 45f else -45f)
        canvas.drawText(degToggleText, widthPx / 2f, 185f, degPaint)

        return bitmap
    }

    /**
     * Render PANALOGIC Bottom Badge and Vintage Emblem.
     */
    fun renderBadgeRow(
        context: Context,
        widthPx: Int = 360,
        heightPx: Int = 34
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val typeface = getTypeface(context)

        // Center PANALOGIC plate
        val plateWidth = 140f
        val plateHeight = 22f
        val plateX = (widthPx - plateWidth) / 2f
        val plateY = (heightPx - plateHeight) / 2f
        val plateRect = RectF(plateX, plateY, plateX + plateWidth, plateY + plateHeight)

        val platePaint = Paint().apply {
            isAntiAlias = true
            color = Color.rgb(16, 18, 22)
        }
        canvas.drawRoundRect(plateRect, 5f, 5f, platePaint)

        val plateBorder = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            color = Color.rgb(106, 113, 130)
        }
        canvas.drawRoundRect(plateRect, 5f, 5f, plateBorder)

        val textPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.WHITE
            textSize = 15f
            letterSpacing = 0.22f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val bounds = Rect()
        textPaint.getTextBounds("PANALOGIC", 0, 9, bounds)
        val ty = plateY + (plateHeight / 2f) + (bounds.height() / 2f) - bounds.bottom
        canvas.drawText("PANALOGIC", widthPx / 2f, ty, textPaint)

        // Right circular vintage emblem badge
        val emblemX = widthPx - 28f
        val emblemY = heightPx / 2f
        val emblemRadius = 10f

        val emblemBg = Paint().apply {
            isAntiAlias = true
            color = Color.rgb(24, 27, 34)
        }
        canvas.drawCircle(emblemX, emblemY, emblemRadius, emblemBg)

        val emblemBorder = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
            color = Color.rgb(85, 91, 108)
        }
        canvas.drawCircle(emblemX, emblemY, emblemRadius, emblemBorder)

        val emblemLine = Paint().apply {
            isAntiAlias = true
            strokeWidth = 1.4f
            color = Color.rgb(208, 213, 226)
        }
        canvas.drawLine(emblemX - 6f, emblemY, emblemX + 6f, emblemY, emblemLine)

        return bitmap
    }

    /**
     * Procedural Natural Walnut Wood Grain Side Panel with 22 organic wavy fibers,
     * warm amber-timber gradient, rounded outer edges, lacquer sheen, and chrome edge trim.
     */
    fun renderWoodCheek(
        widthPx: Int = 36,
        heightPx: Int = 360,
        isLeft: Boolean = true
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val w = widthPx.toFloat()
        val h = heightPx.toFloat()

        // 1. Base Walnut Gradient
        val gradientColors = if (isLeft) {
            intArrayOf(Color.rgb(46, 23, 12), Color.rgb(94, 52, 27), Color.rgb(66, 35, 18), Color.rgb(38, 20, 11))
        } else {
            intArrayOf(Color.rgb(38, 20, 11), Color.rgb(66, 35, 18), Color.rgb(94, 52, 27), Color.rgb(46, 23, 12))
        }

        val basePaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(0f, 0f, w, 0f, gradientColors, null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, basePaint)

        // 2. Natural Wood Grain wavy fibers
        val fiberCount = 24
        val spacing = h / (fiberCount + 1)
        val fiberPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
            strokeCap = Paint.Cap.ROUND
            color = Color.argb(45, 25, 11, 4)
        }

        for (i in 1..fiberCount) {
            val yBase = i * spacing
            val path = Path().apply {
                moveTo(0f, yBase)
                cubicTo(
                    w * 0.3f, yBase - 8f,
                    w * 0.7f, yBase + 8f,
                    w, yBase
                )
            }
            canvas.drawPath(path, fiberPaint)
        }

        // 3. Outer Edge Bevel Lacquer Sheen Highlight
        val highlightX = if (isLeft) 3f else w - 3f
        val sheenPaint = Paint().apply {
            isAntiAlias = true
            strokeWidth = 2f
            shader = LinearGradient(
                highlightX, 8f, highlightX, h - 8f,
                intArrayOf(Color.argb(20, 255, 168, 107), Color.argb(80, 255, 190, 136), Color.argb(25, 255, 168, 107)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawLine(highlightX, 8f, highlightX, h - 8f, sheenPaint)

        // 4. Inner Chrome Transition Strip adjoining central chassis
        val chromeX = if (isLeft) w - 2f else 2f
        val chromePaint = Paint().apply {
            isAntiAlias = true
            strokeWidth = 2.4f
            shader = LinearGradient(
                chromeX, 0f, chromeX, h,
                intArrayOf(Color.rgb(226, 230, 238), Color.rgb(107, 114, 130), Color.rgb(202, 208, 220)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawLine(chromeX, 0f, chromeX, h, chromePaint)

        // 5. Recessed Inner Shadow
        val shadowX = if (isLeft) w - 4f else 4f
        val shadowPaint = Paint().apply {
            isAntiAlias = true
            strokeWidth = 3f
            color = Color.argb(120, 0, 0, 0)
        }
        canvas.drawLine(shadowX, 0f, shadowX, h, shadowPaint)

        return bitmap
    }

    /**
     * Complete Upper Flip Clock encased in rich Walnut Wood casing with Chrome Bezel.
     * Used for the second widget option.
     */
    fun renderWoodClockChamber(
        context: Context,
        hTens: String,
        hOnes: String,
        mTens: String,
        mOnes: String,
        amPm: String,
        is24H: Boolean,
        dateText: String,
        widthPx: Int = 480,
        heightPx: Int = 240
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val typeface = getTypeface(context)

        val w = widthPx.toFloat()
        val h = heightPx.toFloat()

        // 1. Outer Walnut Wood Casing Background
        val woodPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                0f, 0f, 0f, h,
                intArrayOf(
                    Color.rgb(46, 23, 12),
                    Color.rgb(84, 46, 24),
                    Color.rgb(58, 30, 16),
                    Color.rgb(38, 20, 11)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(RectF(0f, 0f, w, h), 16f, 16f, woodPaint)

        // 2. Natural Wood Grain wavy fibers across the casing
        val fiberPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(40, 20, 9, 3)
        }
        val fiberCount = 18
        val spacing = h / (fiberCount + 1)
        for (i in 1..fiberCount) {
            val yBase = i * spacing
            val path = Path().apply {
                moveTo(0f, yBase)
                cubicTo(w * 0.3f, yBase - 6f, w * 0.7f, yBase + 6f, w, yBase)
            }
            canvas.drawPath(path, fiberPaint)
        }

        // 3. Wood Casing Lacquer Bevel Edge
        val woodBorderPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(Color.rgb(180, 110, 65), Color.rgb(65, 33, 16), Color.rgb(30, 15, 8)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(RectF(1.2f, 1.2f, w - 1.2f, h - 1.2f), 16f, 16f, woodBorderPaint)

        // 4. Recessed Inner Chrome Bezel
        val marginX = 14f
        val marginY = 12f
        val innerRect = RectF(marginX, marginY, w - marginX, h - marginY)

        val chromePaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                marginX, marginY, w - marginX, h - marginY,
                intArrayOf(
                    Color.rgb(235, 238, 245),
                    Color.rgb(120, 126, 140),
                    Color.rgb(245, 248, 252),
                    Color.rgb(85, 91, 105),
                    Color.rgb(220, 224, 232)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(innerRect, 10f, 10f, chromePaint)

        // 5. Piano Black Display Chamber
        val chamberMargin = 3f
        val chamberRect = RectF(
            innerRect.left + chamberMargin,
            innerRect.top + chamberMargin,
            innerRect.right - chamberMargin,
            innerRect.bottom - chamberMargin
        )
        val chamberPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                0f, chamberRect.top, 0f, chamberRect.bottom,
                intArrayOf(Color.rgb(16, 18, 24), Color.rgb(8, 9, 12), Color.rgb(4, 5, 7)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(chamberRect, 8f, 8f, chamberPaint)

        // 6. Flip Card Dimensions & Layout
        val availableH = chamberRect.height()
        val plateHeight = availableH * 0.68f
        val plateWidth = plateHeight * 0.52f
        val plateGap = 6f
        val wheelWidth = plateWidth * 0.28f
        val wheelHeight = plateHeight * 0.85f

        val totalFlipWidth = (plateWidth * 4) + (plateGap * 2) + wheelWidth + 18f
        var currentX = chamberRect.left + (chamberRect.width() - totalFlipWidth) / 2f
        val plateTopY = chamberRect.top + (availableH * 0.08f)

        val digits = listOf(hTens, hOnes, mTens, mOnes)

        for (i in 0..3) {
            if (i == 2) {
                currentX += 6f
                drawKnurledWheel(
                    canvas = canvas,
                    x = currentX,
                    topY = plateTopY + (plateHeight - wheelHeight) / 2f,
                    width = wheelWidth,
                    height = wheelHeight
                )
                currentX += wheelWidth + 10f
            }

            val digit = digits[i]
            val showAmPm = (i == 0 && !is24H && amPm.isNotEmpty())
            val showJapan = (i == 3)

            drawSinglePlate(
                canvas = canvas,
                x = currentX,
                topY = plateTopY,
                width = plateWidth,
                height = plateHeight,
                corner = 6f,
                digit = digit,
                amPmLabel = if (showAmPm) amPm else null,
                showJapan = showJapan,
                typeface = typeface
            )

            currentX += plateWidth + (if (i == 0) plateGap else 0f)
        }

        // 7. Recessed Date Pill Badge at bottom of chamber
        val pillWidth = chamberRect.width() * 0.62f
        val pillHeight = availableH * 0.16f
        val pillX = chamberRect.left + (chamberRect.width() - pillWidth) / 2f
        val pillY = chamberRect.bottom - pillHeight - 8f
        val pillRect = RectF(pillX, pillY, pillX + pillWidth, pillY + pillHeight)

        val pillBg = Paint().apply {
            isAntiAlias = true
            color = Color.rgb(10, 11, 15)
        }
        canvas.drawRoundRect(pillRect, 6f, 6f, pillBg)

        val pillBorder = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
            color = Color.rgb(46, 50, 62)
        }
        canvas.drawRoundRect(pillRect, 6f, 6f, pillBorder)

        val textPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.rgb(208, 214, 226)
            textSize = pillHeight * 0.58f
            letterSpacing = 0.08f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        val bounds = Rect()
        textPaint.getTextBounds(dateText, 0, dateText.length, bounds)
        val ty = pillY + (pillHeight / 2f) + (bounds.height() / 2f) - bounds.bottom
        canvas.drawText(dateText, pillX + pillWidth / 2f, ty, textPaint)

        return bitmap
    }

    /**
     * Third Widget Option:
     * Industrial Brushed Steel Flip Clock with corner Phillips screws, side louvers,
     * brass top retaining clips, hinge barrels, and a riveted bottom date nameplate.
     */
    fun renderIndustrialClockChamber(
        context: Context,
        hTens: String,
        hOnes: String,
        mTens: String,
        mOnes: String,
        amPm: String,
        is24H: Boolean,
        dateText: String,
        widthPx: Int = 880,
        heightPx: Int = 410
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val typeface = getTypeface(context)

        canvas.save()
        canvas.scale(widthPx / 880f, heightPx / 410f)

        val w = 880f
        val h = 410f
        val outerRect = RectF(2f, 2f, w - 2f, h - 2f)

        // 1. Brushed Steel Outer Chassis
        val steelBasePaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                0f, 0f, 0f, h,
                intArrayOf(
                    Color.rgb(206, 211, 219),
                    Color.rgb(154, 160, 170),
                    Color.rgb(188, 194, 203),
                    Color.rgb(112, 118, 128),
                    Color.rgb(162, 168, 177),
                    Color.rgb(88, 93, 102)
                ),
                floatArrayOf(0f, 0.12f, 0.45f, 0.78f, 0.92f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(outerRect, 28f, 28f, steelBasePaint)

        // Horizontal brushed steel hairline grain clipped inside chassis
        canvas.save()
        val clipPath = Path().apply { addRoundRect(outerRect, 28f, 28f, Path.Direction.CW) }
        canvas.clipPath(clipPath)
        val grainPaint = Paint().apply {
            strokeWidth = 1.1f
            isAntiAlias = false
        }
        var yLine = 4f
        var idx = 0
        while (yLine < h - 4f) {
            val light = (idx % 3 == 0)
            val alpha = when (idx % 5) {
                0 -> 26
                1 -> 14
                2 -> 20
                3 -> 10
                else -> 18
            }
            grainPaint.color = if (light) Color.argb(alpha, 255, 255, 255) else Color.argb(alpha, 15, 18, 22)
            canvas.drawLine(0f, yLine, w, yLine, grainPaint)
            yLine += 2.6f
            idx++
        }
        canvas.restore()

        // Outer metallic chamfer edge
        val outerHighlightPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            shader = LinearGradient(
                0f, 0f, 0f, h,
                intArrayOf(Color.rgb(236, 240, 246), Color.rgb(130, 136, 146), Color.rgb(42, 46, 52)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(RectF(3f, 3f, w - 3f, h - 3f), 27f, 27f, outerHighlightPaint)

        // 2. Four Corner Phillips-Head Screws
        drawPhillipsScrew(canvas, 42f, 42f, 17f)
        drawPhillipsScrew(canvas, w - 42f, 42f, 17f)
        drawPhillipsScrew(canvas, 42f, h - 42f, 17f)
        drawPhillipsScrew(canvas, w - 42f, h - 42f, 17f)

        // 3. Left & Right Ventilation Louvers (10 recessed horizontal slots each)
        drawSideLouvers(canvas, leftX = 20f, width = 44f, startY = 104f, count = 10, stepY = 20.5f)
        drawSideLouvers(canvas, leftX = w - 64f, width = 44f, startY = 104f, count = 10, stepY = 20.5f)

        // 4. Inner Recessed Clock Bay
        val bayRect = RectF(88f, 30f, w - 88f, 336f)
        // Metallic machined window bevel
        val bayBevelPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 5f
            shader = LinearGradient(
                0f, bayRect.top, 0f, bayRect.bottom,
                intArrayOf(Color.rgb(36, 39, 45), Color.rgb(90, 96, 105), Color.rgb(210, 215, 224)),
                floatArrayOf(0f, 0.6f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(bayRect, 16f, 16f, bayBevelPaint)

        val bayFillPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                0f, bayRect.top, 0f, bayRect.bottom,
                intArrayOf(Color.rgb(12, 13, 16), Color.rgb(7, 8, 10), Color.rgb(14, 15, 18)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(bayRect, 15f, 15f, bayFillPaint)

        // Subtle inner rim shadow
        val innerRimPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.rgb(34, 37, 43)
        }
        canvas.drawRoundRect(RectF(bayRect.left + 1f, bayRect.top + 1f, bayRect.right - 1f, bayRect.bottom - 1f), 14f, 14f, innerRimPaint)

        // 5. Four Industrial Split-Flap Tiles (HH  MM)
        val plateWidth = 148f
        val plateHeight = 256f
        val pairGap = 10f
        val groupGap = 28f
        val totalFlipWidth = (plateWidth * 4f) + (pairGap * 2f) + groupGap
        var currentX = bayRect.left + (bayRect.width() - totalFlipWidth) / 2f
        val plateTopY = bayRect.top + (bayRect.height() - plateHeight) / 2f

        val digits = listOf(hTens, hOnes, mTens, mOnes)
        for (i in 0..3) {
            if (i == 2) {
                currentX += groupGap - pairGap
            }
            val showAmPm = (i == 0 && !is24H && amPm.isNotEmpty())
            val showJapan = (i == 3)

            drawIndustrialFlipTile(
                canvas = canvas,
                x = currentX,
                topY = plateTopY,
                width = plateWidth,
                height = plateHeight,
                digit = digits[i],
                amPmLabel = if (showAmPm) amPm else null,
                showJapan = showJapan,
                typeface = typeface
            )
            currentX += plateWidth + (if (i == 0 || i == 2) pairGap else 0f)
        }

        // 6. Riveted Bottom Date Nameplate Strip
        val barRect = RectF(172f, 348f, w - 172f, 396f)
        val barShadow = Paint().apply {
            isAntiAlias = true
            color = Color.argb(145, 10, 12, 16)
        }
        canvas.drawRoundRect(RectF(barRect.left, barRect.top + 3f, barRect.right, barRect.bottom + 3f), 8f, 8f, barShadow)

        val barPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                0f, barRect.top, 0f, barRect.bottom,
                intArrayOf(
                    Color.rgb(156, 162, 172),
                    Color.rgb(122, 128, 138),
                    Color.rgb(92, 98, 108)
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(barRect, 8f, 8f, barPaint)

        val barBorder = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.rgb(42, 46, 54)
        }
        canvas.drawRoundRect(barRect, 8f, 8f, barBorder)

        val barTopHighlight = Paint().apply {
            isAntiAlias = true
            strokeWidth = 1.4f
            color = Color.argb(135, 238, 242, 248)
        }
        canvas.drawLine(barRect.left + 8f, barRect.top + 1.5f, barRect.right - 8f, barRect.top + 1.5f, barTopHighlight)

        // Domed rivets on nameplate ends
        drawDomedRivet(canvas, barRect.left + 26f, barRect.centerY(), 8.5f)
        drawDomedRivet(canvas, barRect.right - 26f, barRect.centerY(), 8.5f)

        // Date text on riveted nameplate
        val dateShadowPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.argb(140, 15, 17, 22)
            textSize = 29f
            letterSpacing = 0.09f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val datePaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.rgb(236, 240, 246)
            textSize = 29f
            letterSpacing = 0.09f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val dateBounds = Rect()
        datePaint.getTextBounds(dateText, 0, dateText.length, dateBounds)
        val dateY = barRect.centerY() + (dateBounds.height() / 2f) - dateBounds.bottom
        canvas.drawText(dateText, barRect.centerX(), dateY + 1.5f, dateShadowPaint)
        canvas.drawText(dateText, barRect.centerX(), dateY, datePaint)

        canvas.restore()
        return bitmap
    }

    private fun drawPhillipsScrew(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        // Recessed socket well
        val wellPaint = Paint().apply {
            isAntiAlias = true
            color = Color.rgb(22, 24, 29)
        }
        canvas.drawCircle(cx, cy, radius + 2.5f, wellPaint)

        // Screw head bevel
        val headPaint = Paint().apply {
            isAntiAlias = true
            shader = RadialGradient(
                cx - radius * 0.3f, cy - radius * 0.3f, radius * 1.35f,
                intArrayOf(Color.rgb(218, 222, 228), Color.rgb(122, 128, 138), Color.rgb(52, 56, 63)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, headPaint)

        // Outer rim highlight
        val rimPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 1.3f
            color = Color.rgb(42, 46, 52)
        }
        canvas.drawCircle(cx, cy, radius, rimPaint)

        // Phillips cross slot
        val slotArm = radius * 0.54f
        val slotPaint = Paint().apply {
            isAntiAlias = true
            color = Color.rgb(16, 18, 22)
            strokeWidth = 4.2f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(cx - slotArm, cy, cx + slotArm, cy, slotPaint)
        canvas.drawLine(cx, cy - slotArm, cx, cy + slotArm, slotPaint)

        // Subtle metallic glint on cross edges
        val glintPaint = Paint().apply {
            isAntiAlias = true
            color = Color.argb(90, 235, 240, 248)
            strokeWidth = 1f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(cx - slotArm + 1f, cy + 2.2f, cx + slotArm - 1f, cy + 2.2f, glintPaint)
    }

    private fun drawSideLouvers(
        canvas: Canvas,
        leftX: Float,
        width: Float,
        startY: Float,
        count: Int,
        stepY: Float
    ) {
        val slotHeight = 9.5f
        val slotPaint = Paint().apply {
            isAntiAlias = true
            color = Color.rgb(11, 12, 15)
        }
        val topShadowPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 1.3f
            color = Color.rgb(34, 37, 43)
        }
        val bottomRimPaint = Paint().apply {
            isAntiAlias = true
            strokeWidth = 1.3f
            color = Color.argb(175, 222, 228, 236)
        }

        for (i in 0 until count) {
            val top = startY + (i * stepY)
            val rect = RectF(leftX, top, leftX + width, top + slotHeight)
            canvas.drawRoundRect(rect, 4.5f, 4.5f, slotPaint)
            canvas.drawRoundRect(rect, 4.5f, 4.5f, topShadowPaint)
            canvas.drawLine(leftX + 4f, top + slotHeight + 1f, leftX + width - 4f, top + slotHeight + 1f, bottomRimPaint)
        }
    }

    private fun drawDomedRivet(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        val ringPaint = Paint().apply {
            isAntiAlias = true
            color = Color.rgb(24, 27, 32)
        }
        canvas.drawCircle(cx, cy, radius + 1.5f, ringPaint)

        val domePaint = Paint().apply {
            isAntiAlias = true
            shader = RadialGradient(
                cx - radius * 0.35f, cy - radius * 0.35f, radius * 1.25f,
                intArrayOf(Color.rgb(238, 242, 248), Color.rgb(138, 145, 156), Color.rgb(42, 46, 52)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, domePaint)
    }

    private fun drawIndustrialFlipTile(
        canvas: Canvas,
        x: Float,
        topY: Float,
        width: Float,
        height: Float,
        digit: String,
        amPmLabel: String?,
        showJapan: Boolean,
        typeface: Typeface
    ) {
        val rect = RectF(x, topY, x + width, topY + height)
        val midY = topY + height / 2f
        val corner = 10f

        // Tile drop shadow
        val shadowPaint = Paint().apply {
            isAntiAlias = true
            color = Color.argb(150, 0, 0, 0)
        }
        canvas.drawRoundRect(RectF(x - 1f, topY + 6f, x + width + 1f, topY + height + 7f), corner, corner, shadowPaint)

        // Charcoal matte card face
        val cardPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                x, topY, x, topY + height,
                intArrayOf(Color.rgb(30, 32, 37), Color.rgb(20, 21, 25), Color.rgb(11, 12, 14)),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, corner, corner, cardPaint)

        // Subtle card bevel border
        val borderPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.rgb(48, 52, 60)
        }
        canvas.drawRoundRect(rect, corner, corner, borderPaint)

        // Bold white condensed numeral
        val digitPaint = Paint().apply {
            isAntiAlias = true
            this.typeface = typeface
            color = Color.rgb(245, 246, 248)
            textSize = height * 0.72f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val textBounds = Rect()
        digitPaint.getTextBounds(digit, 0, digit.length, textBounds)
        val textX = x + width / 2f
        val textY = midY + (textBounds.height() / 2f) - textBounds.bottom
        canvas.drawText(digit, textX, textY, digitPaint)

        // Center horizontal split rod & bottom bevel
        val rodPaint = Paint().apply {
            isAntiAlias = true
            color = Color.rgb(5, 6, 8)
            strokeWidth = 3.2f
        }
        canvas.drawLine(x + 2f, midY, x + width - 2f, midY, rodPaint)

        val rodHighlightPaint = Paint().apply {
            isAntiAlias = true
            color = Color.argb(55, 220, 226, 236)
            strokeWidth = 1.2f
        }
        canvas.drawLine(x + 2f, midY + 2f, x + width - 2f, midY + 2f, rodHighlightPaint)

        // Left & right cylindrical hinge barrels
        val barrelWidth = 9f
        val barrelHeight = 32f
        val leftBarrel = RectF(x - 3f, midY - barrelHeight / 2f, x - 3f + barrelWidth, midY + barrelHeight / 2f)
        val rightBarrel = RectF(x + width - barrelWidth + 3f, midY - barrelHeight / 2f, x + width + 3f, midY + barrelHeight / 2f)
        val barrelPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                0f, midY - barrelHeight / 2f, 0f, midY + barrelHeight / 2f,
                intArrayOf(Color.rgb(24, 26, 30), Color.rgb(86, 92, 102), Color.rgb(16, 18, 22)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(leftBarrel, 4f, 4f, barrelPaint)
        canvas.drawRoundRect(rightBarrel, 4f, 4f, barrelPaint)

        // Brass top retaining tab
        val clipWidth = 32f
        val clipHeight = 11f
        val clipX = x + (width - clipWidth) / 2f
        val clipY = topY - 1.5f
        val clipRect = RectF(clipX, clipY, clipX + clipWidth, clipY + clipHeight)
        val clipPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                clipX, clipY, clipX + clipWidth, clipY + clipHeight,
                intArrayOf(Color.rgb(142, 108, 44), Color.rgb(242, 214, 145), Color.rgb(112, 82, 30)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(clipRect, 4.5f, 4.5f, clipPaint)

        // AM/PM indicator bottom-left on Tile 0
        if (amPmLabel != null) {
            val amPmPaint = Paint().apply {
                isAntiAlias = true
                this.typeface = typeface
                color = Color.rgb(226, 230, 238)
                textSize = 27f
                isFakeBoldText = true
            }
            canvas.drawText(amPmLabel, x + 13f, topY + height - 15f, amPmPaint)
        }

        // JAPAN stamp top-right on Tile 3
        if (showJapan) {
            val japanPaint = Paint().apply {
                isAntiAlias = true
                this.typeface = typeface
                color = Color.rgb(210, 215, 224)
                textSize = 21f
                textAlign = Paint.Align.RIGHT
                isFakeBoldText = true
            }
            canvas.drawText("JAPAN", x + width - 13f, topY + 30f, japanPaint)
        }
    }
}

