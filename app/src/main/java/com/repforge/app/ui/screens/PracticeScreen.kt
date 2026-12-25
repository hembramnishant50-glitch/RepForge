package com.repforge.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repforge.app.domain.model.ChallengeCatalog
import com.repforge.app.ui.components.CollapsibleSectionHeader
import com.repforge.app.ui.components.MonoBarChart
import com.repforge.app.share.MonthlyPosterGenerator
import com.repforge.app.ui.components.PulsingMilestoneStamp
import com.repforge.app.ui.components.MonoCalendarHeatmap
import com.repforge.app.ui.components.MonoDivider
import com.repforge.app.ui.components.MonoEmptyBox
import com.repforge.app.ui.components.MonoTopBar
import com.repforge.app.ui.components.MonoTrendLine
import com.repforge.app.ui.components.PushUpIconBox
import com.repforge.app.ui.components.SharpCard
import com.repforge.app.ui.components.SharpPrimaryButton
import com.repforge.app.ui.components.SharpProgressBar
import com.repforge.app.ui.components.SharpTag
import com.repforge.app.ui.components.formatDuration
import com.repforge.app.ui.state.MainUiState
import com.repforge.app.ui.theme.HairlineGray
import com.repforge.app.ui.theme.MidGray
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun PracticeScreen(
    state: MainUiState,
    onStartWorkout: () -> Unit,
    onDeleteSession: (Long) -> Unit = {},
    onOpenProfile: () -> Unit
) {
    val context = LocalContext.current
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var rangeTab by remember { mutableIntStateOf(0) } // 0=Day, 1=Week, 2=Month, 3=Year
    var selectedHeatmapDay by remember { mutableStateOf<Long?>(null) }
    var expandedSessionId by remember { mutableStateOf<Long?>(null) }
    var sessionPendingDeleteId by remember { mutableStateOf<Long?>(null) }
    var showStats by remember { mutableStateOf(true) }
    var showInsights by remember { mutableStateOf(true) }
    var showProgression by remember { mutableStateOf(true) }
    var showJourney by remember { mutableStateOf(true) }

    val selectedEpoch = selectedDate.toEpochDay()
    val repsOnSelectedDay = state.sessions.filter { it.dateEpochDay == selectedEpoch }.sumOf { it.totalReps }
    val displayReps = when (rangeTab) {
        0 -> repsOnSelectedDay
        1 -> state.progress.thisWeekReps
        2 -> state.progress.thisMonthReps
        else -> state.progress.totalReps
    }
    val rangeLabel = when (rangeTab) {
        0 -> "PUSH-UPS ON ${selectedDate.format(DateTimeFormatter.ofPattern("MMM d")).uppercase()}"
        1 -> "PUSH-UPS THIS WEEK"
        2 -> "PUSH-UPS THIS MONTH"
        else -> "LIFETIME PUSH-UPS"
    }
    val dayFmt = DateTimeFormatter.ofPattern("MMM")
    val bestDateStr = state.progress.bestDayEpoch?.let {
        LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofPattern("MMM d"))
    } ?: "—"

    val chartPoints = when (rangeTab) {
        0 -> state.progress.dailyBars
        1 -> state.progress.weeklyBars
        else -> state.progress.monthlyBars
    }
    val chartSubtitle = when (rangeTab) {
        0 -> "Reps per day • last 7 days"
        1 -> "Reps per week • last 8 weeks"
        else -> "Reps per month • last 7 months"
    }

    val estimatedKcal = (displayReps * 0.35f).toInt()
    val fullDateFmt = DateTimeFormatter.ofPattern("MMM d, yyyy")

    var statusBanner by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        MonoTopBar(
            title = "PRACTICE",
            trailing = {
                IconButton(onClick = onOpenProfile, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Person, contentDescription = "Profile", tint = PureBlack)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // TODAY status box
            item {
                val doneToday = state.todayReps > 0
                SharpCard(padding = 16.dp) {
                    Text("TODAY", style = MaterialTheme.typography.labelSmall, color = TextGray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (doneToday) "DAY ${state.planDays.count { it.isCompleted }.coerceAtLeast(1)} DONE"
                        else "DAY ${state.currentPlanDay?.dayNumber ?: 1} READY",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }

            // Date switcher strip matching reference (<  24 Dec  [25 Dec]  26 Dec  >)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .border(1.2.dp, PureBlack)
                            .clickable { selectedDate = selectedDate.minusDays(1) },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.ChevronLeft, contentDescription = "Prev", tint = PureBlack) }

                    listOf(-1L, 0L, 1L).forEach { offset ->
                        val d = selectedDate.plusDays(offset)
                        val isCenter = offset == 0L
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .background(if (isCenter) PureBlack else PureWhite)
                                .clickable { selectedDate = d },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "${d.dayOfMonth}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = if (isCenter) PureWhite else PureBlack
                                )
                                Text(
                                    d.format(dayFmt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCenter) PureWhite else PureBlack
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .border(1.2.dp, PureBlack)
                            .clickable {
                                if (selectedDate.isBefore(LocalDate.now())) selectedDate = selectedDate.plusDays(1)
                            },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.ChevronRight, contentDescription = "Next", tint = PureBlack) }
                }
            }

            // Day / Week / Month / Year Tabs
            item {
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Day", "Week", "Month", "Year").forEachIndexed { idx, label ->
                        val selected = rangeTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .background(if (selected) PureBlack else PureWhite)
                                .clickable { rangeTab = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) PureWhite else TextGray
                            )
                        }
                    }
                }
            }

            // YOUR STATS (Exact black reps card + light gray streak card!)
            item {
                CollapsibleSectionHeader(
                    icon = Icons.AutoMirrored.Rounded.ShowChart,
                    title = "YOUR STATS",
                    subtitle = "Real offline push-up progress",
                    expanded = showStats,
                    onToggle = { showStats = !showStats }
                )
                if (showStats) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SharpCard(
                        modifier = Modifier
                            .weight(1f)
                            .height(164.dp),
                        backgroundColor = PureBlack,
                        contentColor = PureWhite
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("$displayReps", style = MaterialTheme.typography.displayMedium, color = PureWhite)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reps", style = MaterialTheme.typography.titleMedium, color = PureWhite, modifier = Modifier.padding(bottom = 5.dp))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(rangeLabel, style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.8f))
                    }

                    SharpCard(
                        modifier = Modifier
                            .weight(1f)
                            .height(164.dp),
                        backgroundColor = SoftGrayBg,
                        borderColor = HairlineGray
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("STREAK", style = MaterialTheme.typography.labelMedium, color = TextGray)
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(PureBlack),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("${state.streak.currentStreak}", style = MaterialTheme.typography.displayMedium)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("days", style = MaterialTheme.typography.bodyLarge, color = TextGray, modifier = Modifier.padding(bottom = 6.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        val pctBest = if (state.streak.longestStreak > 0) {
                            (state.streak.currentStreak.toFloat() / state.streak.longestStreak.toFloat()).coerceIn(0f, 1f)
                        } else 0f
                        SharpProgressBar(progress = pctBest, height = 5.dp)
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            "${(pctBest * 100).toInt()}% of best (${state.streak.longestStreak}d) • ${state.streak.freezeTokensRemaining} freeze",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextGray
                        )
                    }
                }
                }
            }

            // TRAINING INSIGHTS (3 crisp bordered boxes)
            item {
                CollapsibleSectionHeader(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    title = "TRAINING INSIGHTS",
                    subtitle = "Trends, consistency & averages",
                    expanded = showInsights,
                    onToggle = { showInsights = !showInsights }
                )
                if (showInsights) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SharpCard(modifier = Modifier.weight(1f), padding = 12.dp) {
                        Text("This week", style = MaterialTheme.typography.labelSmall, color = TextGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("${state.progress.thisWeekReps}", style = MaterialTheme.typography.headlineMedium)
                        Text("reps", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                    }
                    SharpCard(modifier = Modifier.weight(1f), padding = 12.dp) {
                        Text("Consistency", style = MaterialTheme.typography.labelSmall, color = TextGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("${state.progress.consistencyPercent}%", style = MaterialTheme.typography.headlineMedium)
                        Text("last 30d", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                    }
                    SharpCard(modifier = Modifier.weight(1f), padding = 12.dp) {
                        Text("Avg / day", style = MaterialTheme.typography.labelSmall, color = TextGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("${state.progress.avgRepsPerActiveDay}", style = MaterialTheme.typography.headlineMedium)
                        Text("reps", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                    }
                }
                }
            }

            // LAST 12 WEEKS B&W Square Heatmap
            item {
                Text("YOUR ACTIVITIES • LAST 12 WEEKS", style = MaterialTheme.typography.labelLarge, color = TextGray)
                Spacer(modifier = Modifier.height(8.dp))
                SharpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PushUpIconBox(size = 44.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Push-ups", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Best day: ${state.progress.bestDayReps} reps on $bestDateStr",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextGray
                            )
                        }
                        SharpTag("${state.streak.currentStreak}d")
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    MonoCalendarHeatmap(
                        cells = state.progress.heatmap,
                        selectedEpochDay = selectedHeatmapDay,
                        onSelectDay = { selectedHeatmapDay = it.epochDay },
                        freezeUsedDays = state.streak.freezeUsedEpochDays,
                        restDays = state.streak.restProtectedEpochDays
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val sel = state.progress.heatmap.firstOrNull { it.epochDay == selectedHeatmapDay }
                    Text(
                        text = when {
                            sel == null -> "${state.progress.totalReps} total reps • Tap any day to inspect"
                            state.streak.freezeUsedEpochDays.contains(sel.epochDay) && sel.totalVolume == 0 ->
                                "${LocalDate.ofEpochDay(sel.epochDay).format(fullDateFmt)}: Freeze token used (streak protected)"
                            state.streak.restProtectedEpochDays.contains(sel.epochDay) && sel.totalVolume == 0 ->
                                "${LocalDate.ofEpochDay(sel.epochDay).format(fullDateFmt)}: Scheduled rest day (streak preserved)"
                            else -> "${LocalDate.ofEpochDay(sel.epochDay).format(fullDateFmt)}: ${sel.totalVolume} reps"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "■ Active   [F] Freeze used   • Rest day (streak safe)",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextGray
                    )
                }
            }

            // INSIGHTS (UP / TRY / NOTE cards)
            item {
                Text("INSIGHTS", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.progress.insights.forEach { ins ->
                        SharpCard(padding = 14.dp) {
                            Text(ins.tag, style = MaterialTheme.typography.labelSmall, color = TextGray)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(ins.message, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }

            // PROGRESSION flat black bar chart
            item {
                CollapsibleSectionHeader(
                    icon = Icons.AutoMirrored.Rounded.ShowChart,
                    title = "PROGRESSION",
                    subtitle = chartSubtitle,
                    expanded = showProgression,
                    onToggle = { showProgression = !showProgression }
                )
                if (showProgression) {
                    Spacer(modifier = Modifier.height(6.dp))
                    SharpCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PushUpIconBox(size = 34.dp, bordered = false)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("PUSH-UPS", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        MonoBarChart(points = chartPoints)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SharpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("PERSONAL BEST CURVE", style = MaterialTheme.typography.labelLarge)
                            SharpTag("MAX ${state.bestSingleSet}", inverted = false)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        MonoTrendLine(points = state.progress.pbTrend, height = 104.dp)
                    }
                }
            }

            // FITNESS JOURNEY Milestones (real offline reps!)
            item {
                CollapsibleSectionHeader(
                    icon = Icons.Rounded.Public,
                    title = "FITNESS JOURNEY",
                    subtitle = "Unlock milestones as lifetime reps climb",
                    expanded = showJourney,
                    onToggle = { showJourney = !showJourney }
                )
                if (showJourney) {
                Spacer(modifier = Modifier.height(8.dp))
                val nextMilestone = ChallengeCatalog.journeyMilestones.firstOrNull { state.progress.totalReps < it.requiredReps }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ChallengeCatalog.journeyMilestones.forEach { m ->
                        val unlocked = state.progress.totalReps >= m.requiredReps
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (unlocked) PureBlack else PureWhite)
                                    .border(1.5.dp, if (unlocked) PureBlack else HairlineGray, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        !unlocked -> Icons.Rounded.Lock
                                        m.id == "base" -> Icons.Rounded.Home
                                        else -> Icons.Rounded.Flag
                                    },
                                    contentDescription = null,
                                    tint = if (unlocked) PureWhite else MidGray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                m.label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (unlocked) PureBlack else TextGray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                val label = if (nextMilestone != null) {
                    "${nextMilestone.requiredReps - state.progress.totalReps} reps to ${nextMilestone.label}"
                } else "All journey milestones unlocked!"
                Text(label, style = MaterialTheme.typography.bodyMedium, color = TextGray)
                }
            }

            // Estimated Calories + AMRAP PR Curve
            if (state.progress.amrapTrend.isNotEmpty()) {
                item {
                    SharpCard(backgroundColor = PureWhite) {
                        Text("AMRAP PR CURVE", style = MaterialTheme.typography.labelLarge)
                        Text("Best countdown push-ups over time", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        com.repforge.app.ui.components.MonoTrendLine(
                            points = state.progress.amrapTrend,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Estimated Calories + Shareable Monthly Boss Summary PNG
            item {
                val monthLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy"))
                SharpCard(backgroundColor = PureWhite) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("MONTHLY BOSS POSTER", style = MaterialTheme.typography.titleMedium)
                            Text("Share a pure B&W summary PNG (100% offline).", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        SharpPrimaryButton(
                            text = "SHARE",
                            onClick = {
                                val res = MonthlyPosterGenerator.generateAndShare(
                                    context = context,
                                    monthLabel = monthLabel,
                                    displayName = state.prefs.displayName,
                                    totalReps = state.progress.thisMonthReps,
                                    workouts = state.progress.totalWorkouts,
                                    longestStreak = state.streak.longestStreak,
                                    bestSet = state.bestSingleSet,
                                    rankTitle = state.rankTitle,
                                    level = state.userLevel
                                )
                                res.onFailure {
                                    statusBanner = "Could not share poster: ${it.message ?: "unknown error"}"
                                }
                            },
                            modifier = Modifier.width(96.dp),
                            height = 42.dp
                        )
                    }
                    if (statusBanner != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(statusBanner!!, style = MaterialTheme.typography.labelSmall, color = TextGray)
                    }
                }
            }

            item {
                SharpCard(backgroundColor = SoftGrayBg, borderColor = HairlineGray) {
                    Text("ESTIMATED CALORIES", style = MaterialTheme.typography.labelSmall, color = TextGray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$estimatedKcal kcal", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Push-ups estimate (~0.35 kcal/rep) for selected range.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray
                    )
                }
            }

            // Real Session History
            item {
                Text("WORKOUT HISTORY (${state.sessions.size})", style = MaterialTheme.typography.titleLarge)
            }
            if (state.sessions.isEmpty()) {
                item {
                    MonoEmptyBox(
                        title = "No sessions yet",
                        subtitle = "Complete your first push-up workout to populate your logbook, heatmap, and charts.",
                        actionLabel = "Start Push-Ups",
                        onAction = onStartWorkout
                    )
                }
            } else {
                items(state.sessions, key = { it.id }) { s ->
                    val d = LocalDate.ofEpochDay(s.dateEpochDay).format(fullDateFmt)
                    val expanded = expandedSessionId == s.id
                    val sessionSets = state.allSets.filter { it.sessionId == s.id }.sortedBy { it.setIndex }
                    SharpCard(
                        padding = 14.dp,
                        modifier = Modifier.clickable {
                            expandedSessionId = if (expanded) null else s.id
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(s.title, style = MaterialTheme.typography.titleMedium)
                                    if (s.totalReps >= state.bestSingleSet && s.totalReps > 0 && s.isMaxTest) {
                                        PulsingMilestoneStamp("PR")
                                    } else if (s.mode == "WEEKEND_BOSS") {
                                        PulsingMilestoneStamp("BOSS")
                                    } else if (s.ghostWon == true) {
                                        PulsingMilestoneStamp("WIN")
                                    }
                                    if (!s.qualityTag.isNullOrBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .border(1.dp, PureBlack)
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(s.qualityTag, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                                Text(
                                    "$d • ${formatDuration(s.durationSeconds)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextGray
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${s.totalReps} REPS", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
                                    Text("+${s.xpEarned} XP", style = MaterialTheme.typography.labelSmall, color = TextGray)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (expanded) "Collapse" else "Expand",
                                    tint = PureBlack,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        if (expanded) {
                            Spacer(modifier = Modifier.height(10.dp))
                            MonoDivider()
                            Spacer(modifier = Modifier.height(8.dp))
                            if (sessionSets.isNotEmpty()) {
                                Text(
                                    text = sessionSets.joinToString("  •  ") { "Set ${it.setIndex + 1}: ${it.completed}/${it.target}" },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            if (!s.adaptationNote.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(s.adaptationNote, style = MaterialTheme.typography.labelSmall, color = TextGray)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .border(1.dp, PureBlack)
                                    .clickable { sessionPendingDeleteId = s.id }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = PureBlack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("DELETE SESSION", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }

    sessionPendingDeleteId?.let { idToDelete ->
        AlertDialog(
            onDismissRequest = { sessionPendingDeleteId = null },
            containerColor = PureWhite,
            title = { Text("DELETE SESSION?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "Removes this workout and recalculates your XP, streak, personal records, and badges.",
                    color = TextGray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    sessionPendingDeleteId = null
                    expandedSessionId = null
                    onDeleteSession(idToDelete)
                }) {
                    Text("DELETE", color = PureBlack, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { sessionPendingDeleteId = null }) {
                    Text("CANCEL", color = TextGray)
                }
            }
        )
    }
}
