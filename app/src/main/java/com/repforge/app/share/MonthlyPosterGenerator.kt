package com.repforge.app.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * Pure offline Canvas -> Bitmap -> PNG poster generator for Monthly Boss Summary cards.
 */
object MonthlyPosterGenerator {

    fun generateAndShare(
        context: Context,
        monthLabel: String,
        displayName: String,
        totalReps: Int,
        workouts: Int,
        longestStreak: Int,
        bestSet: Int,
        rankTitle: String,
        level: Int
    ): Result<Unit> = runCatching {
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.WHITE)

        val black = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 8f
        }
        val thinLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            strokeWidth = 3f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#666666")
            textSize = 30f
            letterSpacing = 0.14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 156f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val statVal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 86f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 62f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            letterSpacing = 0.12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        // Auto-fit helper for long names / large numbers
        fun fitTextSize(text: String, paint: Paint, maxWidth: Float, maxSize: Float, minSize: Float = 24f) {
            paint.textSize = maxSize
            while (paint.textSize > minSize && paint.measureText(text) > maxWidth) {
                paint.textSize -= 2f
            }
        }
        val safeName = displayName.uppercase().ifBlank { "ATHLETE" }
        fitTextSize(safeName, labelPaint, w - 208f, 30f, 20f)
        val repsStr = totalReps.toString()
        fitTextSize(repsStr, bigPaint, w - 208f, 156f, 88f)
        fitTextSize(rankTitle, statVal, (w - 208f) * 0.48f, 86f, 44f)

        // Crisp outer sharp frame
        c.drawRect(56f, 56f, w - 56f, h - 56f, stroke)

        // Header black bar
        c.drawRect(56f, 56f, w - 56f, 176f, black)
        c.drawText("REPFORGE  •  MONTHLY SUMMARY", 104f, 128f, whiteBold)

        c.drawText(monthLabel.uppercase(), 104f, 270f, titlePaint)
        c.drawText(safeName, 104f, 324f, labelPaint)
        c.drawLine(104f, 368f, w - 104f, 368f, thinLine)

        // Hero total reps block
        c.drawText("TOTAL PUSH-UPS", 104f, 444f, labelPaint)
        c.drawText(repsStr, 100f, 594f, bigPaint)
        c.drawLine(104f, 650f, w - 104f, 650f, thinLine)

        // 2x2 metrics grid
        c.drawText("LONGEST STREAK", 104f, 740f, labelPaint)
        c.drawText("${longestStreak}D", 104f, 838f, statVal)

        c.drawText("BEST SET", 560f, 740f, labelPaint)
        c.drawText(bestSet.toString(), 560f, 838f, statVal)

        c.drawLine(104f, 900f, w - 104f, 900f, thinLine)

        c.drawText("WORKOUTS", 104f, 990f, labelPaint)
        c.drawText(workouts.toString(), 104f, 1088f, statVal)

        c.drawText("RANK  •  LVL $level", 560f, 990f, labelPaint)
        c.drawText(rankTitle, 560f, 1088f, statVal)

        // Footer
        c.drawRect(56f, h - 176f, w - 56f, h - 56f, black)
        c.drawText("100% OFFLINE  •  PUSH-UP CHALLENGE", 104f, h - 104f, whiteBold)

        val dir = File(context.cacheDir, "posters").apply { mkdirs() }
        val file = File(dir, "repforge_monthly.png")
        try {
            FileOutputStream(file).use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        } finally {
            bmp.recycle()
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "RepForge $monthLabel: $totalReps push-ups!")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Monthly Summary").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }
}
