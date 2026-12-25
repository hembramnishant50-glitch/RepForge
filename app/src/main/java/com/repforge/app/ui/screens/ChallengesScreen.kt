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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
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
import com.repforge.app.ui.components.SharpProgressBar
import com.repforge.app.ui.components.SharpTag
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

    // Midnight countdown for 100-in-1-Day Split Challenge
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
            title = "CHALLENGES",
            trailing = {
                IconButton(onClick = onOpenProfile, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Person, contentDescription = "Profile", tint = PureBlack)
                }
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
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .background(PureWhite)
                                .clickable { onStartStreakRevival() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("START REDEMPTION (${rev.targetReps} REPS)", style = MaterialTheme.typography.labelLarge, color = PureBlack)
                        }
                    }
                }
            }

            // 100-in-1-Day Split Challenge with circular countdown ring
            item {
                SharpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val s = 6.dp.toPx()
                                drawCircle(color = HairlineGray, style = Stroke(s))
                                if (splitPct > 0f) {
                                    drawArc(
                                        color = PureBlack,
                                        startAngle = -90f,
                                        sweepAngle = 360f * splitPct,
                                        useCenter = false,
                                        style = Stroke(s, cap = StrokeCap.Round)
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${state.todayReps}", fontSize = 18.sp, fontWeight = FontWeight.Black)
                                Text("/$splitTarget", fontSize = 9.sp, color = TextGray, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            SharpTag(if (state.todayReps >= splitTarget) "COMPLETE!" else "${hoursLeft}H ${minsLeft}M LEFT")
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$splitTarget-IN-1-DAY SPLIT", style = MaterialTheme.typography.titleLarge)
                            Text("Split across micro-sets before midnight.", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(50, 100, 150, 200).forEach { goal ->
                            val sel = splitTarget == goal
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .background(if (sel) PureBlack else PureWhite)
                                    .border(1.dp, PureBlack)
                                    .clickable { onChangeSplitTarget(goal) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$goal", style = MaterialTheme.typography.labelSmall, color = if (sel) PureWhite else PureBlack)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SharpPrimaryButton(
                        text = "+ Split Set (remaining ${(splitTarget - state.todayReps).coerceAtLeast(10)})",
                        onClick = { onStartSplitQuick((state.prefs.maxPushUps * 0.7f).toInt().coerceAtLeast(8)) },
                        height = 46.dp
                    )
                }
            }

            // Daily Push-Up Challenge
            item {
                SharpCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SharpTag(if (state.dailyChallengeDoneToday) "DAILY • DONE" else "DAILY CHALLENGE")
                        SharpTag("+${state.dailyChallenge.bonusXp} XP", inverted = false)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(state.dailyChallenge.title.uppercase(), style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(state.dailyChallenge.description, style = MaterialTheme.typography.bodyMedium, color = TextGray)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.dailyChallenge.sets.forEachIndexed { idx, s ->
                            SharpCard(modifier = Modifier.weight(1f), padding = 10.dp) {
                                Text("${s.target}", style = MaterialTheme.typography.titleLarge)
                                Text("Set ${idx + 1}", style = MaterialTheme.typography.labelSmall, color = TextGray)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SharpPrimaryButton(
                        text = if (state.dailyChallengeDoneToday) "Replay Challenge" else "Start Daily (${state.dailyChallenge.totalReps} reps)",
                        onClick = onStartDaily
                    )
                }
            }

            // Weekend Boss Gauntlet (Sat–Sun exclusive)
            item {
                SharpCard(backgroundColor = if (isWeekend) PureBlack else SoftGrayBg, contentColor = if (isWeekend) PureWhite else PureBlack) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        SharpTag(if (isWeekend) "UNLOCKED • SAT–SUN" else "LOCKED • ${daysToWeekend}D LEFT", inverted = !isWeekend)
                        SharpTag("+200 XP", inverted = false)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!isWeekend) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = PureBlack, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            "WEEKEND BOSS GAUNTLET",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isWeekend) PureWhite else PureBlack
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        if (isWeekend) "1-shot high-volume finisher. Earn +200 XP & the Weekend Boss badge."
                        else "Unlocks Saturday & Sunday for a +200 XP boss run.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isWeekend) PureWhite.copy(alpha = 0.8f) else TextGray
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .background(if (isWeekend) PureWhite else HairlineGray)
                            .clickable(enabled = isWeekend) { onStartWeekendBoss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (isWeekend) "ENTER GAUNTLET" else "RETURNS SATURDAY",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isWeekend) PureBlack else TextGray
                        )
                    }
                }
            }

            // TRAINING MODES: EMOM & AMRAP
            item {
                Text("TIMED MODES", style = MaterialTheme.typography.labelLarge, color = TextGray)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 14.dp) {
                        SharpTag("EMOM", inverted = false)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("ON THE MINUTE", style = MaterialTheme.typography.titleMedium)
                        Text("Chime + TTS \"Go!\" every 60s", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.height(10.dp))
                        SharpPrimaryButton("CONFIGURE", { showEmomDialog = true }, height = 42.dp)
                    }
                    SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 14.dp) {
                        SharpTag("AMRAP", inverted = false)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("RACE THE CLOCK", style = MaterialTheme.typography.titleMedium)
                        Text("Best: ${state.prefs.bestAmrap60}/${state.prefs.bestAmrap120}/${state.prefs.bestAmrap180}", style = MaterialTheme.typography.labelSmall, color = TextGray)
                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(60 to "1M", 120 to "2M", 180 to "3M").forEach { (sec, lbl) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .border(1.2.dp, PureBlack)
                                        .clickable { onStartAmrap(sec) },
                                    contentAlignment = Alignment.Center
                                ) { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                            }
                        }
                    }
                }
            }

            // SPECIALTY CHALLENGES: Death By, Sally Up, Deck of Cards, Pyramid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 14.dp) {
                            SharpTag("ARCADE", inverted = false)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("DEATH BY PUSH-UPS", style = MaterialTheme.typography.titleMedium)
                            Text("Min 1: 1, Min 2: 2… until fail", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.height(10.dp))
                            SharpPrimaryButton("START", onStartDeathBy, height = 42.dp)
                        }
                        SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 14.dp) {
                            SharpTag("TEMPO HOLD", inverted = false)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("BRING SALLY UP", style = MaterialTheme.typography.titleMedium)
                            Text("3-min DOWN / UP cues", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.height(10.dp))
                            SharpOutlinedButton("START", onStartSallyUp, Modifier.fillMaxWidth(), height = 42.dp)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 14.dp) {
                            SharpTag("CARDS", inverted = false)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("DECK OF CARDS", style = MaterialTheme.typography.titleMedium)
                            val bestDeck = if (state.prefs.bestDeckSeconds > 0) "Best: ${formatDuration(state.prefs.bestDeckSeconds)}" else "Draw 2–14 reps"
                            Text(bestDeck, style = MaterialTheme.typography.labelSmall, color = TextGray)
                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                SharpOutlinedButton("12", { onStartDeck(12) }, Modifier.weight(1f), height = 42.dp)
                                SharpPrimaryButton("52", { onStartDeck(52) }, Modifier.weight(1f), height = 42.dp)
                            }
                        }
                        SharpCard(modifier = Modifier.weight(1f).fillMaxHeight(), padding = 14.dp) {
                            SharpTag("LADDER", inverted = false)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("PYRAMID TO PEAK", style = MaterialTheme.typography.titleMedium)
                            Text("1 → Peak → 1 (5s/rep rest)", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.height(10.dp))
                            SharpOutlinedButton("PICK PEAK", { showPyramidDialog = true }, Modifier.fillMaxWidth(), height = 42.dp)
                        }
                    }
                }
            }

            // Custom Workout Builder
            item {
                SharpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("CUSTOM TEMPLATES", style = MaterialTheme.typography.titleLarge)
                            Text("Save reusable push-up workouts.", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(PureBlack)
                                .clickable { showTemplateDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "New template", tint = PureWhite)
                        }
                    }
                    if (state.customTemplates.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        state.customTemplates.forEachIndexed { idx, tpl ->
                            if (idx > 0) MonoDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tpl.name.uppercase(), style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${tpl.setsList.joinToString(" • ")} reps  |  ${tpl.restSeconds}s rest",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextGray
                                    )
                                }
                                SharpOutlinedButton("GO", { onStartTemplate(tpl) }, height = 36.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                IconButton(onClick = { onDeleteTemplate(tpl.id) }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete template", tint = TextGray, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Weekly Push-Up Route
            item {
                SharpCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("THIS WEEK'S ROUTE", style = MaterialTheme.typography.labelSmall, color = TextGray)
                        Text("1/1 ACTIVE", style = MaterialTheme.typography.labelSmall, color = TextGray)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(state.weeklyRoute.title.uppercase(), style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(state.weeklyRoute.description, style = MaterialTheme.typography.bodyMedium, color = TextGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    SharpProgressBar(progress = routePct, height = 7.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("${state.weeklyRoute.achievedReps} / ${state.weeklyRoute.targetReps} reps", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(12.dp))
                    SharpOutlinedButton("ADD ROUTE SET", onStartWeeklyRoute, Modifier.fillMaxWidth(), height = 46.dp)
                }
            }

            // 30-Day Push-Up Challenge Grid
            item {
                SharpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("30-DAY PUSH-UP CHALLENGE", style = MaterialTheme.typography.titleLarge)
                            Text("Day $next30Day target: $target30 reps", style = MaterialTheme.typography.bodyMedium, color = TextGray)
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
                                        Text("$d", style = MaterialTheme.typography.labelSmall, color = if (done) PureWhite else PureBlack)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SharpPrimaryButton(
                        text = if (state.completed30DaySet.size >= 30) "30-Day Complete!" else "Start Day $next30Day ($target30 reps)",
                        enabled = state.completed30DaySet.size < 30,
                        onClick = { onStart30Day(next30Day) }
                    )
                }
            }

            // Ghost Mode & Max Test
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SharpCard(modifier = Modifier.weight(1f), padding = 14.dp) {
                        SharpTag("GHOST MODE", inverted = false)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("BEAT YOUR BEST", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("Pace vs ${state.bestSingleSet} reps", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                        Spacer(modifier = Modifier.height(10.dp))
                        SharpPrimaryButton("RACE PB", onStartGhost, height = 40.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        SharpOutlinedButton("PICK SESSION", { showGhostPicker = true }, Modifier.fillMaxWidth(), height = 36.dp)
                    }
                    SharpCard(modifier = Modifier.weight(1f), padding = 14.dp) {
                        SharpTag("MAX TEST", inverted = false)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("TEST TO FAILURE", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("Record: ${state.bestSingleSet} reps", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                        Spacer(modifier = Modifier.height(10.dp))
                        SharpOutlinedButton("START", onStartMaxTest, Modifier.fillMaxWidth(), height = 44.dp)
                    }
                }
            }

            // Seasonal 10K / 25K / 100K Club
            item {
                SharpCard {
                    Text("SEASONAL 10K CLUB", style = MaterialTheme.typography.titleLarge)
                    Text("Lifetime push-ups: ${state.progress.totalReps} reps", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                    Spacer(modifier = Modifier.height(10.dp))
                    ChallengeCatalog.seasonalMilestones.forEach { (label, goal) ->
                        val frac = (state.progress.totalReps.toFloat() / goal).coerceIn(0f, 1f)
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(label, style = MaterialTheme.typography.labelLarge)
                                Text("${(frac * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = TextGray)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            SharpProgressBar(progress = frac, height = 6.dp)
                        }
                    }
                }
            }

            // Badges summary
            item {
                SharpCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("BADGES", style = MaterialTheme.typography.titleLarge)
                        Text("${state.unlockedBadges.size} / ${BadgeId.entries.size}", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    BadgeId.entries.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { badge ->
                                val unlocked = state.unlockedBadges.contains(badge)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (unlocked) PureBlack else SoftGrayBg)
                                        .border(1.dp, if (unlocked) PureBlack else HairlineGray)
                                        .padding(10.dp)
                                ) {
                                    Text(badge.title.uppercase(), style = MaterialTheme.typography.labelSmall, color = if (unlocked) PureWhite else PureBlack)
                                    Text(badge.requirementLabel, style = MaterialTheme.typography.bodyMedium, color = if (unlocked) PureWhite.copy(alpha = 0.75f) else TextGray)
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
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
                                    .border(1.2.dp, PureBlack)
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
                                    .border(1.dp, PureBlack)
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
