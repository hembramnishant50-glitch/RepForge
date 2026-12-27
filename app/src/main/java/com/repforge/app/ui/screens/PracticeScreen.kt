package com.repforge.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repforge.app.domain.model.ChallengeCatalog
import com.repforge.app.domain.model.WorkoutMode
import com.repforge.app.share.MonthlyPosterGenerator
import com.repforge.app.ui.components.MonoBarChart
import com.repforge.app.ui.components.MonoCalendarHeatmap
import com.repforge.app.ui.components.MonoDivider
import com.repforge.app.ui.components.MonoEmptyBox
import com.repforge.app.ui.components.MonoTopBar
import com.repforge.app.ui.components.MonoTrendLine
import com.repforge.app.ui.components.PersonalRecordsShareDialog
import com.repforge.app.ui.components.PulsingMilestoneStamp
import com.repforge.app.ui.components.SharpCard
import com.repforge.app.ui.components.SharpTag
import com.repforge.app.ui.components.SwissHatchProgressBar
import com.repforge.app.ui.components.SwissPanel
import com.repforge.app.ui.components.TopBarSquareIconButton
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
    var rangeTab by remember { mutableIntStateOf(0) } // 0=7D, 1=30D, 2=90D, 3=ALL
    var chartMode by remember { mutableIntStateOf(0) } // 0=VOLUME, 1=PR CURVE
    var logFilter by remember { mutableIntStateOf(0) } // 0=ALL, 1=PATH, 2=QUICK
    var selectedHeatmapDay by remember { mutableStateOf<Long?>(null) }
    var expandedSessionId by remember { mutableStateOf<Long?>(null) }
    var sessionPendingDeleteId by remember { mutableStateOf<Long?>(null) }
    var showRecordsShareDialog by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val todayEpoch = remember { LocalDate.now().toEpochDay() }
    val fullDateFmt = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }

    // 100% real range computations directly from Room sessions
    val filteredRangeReps = remember(state.sessions, rangeTab, todayEpoch) {
        when (rangeTab) {
            0 -> state.sessions.filter { it.dateEpochDay >= todayEpoch - 6L }.sumOf { it.totalReps }
            1 -> state.sessions.filter { it.dateEpochDay >= todayEpoch - 29L }.sumOf { it.totalReps }
            2 -> state.sessions.filter { it.dateEpochDay >= todayEpoch - 89L }.sumOf { it.totalReps }
            else -> state.progress.totalReps
        }
    }
    val rangeLabel = listOf("7D", "30D", "90D", "ALL")[rangeTab]
    val rangeDaysCount = listOf(7, 30, 90, state.sessions.map { it.dateEpochDay }.distinct().size.coerceAtLeast(1))[rangeTab]
    val rangeAvg = (filteredRangeReps.toFloat() / rangeDaysCount.coerceAtLeast(1)).toInt()
    val estimatedKcal = (filteredRangeReps * 0.35f).toInt()

    val chartPoints = when (rangeTab) {
        0 -> state.progress.dailyBars
        1 -> state.progress.weeklyBars
        else -> state.progress.monthlyBars
    }

    val filteredHistory = remember(state.sessions, logFilter) {
        when (logFilter) {
            1 -> state.sessions.filter { it.mode == WorkoutMode.ROAD_TO_100.name || it.mode == WorkoutMode.MAX_TEST.name }
            2 -> state.sessions.filter { it.mode == WorkoutMode.QUICK_PUSHUP.name }
            else -> state.sessions
        }
    }

    val nextMilestone = ChallengeCatalog.journeyMilestones.firstOrNull { state.progress.totalReps < it.requiredReps }
    val prevMilestoneReps = ChallengeCatalog.journeyMilestones
        .lastOrNull { state.progress.totalReps >= it.requiredReps }?.requiredReps ?: 0
    val milestonePct = if (nextMilestone != null) {
        val span = (nextMilestone.requiredReps - prevMilestoneReps).coerceAtLeast(1)
        ((state.progress.totalReps - prevMilestoneReps).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    } else 1f

    Column(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        MonoTopBar(
            title = "PROGRESS",
            trailing = {
                TopBarSquareIconButton(
                    icon = Icons.Rounded.Person,
                    contentDescription = "Open Athlete Profile",
                    onClick = onOpenProfile
                )
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. HERO VOLUME & STREAK BANNER
            item {
                SwissPanel {
                    // Period Filter Strip (7D / 30D / 90D / ALL)
                    Row(modifier = Modifier.fillMaxWidth().height(36.dp)) {
                        listOf("7D", "30D", "90D", "ALL").forEachIndexed { idx, label ->
                            if (idx > 0) Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                            val sel = rangeTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(if (sel) PureBlack else PureWhite)
                                    .clickable { rangeTab = idx },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.2.sp,
                                    color = if (sel) PureWhite else PureBlack
                                )
                            }
                        }
                    }

                    // Inverted Black Hero Volume Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PureBlack)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                "TOTAL VOLUME • $rangeLabel",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.6.sp,
                                color = PureWhite.copy(alpha = 0.65f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    "$filteredRangeReps",
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Black,
                                    color = PureWhite,
                                    lineHeight = 36.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "REPS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite.copy(alpha = 0.78f),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier
                                .border(1.dp, PureWhite)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
                                Text("${state.streak.currentStreak}D", fontSize = 14.sp, fontWeight = FontWeight.Black, color = PureWhite)
                            }
                            Text(
                                "STREAK • ${state.streak.freezeTokensRemaining} FREEZE",
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = PureWhite.copy(alpha = 0.78f)
                            )
                        }
                    }

                    MonoDivider(thickness = 1.5.dp)

                    // 4-Cell Swiss Telemetry Strip
                    Row(modifier = Modifier.fillMaxWidth().height(54.dp).background(SoftGrayBg)) {
                        TelemetryCell("${state.bestSingleSet}", "MAX PR", Modifier.weight(1f))
                        Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                        TelemetryCell("$rangeAvg", "AVG/DAY", Modifier.weight(1f))
                        Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                        TelemetryCell("${state.progress.consistencyPercent}%", "CONSIST.", Modifier.weight(1f))
                        Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                        TelemetryCell("$estimatedKcal", "KCAL", Modifier.weight(1f))
                    }
                }
            }

            // 2. DUAL-MODE PERFORMANCE TRENDS CHART
            item {
                SwissPanel {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SoftGrayBg)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.BarChart, contentDescription = null, tint = PureBlack, modifier = Modifier.size(16.dp))
                            Text("PERFORMANCE TRENDS", fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                        }
                        Row(modifier = Modifier.border(1.dp, PureBlack)) {
                            listOf("VOLUME", "PR CURVE").forEachIndexed { idx, lbl ->
                                if (idx > 0) Box(Modifier.width(1.dp).height(24.dp).background(PureBlack))
                                Box(
                                    modifier = Modifier
                                        .height(24.dp)
                                        .background(if (chartMode == idx) PureBlack else PureWhite)
                                        .clickable { chartMode = idx }
                                        .padding(horizontal = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(lbl, fontSize = 8.sp, fontWeight = FontWeight.Black, color = if (chartMode == idx) PureWhite else PureBlack)
                                }
                            }
                        }
                    }
                    MonoDivider(thickness = 1.5.dp)
                    Box(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        if (chartMode == 0) {
                            MonoBarChart(points = chartPoints, height = 136.dp)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("PERSONAL BEST CURVE", fontSize = 9.5.sp, fontWeight = FontWeight.Black, color = TextGray)
                                    SharpTag("MAX ${state.bestSingleSet}", inverted = false)
                                }
                                MonoTrendLine(points = state.progress.pbTrend, height = 112.dp)
                            }
                        }
                    }
                }
            }

            // 3. INTERACTIVE 12-WEEK ACTIVITY MATRIX
            item {
                SwissPanel {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SoftGrayBg)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = PureBlack, modifier = Modifier.size(16.dp))
                            Text("12-WEEK ACTIVITY MATRIX", fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                        }
                        Text("84 DAYS", fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                    MonoDivider(thickness = 1.5.dp)
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        MonoCalendarHeatmap(
                            cells = state.progress.heatmap,
                            selectedEpochDay = selectedHeatmapDay,
                            onSelectDay = { selectedHeatmapDay = it.epochDay },
                            freezeUsedDays = state.streak.freezeUsedEpochDays,
                            restDays = state.streak.restProtectedEpochDays
                        )
                        MonoDivider(thickness = 1.dp, color = HairlineGray)
                        val sel = state.progress.heatmap.firstOrNull { it.epochDay == selectedHeatmapDay }
                        Text(
                            text = when {
                                sel == null -> "${state.progress.totalReps} total reps • Tap any day to inspect"
                                state.streak.freezeUsedEpochDays.contains(sel.epochDay) && sel.totalVolume == 0 ->
                                    "${LocalDate.ofEpochDay(sel.epochDay).format(fullDateFmt)}: Freeze token used"
                                state.streak.restProtectedEpochDays.contains(sel.epochDay) && sel.totalVolume == 0 ->
                                    "${LocalDate.ofEpochDay(sel.epochDay).format(fullDateFmt)}: Rest day (streak safe)"
                                else -> "${LocalDate.ofEpochDay(sel.epochDay).format(fullDateFmt)}: ${sel.totalVolume} reps"
                            },
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            "■ Active   [F] Freeze used   • Rest day (streak safe)",
                            fontSize = 8.5.sp,
                            color = TextGray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 4. LIFETIME JOURNEY TRACK (Horizontal single-line labels)
            item {
                SharpCard(padding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("LIFETIME JOURNEY", fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                        val remainingTxt = if (nextMilestone != null) {
                            "${nextMilestone.requiredReps - state.progress.totalReps} TO ${nextMilestone.label.uppercase()}"
                        } else "ALL UNLOCKED"
                        Text(remainingTxt, fontSize = 9.sp, fontWeight = FontWeight.Black, color = TextGray)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChallengeCatalog.journeyMilestones.forEach { m ->
                            val unlocked = state.progress.totalReps >= m.requiredReps
                            Column(
                                modifier = Modifier.width(64.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(if (unlocked) PureBlack else SoftGrayBg)
                                        .border(2.dp, PureBlack, CircleShape),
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
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    m.label.uppercase(),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (unlocked) PureBlack else TextGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    if (m.requiredReps >= 1000) "${m.requiredReps / 1000}K" else "${m.requiredReps}",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextGray
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SwissHatchProgressBar(progress = milestonePct, height = 8.dp)
                }
            }

            // Optional AMRAP PR curve when real AMRAP sessions exist
            if (state.progress.amrapTrend.isNotEmpty()) {
                item {
                    SharpCard(padding = 14.dp) {
                        Text("AMRAP PR CURVE", fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                        Text("Best countdown push-ups over time", fontSize = 10.5.sp, color = TextGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        MonoTrendLine(points = state.progress.amrapTrend, modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            // 5. PERSONAL RECORDS SHARE CARD (All Records for Friends)
            item {
                SharpCard(padding = 14.dp, modifier = Modifier.clickable { showRecordsShareDialog = true }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "ALL RECORDS • SHOW FRIENDS",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.4.sp,
                                color = TextGray
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "PERSONAL RECORDS CARD",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "PR ${state.bestSingleSet} • ${state.progress.totalReps} reps • ${state.streak.longestStreak}d streak • AMRAP & Deck",
                                fontSize = 10.sp,
                                color = TextGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .background(PureBlack)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
                            Text("SHARE", fontSize = 10.sp, fontWeight = FontWeight.Black, color = PureWhite, letterSpacing = 1.sp)
                        }
                    }
                }
            }

            // 6. MONTHLY BOSS POSTER EXPORT (Inverted Black Banner)
            item {
                val monthLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy"))
                SharpCard(padding = 14.dp, backgroundColor = PureBlack, contentColor = PureWhite) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "100% OFFLINE PNG EXPORT",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.4.sp,
                                color = PureWhite.copy(alpha = 0.65f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "MONTHLY BOSS POSTER",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                color = PureWhite
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .background(PureWhite)
                                .clickable {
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
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = PureBlack, modifier = Modifier.size(14.dp))
                            Text("SHARE", fontSize = 10.sp, fontWeight = FontWeight.Black, color = PureBlack, letterSpacing = 1.sp)
                        }
                    }
                    if (statusBanner != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(statusBanner!!, fontSize = 10.sp, color = PureWhite.copy(alpha = 0.8f))
                    }
                }
            }

            // Real Insights
            if (state.progress.insights.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("INSIGHTS", fontSize = 10.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
                        state.progress.insights.forEach { ins ->
                            SharpCard(padding = 12.dp, shadowOffset = 0.dp, borderWidth = 1.5.dp, backgroundColor = SoftGrayBg) {
                                Text(ins.tag, fontSize = 8.5.sp, fontWeight = FontWeight.Black, color = TextGray, letterSpacing = 1.sp)
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(ins.message, fontSize = 12.sp, lineHeight = 17.sp)
                            }
                        }
                    }
                }
            }

            // 6. FILTERABLE SESSION LOGBOOK
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "SESSION LOGBOOK (${filteredHistory.size})",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.3.sp
                    )
                    Row(modifier = Modifier.border(1.dp, PureBlack)) {
                        listOf("ALL", "PATH", "QUICK").forEachIndexed { idx, lbl ->
                            if (idx > 0) Box(Modifier.width(1.dp).height(24.dp).background(PureBlack))
                            Box(
                                modifier = Modifier
                                    .height(24.dp)
                                    .background(if (logFilter == idx) PureBlack else PureWhite)
                                    .clickable { logFilter = idx }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(lbl, fontSize = 8.sp, fontWeight = FontWeight.Black, color = if (logFilter == idx) PureWhite else PureBlack)
                            }
                        }
                    }
                }
            }

            if (filteredHistory.isEmpty()) {
                item {
                    MonoEmptyBox(
                        title = if (state.sessions.isEmpty()) "No sessions yet" else "No sessions in this filter",
                        subtitle = if (state.sessions.isEmpty()) {
                            "Complete your first push-up workout to populate your logbook, heatmap, and charts."
                        } else "Try switching to ALL or log a quick push-up set.",
                        actionLabel = "Log Quick Push-Up Set",
                        onAction = onStartWorkout
                    )
                }
            } else {
                items(filteredHistory, key = { it.id }) { s ->
                    val d = LocalDate.ofEpochDay(s.dateEpochDay).format(fullDateFmt)
                    val expanded = expandedSessionId == s.id
                    val sessionSets = state.allSets.filter { it.sessionId == s.id }.sortedBy { it.setIndex }
                    SharpCard(
                        padding = 13.dp,
                        borderWidth = 1.5.dp,
                        shadowOffset = 0.dp,
                        modifier = Modifier.clickable { expandedSessionId = if (expanded) null else s.id }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(s.title, fontSize = 12.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (s.totalReps >= state.bestSingleSet && s.totalReps > 0 && s.isMaxTest) {
                                        PulsingMilestoneStamp("PR")
                                    } else if (s.mode == "WEEKEND_BOSS") {
                                        PulsingMilestoneStamp("BOSS")
                                    } else if (s.ghostWon == true) {
                                        PulsingMilestoneStamp("WIN")
                                    }
                                    if (!s.qualityTag.isNullOrBlank()) {
                                        Box(modifier = Modifier.border(1.dp, PureBlack).padding(horizontal = 4.dp, vertical = 1.dp)) {
                                            Text(s.qualityTag, fontSize = 8.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                                Text(
                                    "$d • ${formatDuration(s.durationSeconds)}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextGray
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${s.totalReps} REPS", fontSize = 12.5.sp, fontWeight = FontWeight.Black)
                                    Text("+${s.xpEarned} XP", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextGray)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (expanded) "Collapse" else "Expand",
                                    tint = PureBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (expanded) {
                            Spacer(modifier = Modifier.height(10.dp))
                            MonoDivider(thickness = 1.dp, color = HairlineGray)
                            Spacer(modifier = Modifier.height(8.dp))
                            if (sessionSets.isNotEmpty()) {
                                Text(
                                    sessionSets.joinToString("  •  ") { "Set ${it.setIndex + 1}: ${it.completed}/${it.target}" },
                                    fontSize = 11.sp
                                )
                            }
                            if (!s.adaptationNote.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(s.adaptationNote, fontSize = 10.sp, color = TextGray)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .border(1.dp, PureBlack)
                                    .clickable { sessionPendingDeleteId = s.id }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = PureBlack, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("DELETE SESSION", fontSize = 9.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .border(2.dp, PureBlack)
                        .background(PureWhite)
                        .clickable(onClick = onStartWorkout),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "+ LOG QUICK PUSH-UP SET",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.4.sp
                    )
                }
            }
        }
    }

    if (showRecordsShareDialog) {
        PersonalRecordsShareDialog(
            state = state,
            onDismiss = { showRecordsShareDialog = false }
        )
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

@Composable
private fun TelemetryCell(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(value, fontSize = 13.5.sp, fontWeight = FontWeight.Black, color = PureBlack)
        Text(label, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, color = TextGray, letterSpacing = 0.6.sp)
    }
}
