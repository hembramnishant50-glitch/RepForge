package com.repforge.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.repforge.app.domain.engine.RoadPlanDay
import com.repforge.app.domain.model.BadgeId
import com.repforge.app.ui.components.MonoDivider
import com.repforge.app.ui.components.PushupBrandEmblem
import com.repforge.app.ui.components.SharpPrimaryButton
import com.repforge.app.ui.components.SharpTag
import com.repforge.app.ui.components.SwissPanel
import com.repforge.app.ui.components.SwissSegmentedTabs
import com.repforge.app.ui.components.TopBarSquareIconButton
import com.repforge.app.ui.components.brutalistShadow
import com.repforge.app.ui.state.MainUiState
import com.repforge.app.ui.theme.HairlineGray
import com.repforge.app.ui.theme.MidGray
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray

/**
 * Full-screen Neo-Swiss path modal powered strictly by real Room/DataStore state:
 * - Real actionable steps from [state.planDays]
 * - Real progression chart across phases 1–3 with Boss (Max Test) diamond markers
 * - Real badge progress computed from [state]
 * - Full winding S-curve map grouped by week phases
 */
@Composable
fun FullPathModal(
    state: MainUiState,
    onClose: () -> Unit,
    onStartDay: (RoadPlanDay) -> Unit
) {
    val actionableDays = remember(state.planDays) { state.planDays.filter { !it.isRestDay } }
    val totalSteps = actionableDays.size
    val completedSteps = actionableDays.count { it.isCompleted }
    val remainingSteps = (totalSteps - completedSteps).coerceAtLeast(0)
    val peakTarget = actionableDays.maxOfOrNull { it.totalTarget } ?: 100
    val currentDayNumber = state.currentPlanDay?.dayNumber ?: actionableDays.firstOrNull { !it.isCompleted }?.dayNumber

    var viewMode by remember { mutableIntStateOf(0) } // 0=ALL, 1=CHART, 2=BADGES, 3=FULL MAP
    var phaseFilter by remember { mutableIntStateOf(0) } // 0=ALL, 1=P1, 2=P2, 3=P3
    var badgeFilter by remember { mutableIntStateOf(0) } // 0=ALL, 1=UNLOCKED, 2=UPCOMING
    var selectedStepDayNumber by remember { mutableStateOf(currentDayNumber ?: actionableDays.firstOrNull()?.dayNumber) }
    var expandedNodeDay by remember { mutableStateOf(currentDayNumber) }

    val phaseChunkSize = (totalSteps / 3).coerceAtLeast(1)
    fun phaseForIndex(idx: Int): Int = when {
        idx < phaseChunkSize -> 1
        idx < phaseChunkSize * 2 -> 2
        else -> 3
    }

    val chartDays = remember(actionableDays, phaseFilter) {
        if (phaseFilter == 0) actionableDays
        else actionableDays.filterIndexed { idx, _ -> phaseForIndex(idx) == phaseFilter }
    }
    val selectedStep = actionableDays.firstOrNull { it.dayNumber == selectedStepDayNumber }
        ?: state.currentPlanDay
        ?: actionableDays.firstOrNull()

    val totalBadges = BadgeId.entries.size
    val unlockedCount = state.unlockedBadges.size
    val filteredBadges = remember(badgeFilter, state.unlockedBadges) {
        when (badgeFilter) {
            1 -> BadgeId.entries.filter { state.unlockedBadges.contains(it) }
            2 -> BadgeId.entries.filter { !state.unlockedBadges.contains(it) }
            else -> BadgeId.entries
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)
    ) {
        Column(modifier = Modifier.fillMaxSize().background(PureWhite)) {
            // Sticky Header + KPI Strip + Sub-Tabs
            Column(modifier = Modifier.fillMaxWidth().background(PureWhite)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TopBarSquareIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Forge",
                            onClick = onClose
                        )
                        Text(
                            "FULL $totalSteps-STEP PATH",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.8.sp,
                            color = PureBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    SharpTag("100 GOAL", inverted = true)
                }

                MonoDivider(thickness = 1.5.dp)

                // 4-Metric KPI Strip
                Row(modifier = Modifier.fillMaxWidth().height(48.dp).background(SoftGrayBg)) {
                    KpiCell("$completedSteps/$totalSteps", "DONE", Modifier.weight(1f))
                    Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                    KpiCell("$remainingSteps", "LEFT", Modifier.weight(1f))
                    Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                    KpiCell("$unlockedCount/$totalBadges", "BADGES", Modifier.weight(1f))
                    Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                    KpiCell("$peakTarget", "PEAK", Modifier.weight(1f))
                }

                SwissSegmentedTabs(
                    tabs = listOf("ALL", "CHART", "BADGES", "FULL MAP"),
                    selectedIndex = viewMode,
                    onSelect = { viewMode = it },
                    height = 40.dp
                )
            }

            // Scrollable Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. COMPLETE PROGRESSION CHART
                if (viewMode == 0 || viewMode == 1) {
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
                                Text("COMPLETE PROGRESSION CHART", fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            }
                            val firstReps = actionableDays.firstOrNull()?.totalTarget ?: 0
                            Text("$firstReps → $peakTarget REPS", fontSize = 9.sp, fontWeight = FontWeight.Black)
                        }
                        MonoDivider(thickness = 1.5.dp)

                        // Phase Filters
                        Row(modifier = Modifier.fillMaxWidth().height(32.dp)) {
                            listOf("ALL ($totalSteps)", "P1", "P2", "P3").forEachIndexed { idx, lbl ->
                                if (idx > 0) Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(if (phaseFilter == idx) PureBlack else PureWhite)
                                        .clickable { phaseFilter = idx },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        lbl,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (phaseFilter == idx) PureWhite else PureBlack
                                    )
                                }
                            }
                        }
                        MonoDivider(thickness = 1.5.dp)

                        // Interactive Bar Chart
                        if (chartDays.isNotEmpty()) {
                            val maxReps = chartDays.maxOf { it.totalTarget }.coerceAtLeast(1)
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .padding(top = 14.dp),
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    chartDays.forEach { day ->
                                        val isToday = day.dayNumber == currentDayNumber
                                        val isSelected = day.dayNumber == selectedStep?.dayNumber
                                        val frac = (day.totalTarget.toFloat() / maxReps.toFloat()).coerceIn(0.08f, 1f)
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clickable { selectedStepDayNumber = day.dayNumber },
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Bottom
                                        ) {
                                            if (day.isMaxTest) {
                                                Canvas(modifier = Modifier.size(7.dp)) {
                                                    val p = Path().apply {
                                                        moveTo(size.width / 2f, 0f)
                                                        lineTo(size.width, size.height / 2f)
                                                        lineTo(size.width / 2f, size.height)
                                                        lineTo(0f, size.height / 2f)
                                                        close()
                                                    }
                                                    drawPath(p, PureBlack)
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .fillMaxHeight(frac * 0.88f)
                                                    .border(if (isSelected || isToday) 2.dp else 1.dp, PureBlack)
                                            ) {
                                                when {
                                                    day.isCompleted -> Box(Modifier.fillMaxSize().background(PureBlack))
                                                    isToday -> Box(Modifier.fillMaxSize().background(PureWhite))
                                                    else -> Canvas(Modifier.fillMaxSize()) {
                                                        drawRect(SoftGrayBg)
                                                        clipRect {
                                                            val step = 5.dp.toPx()
                                                            var x = -size.height
                                                            while (x < size.width + size.height) {
                                                                drawLine(PureBlack.copy(alpha = 0.45f), Offset(x, size.height), Offset(x + size.height, 0f), 1.dp.toPx())
                                                                x += step
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                MonoDivider(thickness = 1.5.dp)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        LegendSwatch("DONE", filled = true)
                                        LegendSwatch("TODAY", filled = false, thick = true)
                                        LegendSwatch("NEXT", filled = false, hatched = true)
                                    }
                                    Text("◆ MAX TEST", fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }

                        // Selected Step Inspector
                        if (selectedStep != null) {
                            MonoDivider(thickness = 1.5.dp)
                            val xpEst = selectedStep.totalTarget + 25
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SoftGrayBg)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "DAY ${selectedStep.dayNumber} • W${selectedStep.weekNumber} • ${if (selectedStep.isMaxTest) "MAX TEST" else "TRAINING"}",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.9.sp
                                    )
                                    Text(
                                        "${selectedStep.totalTarget} REPS (${selectedStep.targetSets.joinToString(" / ")}) • +$xpEst XP",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (selectedStep.isCompleted) {
                                    SharpTag("DONE ✓", inverted = true)
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .background(PureBlack)
                                            .clickable {
                                                onClose()
                                                onStartDay(selectedStep)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text("DO IT →", fontSize = 9.5.sp, fontWeight = FontWeight.Black, color = PureWhite, letterSpacing = 0.9.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. ALL ACHIEVEMENTS (real progress from MainUiState)
                if (viewMode == 0 || viewMode == 2) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = PureBlack, modifier = Modifier.size(16.dp))
                                Text("ALL ACHIEVEMENTS ($unlockedCount/$totalBadges)", fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            }
                            Row(modifier = Modifier.border(1.dp, PureBlack)) {
                                listOf("ALL", "DONE", "NEXT").forEachIndexed { idx, lbl ->
                                    if (idx > 0) Box(Modifier.width(1.dp).height(24.dp).background(PureBlack))
                                    Box(
                                        modifier = Modifier
                                            .height(24.dp)
                                            .background(if (badgeFilter == idx) PureBlack else PureWhite)
                                            .clickable { badgeFilter = idx }
                                            .padding(horizontal = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            lbl,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (badgeFilter == idx) PureWhite else PureBlack
                                        )
                                    }
                                }
                            }
                        }

                        filteredBadges.chunked(2).forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEach { badge ->
                                    val unlocked = state.unlockedBadges.contains(badge)
                                    val (pct, reqStatus) = computeBadgeProgress(badge, state, unlocked)
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .then(if (unlocked) Modifier.brutalistShadow(2.dp) else Modifier)
                                            .background(if (unlocked) PureWhite else SoftGrayBg)
                                            .border(1.5.dp, PureBlack)
                                            .padding(11.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            SharpTag(if (unlocked) "UNLOCKED" else "LOCKED", inverted = unlocked)
                                            Text("$pct%", fontSize = 9.sp, fontWeight = FontWeight.Black)
                                        }
                                        Text(badge.title.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(badge.description, fontSize = 9.5.sp, color = TextGray, lineHeight = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text(reqStatus, fontSize = 8.5.sp, fontWeight = FontWeight.Black, color = PureBlack)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .background(PureWhite)
                                                .border(1.dp, PureBlack)
                                        ) {
                                            if (pct > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(pct / 100f)
                                                        .fillMaxHeight()
                                                        .background(PureBlack)
                                                )
                                            }
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                // 3. FULL WINDING S-CURVE JOURNEY MAP
                if (viewMode == 0 || viewMode == 3) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Explore, contentDescription = null, tint = PureBlack, modifier = Modifier.size(16.dp))
                            Text("FULL $totalSteps-STEP JOURNEY MAP", fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                        }

                        listOf(
                            1 to "PHASE 1 • FOUNDATION",
                            2 to "PHASE 2 • ENGINE BUILDER",
                            3 to "PHASE 3 • CENTURY PUSH"
                        ).forEach { (phaseNum, phaseTitle) ->
                            val phaseDays = actionableDays.filterIndexed { idx, _ -> phaseForIndex(idx) == phaseNum }
                            if (phaseDays.isNotEmpty()) {
                                val firstD = phaseDays.first().dayNumber
                                val lastD = phaseDays.last().dayNumber
                                SwissPanel(shadowOffset = 0.dp) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(PureBlack)
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            "$phaseTitle (DAYS $firstD–$lastD)",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 1.2.sp,
                                            color = PureWhite
                                        )
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(SoftGrayBg)
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        phaseDays.forEachIndexed { idx, day ->
                                            val isToday = day.dayNumber == currentDayNumber
                                            val isExpanded = expandedNodeDay == day.dayNumber
                                            val alignRight = idx % 2 == 1
                                            val xpEst = day.totalTarget + 25

                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { expandedNodeDay = if (isExpanded) null else day.dayNumber },
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    val node: @Composable () -> Unit = {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(44.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    when {
                                                                        day.isCompleted || isToday -> PureBlack
                                                                        else -> PureWhite
                                                                    }
                                                                )
                                                                .border(2.dp, PureBlack, CircleShape),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            when {
                                                                day.isCompleted -> Icon(Icons.Rounded.Check, contentDescription = null, tint = PureWhite, modifier = Modifier.size(20.dp))
                                                                isToday -> PushupBrandEmblem(modifier = Modifier.size(24.dp), color = PureWhite)
                                                                day.isMaxTest -> Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = PureBlack, modifier = Modifier.size(18.dp))
                                                                else -> Text("${day.dayNumber}", fontSize = 11.sp, fontWeight = FontWeight.Black, color = MidGray)
                                                            }
                                                        }
                                                    }
                                                    val card: @Composable () -> Unit = {
                                                        Column(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .then(if (isToday) Modifier.brutalistShadow(2.dp) else Modifier)
                                                                .background(PureWhite)
                                                                .border(1.5.dp, if (isToday || day.isCompleted) PureBlack else HairlineGray)
                                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                                        ) {
                                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                                Text(
                                                                    "${if (isToday) "TODAY • " else ""}DAY ${day.dayNumber} • ${if (day.isMaxTest) "MAX TEST" else "TRAINING"}",
                                                                    fontSize = 8.5.sp,
                                                                    fontWeight = FontWeight.Black,
                                                                    letterSpacing = 0.8.sp,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                    modifier = Modifier.weight(1f)
                                                                )
                                                                Text("+$xpEst XP", fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                                                            }
                                                            Spacer(modifier = Modifier.height(2.dp))
                                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                                Text("${day.totalTarget} REPS", fontSize = 12.sp, fontWeight = FontWeight.Black)
                                                                Text("Sets: ${day.targetSets.joinToString(" / ")}", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = TextGray)
                                                            }
                                                        }
                                                    }
                                                    if (alignRight) {
                                                        card(); node()
                                                    } else {
                                                        node(); card()
                                                    }
                                                }

                                                if (isExpanded && !day.isCompleted) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .background(PureWhite)
                                                            .border(1.5.dp, PureBlack)
                                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            if (isToday) "READY FOR TODAY" else "PREVIEW / JUMP AHEAD",
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = TextGray
                                                        )
                                                        Box(
                                                            modifier = Modifier
                                                                .background(PureBlack)
                                                                .clickable {
                                                                    onClose()
                                                                    onStartDay(day)
                                                                }
                                                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                                        ) {
                                                            Text("START DAY ${day.dayNumber} →", fontSize = 9.sp, fontWeight = FontWeight.Black, color = PureWhite, letterSpacing = 0.8.sp)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Close Bar
            MonoDivider(thickness = 2.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(14.dp)
            ) {
                SharpPrimaryButton("BACK TO FORGE", onClose, height = 46.dp)
            }
        }
    }
}

@Composable
private fun KpiCell(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Black, color = PureBlack)
        Text(label, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = TextGray, letterSpacing = 0.6.sp)
    }
}

@Composable
private fun LegendSwatch(label: String, filled: Boolean, thick: Boolean = false, hatched: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(if (filled) PureBlack else if (hatched) HairlineGray else PureWhite)
                .border(if (thick) 2.dp else 1.dp, PureBlack)
        )
        Text(label, fontSize = 8.sp, fontWeight = FontWeight.Black)
    }
}

private fun computeBadgeProgress(badge: BadgeId, state: MainUiState, unlocked: Boolean): Pair<Int, String> {
    if (unlocked) return 100 to badge.requirementLabel
    val reps = state.progress.totalReps
    val workouts = state.progress.totalWorkouts
    val bestStreak = maxOf(state.streak.currentStreak, state.streak.longestStreak)
    val bestSet = state.bestSingleSet
    return when (badge) {
        BadgeId.FIRST_FORGE -> ((workouts.coerceAtMost(1) * 100) to "$workouts/1 workout")
        BadgeId.REPS_50 -> ((reps * 100 / 50).coerceIn(0, 99) to "$reps/50 reps")
        BadgeId.REPS_100 -> ((reps * 100 / 100).coerceIn(0, 99) to "$reps/100 reps")
        BadgeId.REPS_500 -> ((reps * 100 / 500).coerceIn(0, 99) to "$reps/500 reps")
        BadgeId.REPS_1000 -> ((reps * 100 / 1000).coerceIn(0, 99) to "$reps/1,000 reps")
        BadgeId.REPS_5000 -> ((reps * 100 / 5000).coerceIn(0, 99) to "$reps/5,000 reps")
        BadgeId.REPS_10000 -> ((reps * 100 / 10000).coerceIn(0, 99) to "$reps/10,000 reps")
        BadgeId.REPS_25000 -> ((reps * 100 / 25000).coerceIn(0, 99) to "$reps/25,000 reps")
        BadgeId.REPS_100000 -> ((reps * 100 / 100000).coerceIn(0, 99) to "$reps/100,000 reps")
        BadgeId.STREAK_3 -> ((bestStreak * 100 / 3).coerceIn(0, 99) to "$bestStreak/3 days")
        BadgeId.STREAK_7 -> ((bestStreak * 100 / 7).coerceIn(0, 99) to "$bestStreak/7 days")
        BadgeId.STREAK_30 -> ((bestStreak * 100 / 30).coerceIn(0, 99) to "$bestStreak/30 days")
        BadgeId.CENTURY_SET -> ((bestSet * 100 / 100).coerceIn(0, 99) to "$bestSet/100 in 1 set")
        BadgeId.DAY_30_FINISHER -> ((state.completed30DaySet.size * 100 / 30).coerceIn(0, 99) to "${state.completed30DaySet.size}/30 days")
        else -> (0 to badge.requirementLabel)
    }
}
