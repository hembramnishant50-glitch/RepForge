package com.repforge.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repforge.app.domain.engine.RoadPlanDay
import com.repforge.app.ui.components.MonoDivider
import com.repforge.app.ui.components.MonoTopBar
import com.repforge.app.ui.components.PushupBrandEmblem
import com.repforge.app.ui.components.SharpCard
import com.repforge.app.ui.components.SharpOutlinedButton
import com.repforge.app.ui.components.SharpPrimaryButton
import com.repforge.app.ui.components.SharpTag
import com.repforge.app.ui.components.SwissHatchProgressBar
import com.repforge.app.ui.components.SwissPanel
import com.repforge.app.ui.components.TopBarSquareIconButton
import com.repforge.app.ui.components.brutalistShadow
import com.repforge.app.ui.state.MainUiState
import com.repforge.app.ui.theme.HairlineGray
import com.repforge.app.ui.theme.MidGray
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray

@Composable
fun MyPlanScreen(
    state: MainUiState,
    statusMessage: String?,
    onStartDay: (RoadPlanDay) -> Unit,
    onStartStreakRevival: () -> Unit,
    onStartVariationPractice: (String) -> Unit,
    onResumeRestored: () -> Unit,
    onDiscardRestored: () -> Unit,
    onOpenProfile: () -> Unit,
    onResetPath: () -> Unit,
    onClearStatus: () -> Unit
) {
    var showFormLibrary by remember { mutableStateOf(false) }
    var showPlanCard by remember { mutableStateOf(true) }
    var showFullPathModal by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showMuscleBreakdown by remember { mutableStateOf(true) }
    var readinessFeelOverride by remember { mutableStateOf<String?>(null) }

    val actionableDays = remember(state.planDays) { state.planDays.filter { !it.isRestDay } }
    val completedSteps = actionableDays.count { it.isCompleted }
    val totalSteps = actionableDays.size.coerceAtLeast(1)
    val planPct = ((completedSteps * 100f) / totalSteps).toInt().coerceIn(0, 100)
    val remainingXp = actionableDays.filter { !it.isCompleted }.sumOf { it.totalTarget + 25 }
    val todayDay = state.currentPlanDay
    val upcomingDays = remember(state.planDays, todayDay) {
        val startIdx = state.planDays.indexOfFirst { it.dayNumber == todayDay?.dayNumber }.coerceAtLeast(0)
        state.planDays.drop(startIdx).filter { !it.isRestDay || it.dayNumber == todayDay?.dayNumber }.take(4)
    }

    // Real recovery base from RecoveryEngine (48h volume), optionally previewed by check-in selector
    val baseScore = state.recovery.score
    val effectiveFeel = readinessFeelOverride ?: when {
        baseScore >= 85 -> "FRESH"
        baseScore >= 60 -> "MODERATE"
        else -> "SORE"
    }
    val effectiveScore = when (readinessFeelOverride) {
        null -> baseScore
        "FRESH" -> baseScore.coerceAtLeast(90)
        "MODERATE" -> 76
        "SORE" -> 48
        else -> baseScore
    }
    val effectiveStatus = when {
        effectiveScore >= 85 -> "FRESH"
        effectiveScore >= 60 -> "READY"
        else -> "RECOVER"
    }
    val suggestedIntensity = when (effectiveFeel) {
        "FRESH" -> "PR / MAX TEST"
        "MODERATE" -> "STRICT VOLUME"
        else -> "TECH / LIGHT"
    }
    val readinessNote = if (readinessFeelOverride == null) {
        state.recovery.message
    } else when (effectiveFeel) {
        "FRESH" -> "Central nervous system & chest fibers feel primed. Good window for strict volume or a Max Test."
        "MODERATE" -> "Mild residual fatigue noted. Stick to prescribed sets with a controlled 2-0-1-0 tempo and full rest."
        else -> "Elevated soreness noted. Practice light incline reps or take a recovery rest day."
    }
    val muscleRecovery = listOf(
        "CHEST" to (effectiveScore - 4).coerceIn(20, 100),
        "TRICEPS" to (effectiveScore - 6).coerceIn(20, 100),
        "FRONT DELTS" to (effectiveScore + 2).coerceIn(20, 100),
        "CORE BRACE" to (effectiveScore + 8).coerceIn(30, 100)
    )

    Column(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        MonoTopBar(
            title = "FORGE",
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
            if (statusMessage != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .brutalistShadow(2.dp)
                            .background(PureBlack)
                            .clickable { onClearStatus() }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            statusMessage.uppercase(),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = PureWhite
                        )
                    }
                }
            }

            if (state.streakRevival != null) {
                val rev = state.streakRevival
                item {
                    SharpCard(padding = 14.dp, backgroundColor = PureBlack, contentColor = PureWhite) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("STREAK REVIVAL ELIGIBLE", fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp, color = PureWhite)
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    "Complete ${rev.targetReps} push-ups today to rescue your ${rev.previousStreak}d streak.",
                                    fontSize = 11.sp,
                                    color = PureWhite.copy(alpha = 0.8f)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .background(PureWhite)
                                    .clickable { onStartStreakRevival() }
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Text("REVIVE", fontSize = 10.sp, fontWeight = FontWeight.Black, color = PureBlack, letterSpacing = 1.sp)
                            }
                        }
                    }
                }
            }

            if (state.restoredSession != null) {
                item {
                    SharpCard(padding = 14.dp, borderWidth = 2.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, tint = PureBlack)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("UNFINISHED SESSION SAVED", fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                Text(
                                    "${state.restoredSession.planTitle} • Set ${state.restoredSession.currentSetIndex + 1}/${state.restoredSession.sets.size}",
                                    fontSize = 11.sp,
                                    color = TextGray
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SharpPrimaryButton("Resume", onResumeRestored, Modifier.weight(1f), height = 42.dp)
                            SharpOutlinedButton("DISCARD", onDiscardRestored, height = 42.dp)
                        }
                    }
                }
            }

            if (state.shouldShowBackupReminder) {
                item {
                    SharpCard(padding = 12.dp, backgroundColor = SoftGrayBg, borderWidth = 1.5.dp, shadowOffset = 0.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("BACKUP REMINDER", fontSize = 10.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                Text(
                                    "Export a JSON backup in Athlete to protect your streak.",
                                    fontSize = 11.sp,
                                    color = TextGray
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            SharpOutlinedButton("OPEN", onOpenProfile, height = 36.dp)
                        }
                    }
                }
            }

            // 1. UPGRADED RECOVERY READINESS CARD
            item {
                SwissPanel {
                    // Header Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PureWhite)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.AutoMirrored.Rounded.ShowChart, contentDescription = null, tint = PureBlack, modifier = Modifier.size(16.dp))
                            Text("RECOVERY READINESS", fontSize = 10.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
                        }
                        SharpTag("$effectiveStatus • $effectiveScore%", inverted = true)
                    }
                    MonoDivider(thickness = 1.5.dp)

                    // Inverted Score + 3-Metric Swiss Telemetry Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .background(SoftGrayBg)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxHeight()
                                .background(PureBlack)
                                .padding(horizontal = 12.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "$effectiveScore%",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = PureWhite,
                                lineHeight = 30.sp
                            )
                            Text(
                                "READINESS",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                color = PureWhite.copy(alpha = 0.72f)
                            )
                        }
                        Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                        Column(
                            modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = 10.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("48H LOAD", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = TextGray, letterSpacing = 0.7.sp)
                            Text("${state.recovery.volumeLast48h} REPS", fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Text(
                                state.recovery.status,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextGray
                            )
                        }
                        Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                        Column(
                            modifier = Modifier.weight(1f).fillMaxHeight().padding(horizontal = 10.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("SUGGESTED", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = TextGray, letterSpacing = 0.7.sp)
                            Text(suggestedIntensity, fontSize = 10.5.sp, fontWeight = FontWeight.Black, lineHeight = 13.sp)
                        }
                    }
                    MonoDivider(thickness = 1.5.dp)

                    // Check-in Selector + Coaching Note + Collapsible Muscle Matrix
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("HOW DO YOU FEEL?", fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp, color = TextGray)
                            Row(modifier = Modifier.border(1.dp, PureBlack)) {
                                listOf("FRESH", "MODERATE", "SORE").forEachIndexed { idx, lvl ->
                                    if (idx > 0) Box(Modifier.width(1.dp).height(24.dp).background(PureBlack))
                                    val sel = effectiveFeel == lvl
                                    Box(
                                        modifier = Modifier
                                            .height(24.dp)
                                            .background(if (sel) PureBlack else PureWhite)
                                            .clickable {
                                                readinessFeelOverride = if (readinessFeelOverride == lvl) null else lvl
                                            }
                                            .padding(horizontal = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(lvl, fontSize = 8.sp, fontWeight = FontWeight.Black, color = if (sel) PureWhite else PureBlack)
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .padding(vertical = 2.dp)
                        ) {
                            Box(Modifier.width(2.dp).fillMaxHeight().background(PureBlack))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                readinessNote,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                color = PureBlack
                            )
                        }

                        MonoDivider(thickness = 1.dp, color = HairlineGray)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showMuscleBreakdown = !showMuscleBreakdown }
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("MUSCLE RECOVERY ESTIMATE", fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (showMuscleBreakdown) "HIDE" else "SHOW",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    textDecoration = TextDecoration.Underline
                                )
                                Icon(
                                    if (showMuscleBreakdown) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        AnimatedVisibility(visible = showMuscleBreakdown) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                muscleRecovery.chunked(2).forEach { pair ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        pair.forEach { (name, pct) ->
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(name, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                                                    Text("$pct%", fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                                                }
                                                SwissHatchProgressBar(progress = pct / 100f, height = 7.dp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. UPGRADED FORM LIBRARY CARD
            item {
                SwissPanel(modifier = Modifier.clickable { showFormLibrary = true }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(SoftGrayBg)
                                    .border(1.5.dp, PureBlack),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = PureBlack, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text("FORM LIBRARY", fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.3.sp)
                                Text(
                                    "4 phases • 4 faults • 8 variations",
                                    fontSize = 11.sp,
                                    color = TextGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(PureBlack)
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text("OPEN GUIDE →", fontSize = 8.5.sp, fontWeight = FontWeight.Black, letterSpacing = 0.9.sp, color = PureWhite)
                        }
                    }
                    MonoDivider(thickness = 1.5.dp)
                    Row(modifier = Modifier.fillMaxWidth().height(28.dp).background(SoftGrayBg)) {
                        listOf("45° ELBOWS", "2-0-1-0 TEMPO", "4 FAULTS", "8 VARIATIONS").forEachIndexed { idx, tag ->
                            if (idx > 0) Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                            Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                                Text(
                                    tag,
                                    fontSize = 7.8.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.4.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 3. FORGE PLAN COLLAPSIBLE OVERVIEW CARD
            item {
                SwissPanel {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showPlanCard = !showPlanCard }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier.size(36.dp).border(1.5.dp, PureBlack),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = PureBlack, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text("FORGE PLAN", fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.3.sp)
                                Text(
                                    "$planPct% • Lv ${state.userLevel} • ${state.prefs.totalXp} XP",
                                    fontSize = 11.sp,
                                    color = TextGray
                                )
                            }
                        }
                        Text(
                            if (showPlanCard) "SHOW LESS" else "SHOW MORE",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            textDecoration = TextDecoration.Underline
                        )
                    }

                    AnimatedVisibility(visible = showPlanCard) {
                        Column {
                            MonoDivider(thickness = 1.5.dp)
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SharpTag("GOAL", inverted = true)
                                    SharpTag("$planPct%", inverted = false)
                                }
                                Text("100 PUSH-UPS", style = MaterialTheme.typography.headlineLarge)

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(1.5.dp, PureBlack)
                                            .padding(12.dp)
                                    ) {
                                        Text("$completedSteps/$totalSteps", fontSize = 20.sp, fontWeight = FontWeight.Black)
                                        Text("STEPS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextGray, letterSpacing = 1.sp)
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(1.5.dp, PureBlack)
                                            .padding(12.dp)
                                    ) {
                                        Text("+${state.prefs.totalXp}", fontSize = 20.sp, fontWeight = FontWeight.Black)
                                        Text("XP EARNED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextGray, letterSpacing = 1.sp)
                                    }
                                }

                                // Mini Path Preview
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("YOUR PATH", fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
                                    SharpTag("+$remainingXp XP", inverted = false)
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SoftGrayBg)
                                        .border(1.5.dp, PureBlack)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    upcomingDays.forEachIndexed { idx, day ->
                                        val isToday = day.dayNumber == todayDay?.dayNumber
                                        val alignRight = idx % 2 == 1
                                        val popScale = remember(isToday) { Animatable(if (isToday) 0.8f else 1f) }
                                        LaunchedEffect(isToday) {
                                            if (isToday) {
                                                popScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                            }
                                        }
                                        val node: @Composable () -> Unit = {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .scale(popScale.value)
                                                    .clip(CircleShape)
                                                    .background(if (isToday) PureBlack else PureWhite)
                                                    .border(2.dp, PureBlack, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isToday) PushupBrandEmblem(modifier = Modifier.size(24.dp), color = PureWhite)
                                                else Icon(Icons.Rounded.Lock, contentDescription = null, tint = MidGray, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        val stepCard: @Composable () -> Unit = {
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .then(if (isToday) Modifier.brutalistShadow(2.dp) else Modifier)
                                                    .background(if (isToday) PureWhite else PureWhite.copy(alpha = 0.85f))
                                                    .border(1.5.dp, if (isToday) PureBlack else HairlineGray)
                                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                            ) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(
                                                        if (isToday) "TODAY" else "DAY ${day.dayNumber}",
                                                        fontSize = 8.5.sp,
                                                        fontWeight = FontWeight.Black,
                                                        letterSpacing = 1.sp,
                                                        color = if (isToday) PureBlack else TextGray
                                                    )
                                                    Text(
                                                        if (day.isRestDay) "0 XP" else "+${day.totalTarget + 25} XP",
                                                        fontSize = 8.5.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = if (isToday) PureBlack else TextGray
                                                    )
                                                }
                                                Text(
                                                    when {
                                                        day.isRestDay -> "REST • Recovery"
                                                        day.isMaxTest -> "MAX TEST • ${day.totalTarget} reps"
                                                        else -> "TRAINING • ${day.totalTarget} reps"
                                                    },
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = if (isToday) PureBlack else TextGray
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = isToday || day.isCompleted) { onStartDay(day) },
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            if (alignRight) {
                                                stepCard(); node()
                                            } else {
                                                node(); stepCard()
                                            }
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .border(2.dp, PureBlack)
                                        .background(PureWhite)
                                        .clickable { showFullPathModal = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "VIEW FULL PATH →",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.6.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. TODAY TRAINING CARD
            if (todayDay != null) {
                item {
                    SharpCard(padding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SharpTag("TODAY • DAY ${todayDay.dayNumber}", inverted = true)
                            SharpTag(if (todayDay.isRestDay) "RECOVERY" else "+${todayDay.totalTarget + 25} XP", inverted = false)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            when {
                                todayDay.isRestDay -> "REST DAY"
                                todayDay.isMaxTest -> "MAX TEST"
                                else -> "TRAINING"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.3.sp,
                            color = TextGray
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                if (todayDay.isRestDay) "0" else "${todayDay.totalTarget}",
                                style = MaterialTheme.typography.displayMedium
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (todayDay.isRestDay) "recovery" else "reps",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextGray,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        if (todayDay.targetSets.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .border(1.5.dp, PureBlack)
                                    .background(SoftGrayBg)
                            ) {
                                todayDay.targetSets.forEachIndexed { idx, target ->
                                    if (idx > 0) Box(Modifier.width(1.5.dp).fillMaxHeight().background(PureBlack))
                                    Column(
                                        modifier = Modifier.weight(1f).padding(10.dp)
                                    ) {
                                        Text("$target", fontSize = 20.sp, fontWeight = FontWeight.Black)
                                        Text("SET ${idx + 1}", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = TextGray)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        SharpPrimaryButton(
                            text = if (todayDay.isRestDay) "DO BONUS SET" else "DO IT",
                            onClick = { onStartDay(todayDay) },
                            height = 48.dp
                        )
                    }
                }
            }

            // Reset Path link
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showResetConfirm = true }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Reset path",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline,
                        color = TextGray
                    )
                }
            }
        }
    }

    if (showFormLibrary) {
        FormLibraryModal(
            proximityCooldownMs = state.prefs.proximityCooldownMs,
            onClose = { showFormLibrary = false },
            onPracticeVariation = onStartVariationPractice
        )
    }

    if (showFullPathModal) {
        FullPathModal(
            state = state,
            onClose = { showFullPathModal = false },
            onStartDay = onStartDay
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = PureWhite,
            title = { Text("RESET PATH?", style = MaterialTheme.typography.titleLarge) },
            text = { Text("This resets your plan back to Day 1 without deleting past workout history.", color = TextGray) },
            confirmButton = {
                TextButton(onClick = { showResetConfirm = false; onResetPath() }) {
                    Text("RESET", color = PureBlack, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("CANCEL", color = TextGray) }
            }
        )
    }
}
