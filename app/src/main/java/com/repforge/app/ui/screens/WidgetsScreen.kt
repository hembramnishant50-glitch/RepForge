package com.repforge.app.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repforge.app.ui.components.SharpOutlinedButton
import com.repforge.app.ui.state.MainUiState
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.TextGray
import com.repforge.app.widget.RepForgeChallenge30WidgetProvider
import com.repforge.app.widget.RepForgeCompactWidgetProvider
import com.repforge.app.widget.RepForgeDarkStreakWidgetProvider
import com.repforge.app.widget.RepForgePrWidgetProvider
import com.repforge.app.widget.RepForgeQuickLogWidgetProvider
import com.repforge.app.widget.RepForgeRecoveryWidgetProvider
import com.repforge.app.widget.RepForgeRingWidgetProvider
import com.repforge.app.widget.RepForgeTodayPlanWidgetProvider
import com.repforge.app.widget.RepForgeWeeklyWidgetProvider
import com.repforge.app.widget.RepForgeWidgetProvider
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.max

private val PreviewStageGray = Color(0xFFEDEDED)
private val MutedTrack = Color(0xFFE6E6E6)
private val SoftRule = Color(0xFFECECEC)
private val SoftLabel = Color(0xFF777777)

@Composable
fun WidgetsScreen(
    state: MainUiState,
    statusMessage: String?,
    onBack: () -> Unit,
    onStatusMessage: (String) -> Unit,
    onClearStatus: () -> Unit
) {
    val context = LocalContext.current

    fun pinWidget(providerClass: Class<*>, label: String) {
        val manager = AppWidgetManager.getInstance(context)
        if (manager.isRequestPinAppWidgetSupported) {
            val component = ComponentName(context, providerClass)
            val requested = manager.requestPinAppWidget(component, null, null)
            if (requested) {
                onStatusMessage("Confirm adding \"$label\" on your home screen.")
            } else {
                onStatusMessage("Long-press your home screen -> Widgets -> RepForge -> $label.")
            }
        } else {
            onStatusMessage("Long-press your home screen -> Widgets -> RepForge -> $label.")
        }
    }

    val goal = state.prefs.dailyRepGoal.coerceAtLeast(1)
    val todayReps = state.todayReps
    val pct = ((todayReps * 100f) / goal).toInt().coerceIn(0, 100)
    val today = LocalDate.now()
    val repsByDay = state.sessions.groupBy { it.dateEpochDay }
        .mapValues { entry -> entry.value.sumOf { it.totalReps } }
    val weekDays = (6L downTo 0L).map { offset ->
        val d = today.minusDays(offset)
        Triple(
            d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(1).uppercase(),
            repsByDay[d.toEpochDay()] ?: 0,
            offset == 0L
        )
    }
    val weekTotal = weekDays.sumOf { it.second }
    val currentDay = state.currentPlanDay
    val actionable = state.planDays.filter { !it.isRestDay }
    val planFrac = if (actionable.isEmpty()) 0f else actionable.count { it.isCompleted }.toFloat() / actionable.size
    val ringPlanFrac = planFrac.coerceAtLeast(if (pct > 0) pct / 100f else 0f)
    val planDayNum = currentDay?.dayNumber ?: 1
    val planTitle = when {
        currentDay == null -> "DAY 1 • ROAD TO 100"
        currentDay.isRestDay -> "DAY ${currentDay.dayNumber} • REST DAY"
        currentDay.isMaxTest -> "DAY ${currentDay.dayNumber} • MAX TEST"
        else -> "DAY ${currentDay.dayNumber} • ROAD TO 100"
    }
    val planSets = when {
        currentDay == null -> "SETS: 6 • 8 • 6 • 10"
        currentDay.isRestDay -> "RECOVERY • LIGHT MOBILITY"
        currentDay.isMaxTest -> "MAX UNBROKEN SET TEST"
        else -> "SETS: ${currentDay.targetSets.joinToString(" • ")}"
    }

    Column(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        // Minimal header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureBlack)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text("WIDGETS", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                "10 STYLES",
                style = MaterialTheme.typography.labelSmall,
                color = TextGray,
                modifier = Modifier.padding(end = 12.dp)
            )
        }
        HorizontalDivider(thickness = 1.dp, color = PureBlack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            item {
                Text(
                    "Live previews using your real push-up stats. Clean circles, typography, and zero inner squares.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGray
                )
            }

            if (statusMessage != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PreviewStageGray)
                            .clickable { onClearStatus() }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(statusMessage, style = MaterialTheme.typography.bodyMedium, color = PureBlack)
                    }
                }
            }

            // 1. Daily Goal Ring (2x2) + Minimal Dark Streak (2x2) side by side
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WidgetShowcaseColumn(
                        title = "GOAL RING",
                        sizeLabel = "2×2 • LIGHT",
                        modifier = Modifier.weight(1f),
                        onAdd = { pinWidget(RepForgeRingWidgetProvider::class.java, "Goal Ring") }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(162.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(PureWhite)
                                .padding(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier.size(84.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val stroke = 6.5.dp.toPx()
                                        drawCircle(
                                            color = MutedTrack,
                                            style = Stroke(width = stroke)
                                        )
                                        if (pct > 0) {
                                            drawArc(
                                                color = PureBlack,
                                                startAngle = -90f,
                                                sweepAngle = 360f * (pct / 100f),
                                                useCenter = false,
                                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "$todayReps",
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Black,
                                            color = PureBlack
                                        )
                                        Text(
                                            "OF $goal",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SoftLabel,
                                            letterSpacing = 0.8.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    if (pct >= 100) "GOAL COMPLETE" else "TODAY'S GOAL",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftLabel,
                                    letterSpacing = 1.1.sp
                                )
                            }
                            CircleActionDot(
                                dark = true,
                                size = 24.dp,
                                iconSize = 13.dp,
                                modifier = Modifier.align(Alignment.TopEnd)
                            )
                        }
                    }

                    WidgetShowcaseColumn(
                        title = "MINIMAL DARK",
                        sizeLabel = "2×2 • DARK",
                        modifier = Modifier.weight(1f),
                        onAdd = { pinWidget(RepForgeDarkStreakWidgetProvider::class.java, "Minimal Dark") }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(162.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(PureBlack)
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "STREAK",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.6f),
                                letterSpacing = 1.8.sp
                            )
                            Text(
                                "${state.streak.currentStreak}",
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Black,
                                color = PureWhite
                            )
                            Text(
                                if (state.streak.currentStreak == 1) "DAY" else "DAYS",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.7f),
                                letterSpacing = 1.6.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                weekDays.forEach { (letter, reps, isToday) ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Canvas(modifier = Modifier.size(10.dp)) {
                                            when {
                                                reps > 0 -> drawCircle(color = PureWhite)
                                                isToday -> drawCircle(
                                                    color = PureWhite,
                                                    style = Stroke(width = 1.5.dp.toPx())
                                                )
                                                else -> drawCircle(
                                                    color = Color.White.copy(alpha = 0.3f),
                                                    style = Stroke(width = 1.3.dp.toPx())
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            letter,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isToday) PureWhite else Color.White.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Weekly Pulse (4x2)
            item {
                WidgetShowcaseColumn(
                    title = "WEEKLY PULSE",
                    sizeLabel = "4×2 • 7-DAY CAPSULES",
                    onAdd = { pinWidget(RepForgeWeeklyWidgetProvider::class.java, "Weekly Pulse") }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(PureWhite)
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    "$weekTotal",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                    color = PureBlack
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "REPS THIS WEEK",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftLabel,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                            }
                            CircleActionDot(dark = true, size = 34.dp, iconSize = 16.dp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        val maxReps = max(1, weekDays.maxOf { it.second })
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            weekDays.forEach { (letter, reps, isToday) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        if (reps > 0) "$reps" else "",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isToday) PureBlack else SoftLabel
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Canvas(modifier = Modifier.size(width = 10.dp, height = 38.dp)) {
                                        val r = CornerRadius(size.width / 2f, size.width / 2f)
                                        drawRoundRect(color = MutedTrack, cornerRadius = r)
                                        if (reps > 0) {
                                            val frac = (reps.toFloat() / maxReps).coerceIn(0.18f, 1f)
                                            val barH = size.height * frac
                                            drawRoundRect(
                                                color = if (isToday) PureBlack else Color(0xFF757575),
                                                topLeft = Offset(0f, size.height - barH),
                                                size = Size(size.width, barH),
                                                cornerRadius = r
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        letter,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isToday) PureBlack else SoftLabel
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(thickness = 1.dp, color = SoftRule)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "STREAK ${state.streak.currentStreak}D   •   BEST ${state.bestSingleSet}   •   GOAL $pct%",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF555555),
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }

            // 3. Today's Plan Bar (4x1)
            item {
                WidgetShowcaseColumn(
                    title = "TODAY'S PLAN",
                    sizeLabel = "4×1 • QUICK START BAR",
                    onAdd = { pinWidget(RepForgeTodayPlanWidgetProvider::class.java, "Today's Plan") }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(PureWhite)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 4.dp.toPx()
                                drawCircle(color = MutedTrack, style = Stroke(width = stroke))
                                if (ringPlanFrac > 0f) {
                                    drawArc(
                                        color = PureBlack,
                                        startAngle = -90f,
                                        sweepAngle = 360f * ringPlanFrac,
                                        useCenter = false,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                }
                            }
                            Text("D$planDayNum", fontSize = 11.sp, fontWeight = FontWeight.Black, color = PureBlack)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                planTitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = PureBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                planSets,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(PureBlack)
                                .padding(horizontal = 13.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("START", fontSize = 10.sp, fontWeight = FontWeight.Black, color = PureWhite, letterSpacing = 0.8.sp)
                        }
                    }
                }
            }

            // 4. Streak Hero (3x2)
            item {
                WidgetShowcaseColumn(
                    title = "STREAK HERO",
                    sizeLabel = "3×2 • CLEAN TYPOGRAPHY",
                    onAdd = { pinWidget(RepForgeWidgetProvider::class.java, "Streak Hero") }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(PureWhite)
                            .padding(16.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("REPFORGE", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF888888), letterSpacing = 1.6.sp)
                            Text("LV ${state.userLevel}", fontSize = 9.5.sp, fontWeight = FontWeight.Black, color = PureBlack, letterSpacing = 1.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
                                Text("${state.streak.currentStreak}", fontSize = 34.sp, fontWeight = FontWeight.Black, color = PureBlack)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("DAY STREAK", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SoftLabel, modifier = Modifier.padding(bottom = 5.dp))
                            }
                            CircleActionDot(dark = true, size = 40.dp, iconSize = 18.dp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Canvas(modifier = Modifier.fillMaxWidth().height(5.dp)) {
                            val r = CornerRadius(size.height / 2f, size.height / 2f)
                            drawRoundRect(color = MutedTrack, cornerRadius = r)
                            if (pct > 0) {
                                drawRoundRect(
                                    color = PureBlack,
                                    size = Size(size.width * (pct / 100f), size.height),
                                    cornerRadius = r
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$todayReps / $goal REPS TODAY", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF555555))
                            Text("$pct%", fontSize = 9.5.sp, fontWeight = FontWeight.Black, color = PureBlack)
                        }
                    }
                }
            }

            // 5. Compact (2x1)
            item {
                WidgetShowcaseColumn(
                    title = "COMPACT STREAK",
                    sizeLabel = "2×1 • ULTRA SLIM",
                    onAdd = { pinWidget(RepForgeCompactWidgetProvider::class.java, "Compact") }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(PureWhite)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${state.streak.currentStreak}D", fontSize = 22.sp, fontWeight = FontWeight.Black, color = PureBlack)
                            Text("STREAK • $todayReps/$goal", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SoftLabel)
                        }
                        CircleActionDot(dark = true, size = 36.dp, iconSize = 16.dp)
                    }
                }
            }

            // 6. 1-Tap Quick-Log Widget (3x1: +5 / +10)
            item {
                WidgetShowcaseColumn(
                    title = "QUICK LOG (+5 / +10)",
                    sizeLabel = "3×1 • BACKGROUND LOG",
                    onAdd = { pinWidget(RepForgeQuickLogWidgetProvider::class.java, "Quick Log") }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(PureWhite)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("$todayReps", fontSize = 22.sp, fontWeight = FontWeight.Black, color = PureBlack)
                            Text("TODAY", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SoftLabel, letterSpacing = 1.sp)
                        }
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(PureBlack),
                            contentAlignment = Alignment.Center
                        ) { Text("+5", fontSize = 11.sp, fontWeight = FontWeight.Black, color = PureWhite) }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(PureBlack),
                            contentAlignment = Alignment.Center
                        ) { Text("+10", fontSize = 11.sp, fontWeight = FontWeight.Black, color = PureWhite) }
                    }
                }
            }

            // 7. PR & Level (2x2 Light) + 30-Day Challenge Ring (2x2 Dark)
            item {
                val c30Done = state.completed30DaySet.size
                val c30Frac = (c30Done / 30f).coerceIn(0f, 1f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WidgetShowcaseColumn(
                        title = "BEST PR & LEVEL",
                        sizeLabel = "2×2 • LIGHT",
                        modifier = Modifier.weight(1f),
                        onAdd = { pinWidget(RepForgePrWidgetProvider::class.java, "Best PR & Level") }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(162.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(PureWhite)
                                .padding(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("BEST SET PR", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = SoftLabel, letterSpacing = 1.2.sp)
                                Text("${state.bestSingleSet}", fontSize = 40.sp, fontWeight = FontWeight.Black, color = PureBlack, lineHeight = 42.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("LV ${state.userLevel} • ${state.rankTitle}", fontSize = 9.5.sp, fontWeight = FontWeight.Black, color = PureBlack, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(String.format(Locale.US, "%,d LIFETIME REPS", state.progress.totalReps), fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = SoftLabel, maxLines = 1)
                            }
                            CircleActionDot(
                                dark = true,
                                size = 24.dp,
                                iconSize = 13.dp,
                                modifier = Modifier.align(Alignment.TopEnd)
                            )
                        }
                    }
                    WidgetShowcaseColumn(
                        title = "30-DAY RING",
                        sizeLabel = "2×2 • DARK",
                        modifier = Modifier.weight(1f),
                        onAdd = { pinWidget(RepForgeChallenge30WidgetProvider::class.java, "30-Day Ring") }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(162.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(PureBlack)
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(modifier = Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val stroke = 6.5.dp.toPx()
                                        drawCircle(color = Color(0xFF333333), style = Stroke(width = stroke))
                                        if (c30Frac > 0f) {
                                            drawArc(
                                                color = PureWhite,
                                                startAngle = -90f,
                                                sweepAngle = 360f * c30Frac,
                                                useCenter = false,
                                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$c30Done", fontSize = 24.sp, fontWeight = FontWeight.Black, color = PureWhite)
                                        Text("OF 30", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFAAAAAA), letterSpacing = 0.8.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    if (c30Done >= 30) "CHALLENGE DONE" else "30-DAY RUN",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFCCCCCC),
                                    letterSpacing = 1.1.sp
                                )
                            }
                        }
                    }
                }
            }

            // 8. Recovery Readiness Bar (4x1)
            item {
                val r = state.recovery
                val recHint = when (r.status) {
                    "FRESH" -> "TRAIN HARD"
                    "MODERATE" -> "STRICT VOLUME"
                    else -> "LIGHT RECOVERY"
                }
                WidgetShowcaseColumn(
                    title = "RECOVERY READINESS",
                    sizeLabel = "4×1 • READINESS BAR",
                    onAdd = { pinWidget(RepForgeRecoveryWidgetProvider::class.java, "Recovery Readiness") }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(PureWhite)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 4.dp.toPx()
                                drawCircle(color = MutedTrack, style = Stroke(width = stroke))
                                drawArc(
                                    color = PureBlack,
                                    startAngle = -90f,
                                    sweepAngle = 360f * (r.score / 100f).coerceIn(0f, 1f),
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Text("${r.score}", fontSize = 11.sp, fontWeight = FontWeight.Black, color = PureBlack)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("READY • ${r.status}", fontSize = 12.sp, fontWeight = FontWeight.Black, color = PureBlack, letterSpacing = 0.6.sp)
                            Text("${r.volumeLast48h} REPS 48H • $recHint", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SoftLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Box(
                            modifier = Modifier
                                .height(32.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(PureBlack)
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("GO", fontSize = 10.sp, fontWeight = FontWeight.Black, color = PureWhite, letterSpacing = 1.sp)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun WidgetShowcaseColumn(
    title: String,
    sizeLabel: String,
    modifier: Modifier = Modifier,
    onAdd: () -> Unit,
    preview: @Composable () -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(PreviewStageGray)
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            preview()
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(sizeLabel, style = MaterialTheme.typography.labelSmall, color = TextGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(modifier = Modifier.width(6.dp))
            SharpOutlinedButton("ADD", onAdd, height = 34.dp)
        }
    }
}

@Composable
private fun CircleActionDot(
    dark: Boolean,
    size: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (dark) PureBlack else PureWhite),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Rounded.Add,
            contentDescription = null,
            tint = if (dark) PureWhite else PureBlack,
            modifier = Modifier.size(iconSize)
        )
    }
}
