package com.repforge.app.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.max

/**
 * High-DPI Canvas bitmap renderers for home-screen RemoteViews.
 * Uses pure circles, arcs, and rounded capsules — intentionally ZERO squares.
 */
object WidgetGraphicRenderer {

    data class DayPoint(
        val label: String,
        val reps: Int,
        val isToday: Boolean
    )

    fun renderProgressRing(
        context: Context,
        progress: Float,
        primaryColor: Int = Color.BLACK,
        trackColor: Int = Color.parseColor("#E6E6E6"),
        sizeDp: Float = 112f,
        strokeDp: Float = 7.5f
    ): Bitmap {
        val density = context.resources.displayMetrics.density
        val sizePx = (sizeDp * density).toInt().coerceAtLeast(64)
        val strokePx = strokeDp * density
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val pad = strokePx / 2f + 2f * density
        val oval = RectF(pad, pad, sizePx - pad, sizePx - pad)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            color = trackColor
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawOval(oval, trackPaint)

        val clamped = progress.coerceIn(0f, 1f)
        if (clamped > 0f) {
            val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = strokePx
                color = primaryColor
                strokeCap = Paint.Cap.ROUND
            }
            canvas.drawArc(oval, -90f, 360f * clamped, false, arcPaint)
        }
        return bitmap
    }

    fun renderWeekDots(
        context: Context,
        days: List<DayPoint>,
        isDark: Boolean,
        widthDp: Float = 148f,
        heightDp: Float = 36f
    ): Bitmap {
        val density = context.resources.displayMetrics.density
        val w = (widthDp * density).toInt().coerceAtLeast(120)
        val h = (heightDp * density).toInt().coerceAtLeast(28)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        if (days.isEmpty()) return bitmap
        val count = days.size
        val step = w.toFloat() / count
        val dotCy = 10.5f * density
        val dotR = 5.2f * density

        val fillColor = if (isDark) Color.WHITE else Color.BLACK
        val mutedColor = if (isDark) Color.parseColor("#4DFFFFFF") else Color.parseColor("#CCCCCC")
        val labelColor = if (isDark) Color.parseColor("#B3FFFFFF") else Color.parseColor("#666666")
        val todayLabelColor = if (isDark) Color.WHITE else Color.BLACK

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = fillColor
        }
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f * density
            color = mutedColor
        }
        val todayRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.5f * density
            color = fillColor
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9.5f * density
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        days.forEachIndexed { idx, day ->
            val cx = step * idx + step / 2f
            when {
                day.reps > 0 -> canvas.drawCircle(cx, dotCy, dotR, fillPaint)
                day.isToday -> canvas.drawCircle(cx, dotCy, dotR, todayRingPaint)
                else -> canvas.drawCircle(cx, dotCy, dotR - 0.5f * density, ringPaint)
            }
            textPaint.color = if (day.isToday) todayLabelColor else labelColor
            canvas.drawText(day.label.take(1).uppercase(), cx, h - 4f * density, textPaint)
        }
        return bitmap
    }

    fun renderWeeklyCapsules(
        context: Context,
        days: List<DayPoint>,
        isDark: Boolean = false,
        widthDp: Float = 280f,
        heightDp: Float = 66f
    ): Bitmap {
        val density = context.resources.displayMetrics.density
        val w = (widthDp * density).toInt().coerceAtLeast(180)
        val h = (heightDp * density).toInt().coerceAtLeast(52)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        if (days.isEmpty()) return bitmap
        val maxVal = max(1, days.maxOf { it.reps })
        val count = days.size
        val step = w.toFloat() / count

        val topLabelSpace = 14f * density
        val bottomLabelSpace = 14f * density
        val trackTop = topLabelSpace + 2f * density
        val trackBottom = h - bottomLabelSpace - 2f * density
        val trackHeight = (trackBottom - trackTop).coerceAtLeast(12f * density)
        val barWidth = 10f * density
        val radius = barWidth / 2f

        val activeColor = if (isDark) Color.WHITE else Color.BLACK
        val secondaryColor = if (isDark) Color.parseColor("#B3FFFFFF") else Color.parseColor("#757575")
        val trackColor = if (isDark) Color.parseColor("#26FFFFFF") else Color.parseColor("#EDEDED")
        val labelColor = if (isDark) Color.parseColor("#99FFFFFF") else Color.parseColor("#777777")

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = trackColor
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9.5f * density
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val dayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9.5f * density
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        days.forEachIndexed { idx, day ->
            val cx = step * idx + step / 2f
            val left = cx - barWidth / 2f
            val right = cx + barWidth / 2f
            canvas.drawRoundRect(RectF(left, trackTop, right, trackBottom), radius, radius, trackPaint)

            if (day.reps > 0) {
                val frac = (day.reps.toFloat() / maxVal).coerceIn(0.16f, 1f)
                val barTop = trackBottom - trackHeight * frac
                fillPaint.color = if (day.isToday) activeColor else secondaryColor
                canvas.drawRoundRect(RectF(left, barTop, right, trackBottom), radius, radius, fillPaint)

                valPaint.color = if (day.isToday) activeColor else secondaryColor
                canvas.drawText(day.reps.toString(), cx, barTop - 4f * density, valPaint)
            }

            dayPaint.color = if (day.isToday) activeColor else labelColor
            canvas.drawText(day.label.take(1).uppercase(), cx, h - 2.5f * density, dayPaint)
        }
        return bitmap
    }
}
