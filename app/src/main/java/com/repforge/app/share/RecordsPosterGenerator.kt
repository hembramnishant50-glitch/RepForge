package com.repforge.app.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.repforge.app.domain.model.BadgeId
import com.repforge.app.ui.state.MainUiState
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class RecordsCardData(
    val displayName: String,
    val level: Int,
    val rankTitle: String,
    val dateLabel: String,
    val bestSingleSet: Int,
    val lifetimeReps: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val bestDayReps: Int,
    val bestDayDateLabel: String,
    val totalWorkouts: Int,
    val consistencyPercent: Int,
    val bestAmrap60: Int,
    val bestAmrap120: Int,
    val bestAmrap180: Int,
    val bestDeckSeconds: Int,
    val completed30Days: Int,
    val unlockedBadges: Int,
    val totalBadges: Int
) {
    fun formatDeckTime(): String {
        if (bestDeckSeconds <= 0) return "—"
        val mins = bestDeckSeconds / 60
        val secs = bestDeckSeconds % 60
        return "%02d:%02d".format(mins, secs)
    }

    fun formatShareCaption(): String = buildString {
        append("RepForge Personal Records — ")
        append(displayName.ifBlank { "Athlete" })
        append("\nBest Set: $bestSingleSet reps")
        append(" | Lifetime: $lifetimeReps reps")
        append(" | Best Streak: ${longestStreak}d")
        if (bestDayReps > 0) append("\nBest Day: $bestDayReps reps ($bestDayDateLabel)")
        if (bestAmrap60 > 0 || bestAmrap120 > 0 || bestAmrap180 > 0) {
            append("\nAMRAP 1m/2m/3m: $bestAmrap60 / $bestAmrap120 / $bestAmrap180")
        }
        if (bestDeckSeconds > 0) append(" | Best Deck: ${formatDeckTime()}")
        append("\nLevel $level $rankTitle • Badges $unlockedBadges/$totalBadges")
    }

    companion object {
        fun fromState(state: MainUiState, today: LocalDate = LocalDate.now()): RecordsCardData {
            val shortFmt = DateTimeFormatter.ofPattern("MMM d")
            val fullFmt = DateTimeFormatter.ofPattern("MMM d, yyyy")
            val bestDayLabel = state.progress.bestDayEpoch?.let {
                LocalDate.ofEpochDay(it).format(shortFmt).uppercase()
            } ?: "—"
            return RecordsCardData(
                displayName = state.prefs.displayName.ifBlank { "Athlete" },
                level = state.userLevel,
                rankTitle = state.rankTitle,
                dateLabel = today.format(fullFmt).uppercase(),
                bestSingleSet = state.bestSingleSet,
                lifetimeReps = state.progress.totalReps,
                currentStreak = state.streak.currentStreak,
                longestStreak = state.streak.longestStreak,
                bestDayReps = state.progress.bestDayReps,
                bestDayDateLabel = bestDayLabel,
                totalWorkouts = state.progress.totalWorkouts,
                consistencyPercent = state.progress.consistencyPercent,
                bestAmrap60 = state.prefs.bestAmrap60,
                bestAmrap120 = state.prefs.bestAmrap120,
                bestAmrap180 = state.prefs.bestAmrap180,
                bestDeckSeconds = state.prefs.bestDeckSeconds,
                completed30Days = state.completed30DaySet.size,
                unlockedBadges = state.unlockedBadges.size,
                totalBadges = BadgeId.entries.size
            )
        }
    }
}

/**
 * Pure offline Canvas -> Bitmap -> PNG generator showing ALL personal records in one shareable card.
 */
object RecordsPosterGenerator {

    fun generateAndShare(context: Context, data: RecordsCardData): Result<Unit> = runCatching {
        val w = 1080
        val h = 1560
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.WHITE)

        val black = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 10f
        }
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            strokeWidth = 4f
        }
        val softBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F7F7F7")
        }
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            letterSpacing = 0.14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#595959")
            textSize = 26f
            letterSpacing = 0.12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valBig = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 112f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valMed = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 58f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 60f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#595959")
            textSize = 28f
            letterSpacing = 0.1f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        fun fitText(text: String, paint: Paint, maxW: Float, maxSize: Float, minSize: Float = 22f) {
            paint.textSize = maxSize
            while (paint.textSize > minSize && paint.measureText(text) > maxW) {
                paint.textSize -= 2f
            }
        }

        val left = 56f
        val right = w - 56f
        val top = 56f
        val bottom = h - 56f
        val midX = w / 2f

        // Outer brutalist frame
        c.drawRect(left, top, right, bottom, stroke)

        // Header black bar + push-up mark
        c.drawRect(left, top, right, top + 120f, black)
        c.drawText("REPFORGE  •  PERSONAL RECORDS", left + 48f, top + 74f, whiteBold)

        // Push-up emblem right side of header
        val markPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            strokeWidth = 6f
            strokeCap = Paint.Cap.SQUARE
        }
        val mx = right - 126f
        val my = top + 24f
        c.drawLine(mx + 8f, my + 60f, mx + 72f, my + 60f, markPaint)
        c.drawLine(mx + 14f, my + 54f, mx + 52f, my + 24f, markPaint)
        c.drawLine(mx + 50f, my + 26f, mx + 54f, my + 58f, markPaint)
        c.drawCircle(mx + 64f, my + 18f, 6.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })

        // Athlete identity row
        val safeName = data.displayName.uppercase().ifBlank { "ATHLETE" }
        fitText(safeName, namePaint, w - 220f, 60f, 34f)
        c.drawText(safeName, left + 48f, top + 210f, namePaint)
        c.drawText("LVL ${data.level}  •  ${data.rankTitle}  •  ${data.dateLabel}", left + 48f, top + 256f, subPaint)
        c.drawLine(left, top + 292f, right, top + 292f, line)

        // Hero Row: BEST SINGLE SET | LIFETIME REPS
        val heroTop = top + 292f
        val heroBot = heroTop + 260f
        c.drawRect(left, heroTop, midX, heroBot, softBg)
        c.drawLine(midX, heroTop, midX, heroBot, line)
        c.drawLine(left, heroBot, right, heroBot, line)

        c.drawText("BEST SINGLE SET PR", left + 48f, heroTop + 62f, labelPaint)
        val bestStr = "${data.bestSingleSet}"
        fitText(bestStr, valBig, (midX - left) - 96f, 118f, 64f)
        c.drawText(bestStr, left + 44f, heroTop + 186f, valBig)
        c.drawText("UNBROKEN REPS", left + 48f, heroTop + 226f, labelPaint)

        c.drawText("LIFETIME PUSH-UPS", midX + 42f, heroTop + 62f, labelPaint)
        val lifeStr = String.format(Locale.US, "%,d", data.lifetimeReps)
        fitText(lifeStr, valBig, (right - midX) - 84f, 108f, 54f)
        c.drawText(lifeStr, midX + 38f, heroTop + 186f, valBig)
        c.drawText("TOTAL LOGGED", midX + 42f, heroTop + 226f, labelPaint)

        // Helper for 2-column grid rows
        fun drawGridRow(yTop: Float, rowH: Float, lTitle: String, lVal: String, lSub: String?, rTitle: String, rVal: String, rSub: String?) {
            val yBot = yTop + rowH
            c.drawLine(midX, yTop, midX, yBot, line)
            c.drawLine(left, yBot, right, yBot, line)

            c.drawText(lTitle, left + 48f, yTop + 56f, labelPaint)
            fitText(lVal, valMed, (midX - left) - 88f, 62f, 34f)
            c.drawText(lVal, left + 48f, yTop + 130f, valMed)
            if (lSub != null) c.drawText(lSub, left + 48f, yTop + 168f, labelPaint)

            c.drawText(rTitle, midX + 42f, yTop + 56f, labelPaint)
            fitText(rVal, valMed, (right - midX) - 84f, 62f, 34f)
            c.drawText(rVal, midX + 42f, yTop + 130f, valMed)
            if (rSub != null) c.drawText(rSub, midX + 42f, yTop + 168f, labelPaint)
        }

        // Row 1: Streaks
        var y = heroBot
        drawGridRow(
            yTop = y, rowH = 196f,
            lTitle = "CURRENT STREAK", lVal = "${data.currentStreak}D", lSub = "ACTIVE RUN",
            rTitle = "LONGEST STREAK", rVal = "${data.longestStreak}D", rSub = "ALL-TIME BEST"
        )
        y += 196f

        // Row 2: Best Day & Workouts
        drawGridRow(
            yTop = y, rowH = 196f,
            lTitle = "BEST DAY RECORD", lVal = "${data.bestDayReps} REPS", lSub = data.bestDayDateLabel,
            rTitle = "WORKOUTS", rVal = "${data.totalWorkouts}", rSub = "${data.consistencyPercent}% CONSISTENCY"
        )
        y += 196f

        // Row 3: AMRAP PRs (3-column bar)
        val amrapH = 196f
        val colW = (right - left) / 3f
        c.drawRect(left, y, right, y + amrapH, softBg)
        c.drawLine(left + colW, y, left + colW, y + amrapH, line)
        c.drawLine(left + colW * 2f, y, left + colW * 2f, y + amrapH, line)
        c.drawLine(left, y + amrapH, right, y + amrapH, line)

        listOf(
            Triple("AMRAP 1M PR", if (data.bestAmrap60 > 0) "${data.bestAmrap60}" else "—", "60 SEC"),
            Triple("AMRAP 2M PR", if (data.bestAmrap120 > 0) "${data.bestAmrap120}" else "—", "120 SEC"),
            Triple("AMRAP 3M PR", if (data.bestAmrap180 > 0) "${data.bestAmrap180}" else "—", "180 SEC")
        ).forEachIndexed { idx, (title, value, sub) ->
            val x = left + colW * idx + 36f
            c.drawText(title, x, y + 56f, labelPaint)
            fitText(value, valMed, colW - 60f, 64f, 36f)
            c.drawText(value, x, y + 130f, valMed)
            c.drawText(sub, x, y + 168f, labelPaint)
        }
        y += amrapH

        // Row 4: Deck Time / Badges & 30-Day
        drawGridRow(
            yTop = y, rowH = 196f,
            lTitle = "BEST DECK TIME", lVal = data.formatDeckTime(), lSub = "30-DAY: ${data.completed30Days}/30",
            rTitle = "BADGES UNLOCKED", rVal = "${data.unlockedBadges}/${data.totalBadges}", rSub = "STRICT & EARNED"
        )

        // Footer bar
        c.drawRect(left, bottom - 116f, right, bottom, black)
        c.drawText("100% OFFLINE  •  PUSH-UP CHALLENGE", left + 48f, bottom - 46f, whiteBold)

        val dir = File(context.cacheDir, "posters").apply { mkdirs() }
        val file = File(dir, "repforge_records.png")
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
            putExtra(Intent.EXTRA_TEXT, data.formatShareCaption())
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Personal Records").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }
}
