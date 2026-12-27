package com.repforge.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repforge.app.data.local.CustomTemplateEntity
import com.repforge.app.domain.model.BadgeId
import com.repforge.app.domain.model.ChallengeCatalog
import com.repforge.app.ui.components.MonoDivider
import com.repforge.app.ui.components.MonoTopBar
import com.repforge.app.ui.components.SharpCard
import com.repforge.app.ui.components.SharpOutlinedButton
import com.repforge.app.ui.components.SharpPrimaryButton
import com.repforge.app.ui.components.SharpTag
import com.repforge.app.ui.components.SwissHatchProgressBar
import com.repforge.app.ui.components.TopBarSquareIconButton
import com.repforge.app.ui.components.formatDuration
import com.repforge.app.ui.state.MainUiState
import com.repforge.app.ui.theme.HairlineGray
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun ChallengesScreen(
    state: MainUiState,
    onStartDaily: () -> Unit,
    onStartWeeklyRoute: () -> Unit,
    onStart30Day: (Int) -> Unit,
    onStartGhost: () -> Unit,
    onStartGhostSession: (reps: Int, seconds: Int, label: String) -> Unit,
    onStartMaxTest: () -> Unit,
    onStartEmom: (repsPerRound: Int, rounds: Int) -> Unit,
    onStartAmrap: (durationSeconds: Int) -> Unit,
    onStartDeathBy: () -> Unit,
    onStartSallyUp: () -> Unit,
    onStartDeck: (cardCount: Int) -> Unit,
    onStartPyramid: (peak: Int) -> Unit,
    onStartWeekendBoss: () -> Unit,
    onStartStreakRevival: () -> Unit,
    onStartSplitQuick: (targetReps: Int) -> Unit,
    onChangeSplitTarget: (Int) -> Unit,
    onStartTemplate: (CustomTemplateEntity) -> Unit,
    onSaveTemplate: (name: String, sets: List<Int>, restSeconds: Int) -> Unit,
    onDeleteTemplate: (Long) -> Unit,
    onOpenProfile: () -> Unit
) {
    val next30Day = (1..30).firstOrNull { !state.completed30DaySet.contains(it) } ?: 30
    val target30 = ChallengeCatalog.targetFor30Day(next30Day, state.prefs.maxPushUps)
    val routePct = (state.weeklyRoute.achievedReps.toFloat() / state.weeklyRoute.targetReps.coerceAtLeast(1)).coerceIn(0f, 1f)
    val isWeekend = ChallengeCatalog.isWeekend(LocalDate.now())
    val daysToWeekend = ChallengeCatalog.daysUntilWeekend(LocalDate.now())

    val nowTime = LocalTime.now()
    val hoursLeft = (23 - nowTime.hour).coerceAtLeast(0)
    val minsLeft = (59 - nowTime.minute).coerceAtLeast(0)
    val splitTarget = state.prefs.split100Target.coerceAtLeast(50)
    val splitPct = (state.todayReps.toFloat() / splitTarget).coerceIn(0f, 1f)

    var showEmomDialog by remember { mutableStateOf(false) }
    var showPyramidDialog by remember { mutableStateOf(false) }
    var showTemplateDialog by remember { mutableStateOf(false) }
    var showGhostPicker by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        MonoTopBar(
            title = "ARENA",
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
            // Streak Revival banner (if eligible)
            if (state.streakRevival != null) {
                val rev = state.streakRevival
                item {
                    SharpCard(backgroundColor = PureBlack, contentColor = PureWhite) {
                        SharpTag("STREAK REVIVAL", inverted = false)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("RESCUE YOUR ${rev.previousStreak}D STREAK", style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Complete ${rev.targetReps} push-ups today (double target) to revive yesterday's broken streak.",
                            fontSize = 11.5.sp,
                            color = PureWhite.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SharpPrimaryButton(
                            text = "START REDEMPTION (${rev.targetReps} REPS)",
                            onClick = onStartStreakRevival,
                            inverted = true,
                            height = 44.dp
                        )
                    }
                }
            }

            // 1. X-IN-1-DAY SPLIT CARD
            item {
                SharpCard(padding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(66.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val s = 5.dp.toPx()
                                drawCircle(color = SoftGrayBg)
                                drawCircle(color = HairlineGray, style = Stroke(s))
                                drawCircle(color = PureBlack, style = Stroke(1.5.dp.toPx()))
                                if (splitPct > 0f) {
                                    drawArc(
                                        color = PureBlack,
                                        startAngle = -90f,
                                        sweepAngle = 360f * splitPct,
                                        useCenter = false,
                                        style = Stroke(s, cap = StrokeCap.Butt)
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${state.todayReps}", fontSize = 16.sp, fontWeight = FontWeight.Black, lineHeight = 16.sp)
                                Text("/$splitTarget", fontSize = 9.sp, color = TextGray, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            SharpTag(if (state.todayReps >= splitTarget) "COMPLETE!" else "${hoursLeft}H ${minsLeft}M LEFT")
                            Spacer(modifier = Modifier.height(5.dp))
                            Text("$splitTarget-IN-1-DAY SPLIT", fontSize = 15.sp, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                            Text(
                                "Split across micro-sets before midnight (${(splitPct * 100).toInt()}% done).",
                                fontSize = 11.sp,
                                color = TextGray
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(50, 100, 150, 200).forEach { goal ->
                            val sel = splitTarget == goal
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .background(if (sel) PureBlack else PureWhite)
                                    .border(1.5.dp, PureBlack)
                                    .clickable { onChangeSplitTarget(goal) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$goal", fontSize = 11.sp, fontWeight = FontWeight.Black, color = if (sel) PureWhite else PureBlack)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SharpPrimaryButton(
                        text = "+ SPLIT SET (REMAINING ${(splitTarget - state.todayReps).coerceAtLeast(0)})",
                        onClick = { onStartSplitQuick((state.prefs.maxPushUps * 0.7f).toInt().coerceAtLeast(8)) },
                        height = 44.dp
                    )
                }
            }

            // 2. DAILY CHALLENGE
            item {
                SharpCard(padding = 16.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SharpTag(if (state.dailyChallengeDoneToday) "DAILY • DONE" else "DAILY CHALLENGE")
                        SharpTag("+${state.dailyChallenge.bonusXp} XP", inverted = false)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(state.dailyChallenge.title.uppercase(), fontSize = 16.sp, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(state.dailyChallenge.description, fontSize = 11.sp, color = TextGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .border(1.5.dp, PureBlack)
                            .background(SoftGrayBg)
                    ) {
                        state.dailyChallenge.sets.forEachIndexed { idx, s ->
                            if (idx > 0) Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                            Column(modifier = Modifier.weight(1f).padding(10.dp)) {
                                Text("${s.target}", fontSize = 19.sp, fontWeight = FontWeight.Black)
                                Text("SET ${idx + 1}", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = TextGray)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SharpPrimaryButton(
                        text = if (state.dailyChallengeDoneToday) "REPLAY CHALLENGE" else "START DAILY (${state.dailyChallenge.totalReps} REPS)",
                        onClick = onStartDaily,
                        height = 44.dp
                    )
                }
            }

            // 3. WEEKEND BOSS GAUNTLET
            item {
                SharpCard(
                    padding = 16.dp,
                    backgroundColor = if (isWeekend) PureBlack else SoftGrayBg,
                    contentColor = if (isWeekend) PureWhite else PureBlack
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SharpTag(
                            if (isWeekend) "UNLOCKED • SAT–SUN" else "LOCKED • ${daysToWeekend}D LEFT",
                            inverted = !isWeekend,
                            borderColor = if (isWeekend) PureWhite else PureBlack
                        )
                        SharpTag("+200 XP", inverted = false)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            if (isWeekend) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (isWeekend) PureWhite else PureBlack,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            "WEEKEND BOSS GAUNTLET",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            color = if (isWeekend) PureWhite else PureBlack
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        if (isWeekend) "1-shot high-volume finisher. Earn +200 XP & the Weekend Boss badge."
                        else "Unlocks Saturday & Sunday for a +200 XP boss run.",
                        fontSize = 11.sp,
                        color = if (isWeekend) PureWhite.copy(alpha = 0.8f) else TextGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .background(if (isWeekend) PureWhite else HairlineGray)
                            .clickable(enabled = isWeekend) { onStartWeekendBoss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (isWeekend) "ENTER GAUNTLET →" else "RETURNS SATURDAY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp,
                            color = if (isWeekend) PureBlack else TextGray
                        )
                    }
                }
            }

            // 4. TIMED & ARCADE MODES
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = PureBlack, modifier = Modifier.size(16.dp))
                        Text("TIMED MODES", fontSize = 10.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 12.dp) {
                            SharpTag("EMOM", inverted = false)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("ON THE MINUTE", fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Text("Chime + TTS \"Go!\" every 60s", fontSize = 10.sp, color = TextGray, lineHeight = 14.sp)
                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.height(10.dp))
                            SharpPrimaryButton("START", { showEmomDialog = true }, height = 38.dp)
                        }
                        SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 12.dp) {
                            SharpTag("AMRAP", inverted = false)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("RACE THE CLOCK", fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Text(
                                "Best: ${state.prefs.bestAmrap60}/${state.prefs.bestAmrap120}/${state.prefs.bestAmrap180}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextGray
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(60 to "1M", 120 to "2M", 180 to "3M").forEach { (sec, lbl) ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .border(1.5.dp, PureBlack)
                                            .background(PureWhite)
                                            .clickable { onStartAmrap(sec) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(lbl, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 12.dp) {
                            SharpTag("ARCADE", inverted = false)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("DEATH BY PUSH-UPS", fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Text("Min 1: 1, Min 2: 2… until fail", fontSize = 10.sp, color = TextGray, lineHeight = 14.sp)
                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.height(10.dp))
                            SharpPrimaryButton("START", onStartDeathBy, height = 38.dp)
                        }
                        SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 12.dp) {
                            SharpTag("TEMPO", inverted = false)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("BRING SALLY UP", fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Text("3-min DOWN / UP cues", fontSize = 10.sp, color = TextGray, lineHeight = 14.sp)
                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.height(10.dp))
                            SharpPrimaryButton("START", onStartSallyUp, height = 38.dp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 12.dp) {
                            SharpTag("CARDS", inverted = false)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("DECK OF CARDS", fontSize = 12.sp, fontWeight = FontWeight.Black)
                            val bestDeck = if (state.prefs.bestDeckSeconds > 0) "Best: ${formatDuration(state.prefs.bestDeckSeconds)}" else "Draw 2–14 reps"
                            Text(bestDeck, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = TextGray)
                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                SharpOutlinedButton("12", { onStartDeck(12) }, Modifier.weight(1f), height = 38.dp)
                                SharpPrimaryButton("52", { onStartDeck(52) }, Modifier.weight(1f), height = 38.dp)
                            }
                        }
                        SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 12.dp) {
                            SharpTag("LADDER", inverted = false)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("PYRAMID TO PEAK", fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Text("1 → Peak → 1 (5s/rep rest)", fontSize = 10.sp, color = TextGray, lineHeight = 14.sp)
                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.height(10.dp))
                            SharpOutlinedButton("PICK PEAK", { showPyramidDialog = true }, Modifier.fillMaxWidth(), height = 38.dp)
                        }
                    }
                }
            }

            // 5. WEEKLY VOLUME GOAL
            item {
                SharpCard(padding = 16.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("WEEKLY VOLUME GOAL", fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                        Text("${state.weeklyRoute.achievedReps} / ${state.weeklyRoute.targetReps} REPS", fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SwissHatchProgressBar(progress = routePct, height = 10.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    SharpOutlinedButton(
                        text = "WEEKLY ROUTE • ${(routePct * 100).toInt()}% COMPLETE",
                        onClick = onStartWeeklyRoute,
                        modifier = Modifier.fillMaxWidth(),
                        height = 42.dp
                    )
                }
            }

            // 6. CUSTOM TEMPLATES
            item {
                SharpCard(padding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("CUSTOM TEMPLATES", fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                            Text("Save reusable push-up workouts.", fontSize = 11.sp, color = TextGray)
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(PureBlack)
                                .clickable { showTemplateDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "New template", tint = PureWhite, modifier = Modifier.size(20.dp))
                        }
                    }
                    if (state.customTemplates.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        state.customTemplates.forEachIndexed { idx, tpl ->
                            if (idx > 0) MonoDivider(thickness = 1.dp, color = HairlineGray)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tpl.name.uppercase(), fontSize = 11.5.sp, fontWeight = FontWeight.Black)
                                    Text("${tpl.setsList.joinToString(" • ")} reps  |  ${tpl.restSeconds}s rest", fontSize = 9.5.sp, color = TextGray)
                                }
                                SharpOutlinedButton("GO", { onStartTemplate(tpl) }, height = 34.dp)
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(onClick = { onDeleteTemplate(tpl.id) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete template", tint = TextGray, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // 7. 30-DAY PUSH-UP CHALLENGE GRID
            item {
                SharpCard(padding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("30-DAY PUSH-UP CHALLENGE", fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            Text("Day $next30Day target: $target30 reps", fontSize = 11.sp, color = TextGray)
                        }
                        SharpTag("${state.completed30DaySet.size}/30")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        (1..30).toList().chunked(6).forEach { rowDays ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                rowDays.forEach { d ->
                                    val done = state.completed30DaySet.contains(d)
                                    val isNext = d == next30Day && !done
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .background(if (done) PureBlack else if (isNext) SoftGrayBg else PureWhite)
                                            .border(
                                                if (isNext) 2.dp else 1.dp,
                                                if (done || isNext) PureBlack else HairlineGray
                                            )
                                            .clickable { onStart30Day(d) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$d", fontSize = 10.sp, fontWeight = FontWeight.Black, color = if (done) PureWhite else PureBlack)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SharpPrimaryButton(
                        text = if (state.completed30DaySet.size >= 30) "30-DAY COMPLETE!" else "START DAY $next30Day ($target30 REPS)",
                        enabled = state.completed30DaySet.size < 30,
                        onClick = { onStart30Day(next30Day) },
                        height = 44.dp
                    )
                }
            }

            // 8. GHOST MODE & MAX TEST
            item {
                Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 12.dp) {
                        SharpTag("GHOST MODE", inverted = false)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("BEAT YOUR BEST", fontSize = 12.sp, fontWeight = FontWeight.Black)
                        Text("Pace vs ${state.bestSingleSet} reps", fontSize = 10.sp, color = TextGray)
                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.height(10.dp))
                        SharpPrimaryButton("RACE PB", onStartGhost, height = 38.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        SharpOutlinedButton("PICK SESSION", { showGhostPicker = true }, Modifier.fillMaxWidth(), height = 34.dp)
                    }
                    SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 12.dp) {
                        SharpTag("MAX TEST", inverted = false)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("TEST TO FAILURE", fontSize = 12.sp, fontWeight = FontWeight.Black)
                        Text("Record: ${state.bestSingleSet} reps", fontSize = 10.sp, color = TextGray)
                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.height(10.dp))
                        SharpOutlinedButton("START", onStartMaxTest, Modifier.fillMaxWidth(), height = 38.dp)
                    }
                }
            }

            // 9. SEASONAL 10K CLUB
            item {
                SharpCard(padding = 16.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("SEASONAL 10K CLUB", fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                        Text("${state.progress.totalReps} LIFETIME", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = TextGray)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    ChallengeCatalog.seasonalMilestones.forEach { (label, goal) ->
                        val frac = (state.progress.totalReps.toFloat() / goal).coerceIn(0f, 1f)
                        Column(modifier = Modifier.padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(label, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                Text("${(frac * 100).toInt()}%", fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                            SwissHatchProgressBar(progress = frac, height = 7.dp)
                        }
                    }
                }
            }

            // 10. BADGES PREVIEW
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "BADGES (${state.unlockedBadges.size}/${BadgeId.entries.size})",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.4.sp
                    )
                    BadgeId.entries.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { badge ->
                                val unlocked = state.unlockedBadges.contains(badge)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (unlocked) PureBlack else SoftGrayBg)
                                        .border(1.5.dp, PureBlack)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        badge.title.uppercase(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (unlocked) PureWhite else PureBlack,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        badge.requirementLabel,
                                        fontSize = 9.sp,
                                        color = if (unlocked) PureWhite.copy(alpha = 0.78f) else TextGray
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showEmomDialog) {
        var reps by remember { mutableIntStateOf((state.prefs.maxPushUps * 0.5f).toInt().coerceIn(4, 20)) }
        var rounds by remember { mutableIntStateOf(10) }
        AlertDialog(
            onDismissRequest = { showEmomDialog = false },
            containerColor = PureWhite,
            title = { Text("EMOM SETUP", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Reps / minute: $reps", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SharpOutlinedButton("-", { reps = (reps - 1).coerceAtLeast(2) }, height = 36.dp)
                            SharpOutlinedButton("+", { reps = (reps + 1).coerceAtMost(40) }, height = 36.dp)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Minutes: $rounds", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SharpOutlinedButton("-", { rounds = (rounds - 1).coerceAtLeast(2) }, height = 36.dp)
                            SharpOutlinedButton("+", { rounds = (rounds + 1).coerceAtMost(30) }, height = 36.dp)
                        }
                    }
                    Text("Total volume: ${reps * rounds} push-ups", style = MaterialTheme.typography.labelSmall, color = TextGray)
                }
            },
            confirmButton = {
                TextButton(onClick = { showEmomDialog = false; onStartEmom(reps, rounds) }) {
                    Text("START EMOM", color = PureBlack, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = { TextButton(onClick = { showEmomDialog = false }) { Text("CANCEL", color = TextGray) } }
        )
    }

    if (showPyramidDialog) {
        var peak by remember { mutableIntStateOf(6) }
        val total = peak * peak
        AlertDialog(
            onDismissRequest = { showPyramidDialog = false },
            containerColor = PureWhite,
            title = { Text("PYRAMID TO PEAK", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("1 → $peak → 1  ($total total push-ups)", style = MaterialTheme.typography.titleMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(4, 5, 6, 8, 10).forEach { p ->
                            val sel = peak == p
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .background(if (sel) PureBlack else PureWhite)
                                    .border(1.5.dp, PureBlack)
                                    .clickable { peak = p },
                                contentAlignment = Alignment.Center
                            ) { Text("$p", style = MaterialTheme.typography.labelLarge, color = if (sel) PureWhite else PureBlack) }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPyramidDialog = false; onStartPyramid(peak) }) {
                    Text("START", color = PureBlack, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = { TextButton(onClick = { showPyramidDialog = false }) { Text("CANCEL", color = TextGray) } }
        )
    }

    if (showGhostPicker) {
        AlertDialog(
            onDismissRequest = { showGhostPicker = false },
            containerColor = PureWhite,
            title = { Text("RACE A PAST SESSION", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.sessions.isEmpty()) {
                        Text("No saved sessions yet — complete one workout first.", color = TextGray)
                    } else {
                        state.sessions.take(6).forEach { s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, PureBlack)
                                    .clickable {
                                        showGhostPicker = false
                                        onStartGhostSession(s.totalReps, s.durationSeconds.coerceAtLeast(10), "GHOST VS ${s.totalReps}")
                                    }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.title, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                    Text(formatDuration(s.durationSeconds), style = MaterialTheme.typography.labelSmall, color = TextGray)
                                }
                                Text("${s.totalReps} REPS", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGhostPicker = false }) { Text("CLOSE", color = PureBlack, fontWeight = FontWeight.Black) }
            }
        )
    }

    if (showTemplateDialog) {
        var name by remember { mutableStateOf("Morning Burn") }
        var setsText by remember { mutableStateOf("15, 15, 15, 15") }
        var rest by remember { mutableIntStateOf(45) }
        AlertDialog(
            onDismissRequest = { showTemplateDialog = false },
            containerColor = PureWhite,
            title = { Text("NEW TEMPLATE", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Template name") }, singleLine = true)
                    OutlinedTextField(value = setsText, onValueChange = { setsText = it }, label = { Text("Sets (comma separated)") }, singleLine = true)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Rest: ${rest}s", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SharpOutlinedButton("-15", { rest = (rest - 15).coerceAtLeast(15) }, height = 36.dp)
                            SharpOutlinedButton("+15", { rest = (rest + 15).coerceAtMost(180) }, height = 36.dp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = setsText.split(",", " ").mapNotNull { it.trim().toIntOrNull() }.filter { it > 0 }
                    if (parsed.isNotEmpty()) {
                        onSaveTemplate(name, parsed, rest)
                        showTemplateDialog = false
                    }
                }) { Text("SAVE", color = PureBlack, fontWeight = FontWeight.Black) }
            },
            dismissButton = { TextButton(onClick = { showTemplateDialog = false }) { Text("CANCEL", color = TextGray) } }
        )
    }
}
