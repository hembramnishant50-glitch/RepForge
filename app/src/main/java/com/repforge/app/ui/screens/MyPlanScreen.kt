package com.repforge.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.repforge.app.domain.engine.RoadPlanDay
import com.repforge.app.domain.model.ExerciseCatalog
import com.repforge.app.ui.components.CollapsibleSectionHeader
import com.repforge.app.ui.components.MonoDivider
import com.repforge.app.ui.components.MonoTopBar
import com.repforge.app.ui.components.PushUpAnimationView
import com.repforge.app.ui.components.PushUpIconBox
import com.repforge.app.ui.components.SharpCard
import com.repforge.app.ui.components.SharpOutlinedButton
import com.repforge.app.ui.components.SharpPrimaryButton
import com.repforge.app.ui.components.SharpProgressBar
import com.repforge.app.ui.components.SharpTag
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
    onResumeRestored: () -> Unit,
    onDiscardRestored: () -> Unit,
    onOpenProfile: () -> Unit,
    onAdjustPlan: (String) -> Unit,
    onResetPath: () -> Unit,
    onClearStatus: () -> Unit
) {
    var showFormLibrary by remember { mutableStateOf(false) }
    var showPlanCard by remember { mutableStateOf(true) }
    var showFullPathDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var coachReply by remember {
        mutableStateOf("I'm your offline push-up coach. Tweak difficulty or tap a question below.")
    }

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

    Column(modifier = Modifier.fillMaxSize().background(PureWhite)) {
        MonoTopBar(
            title = "MY PLAN",
            trailing = {
                IconButton(onClick = onOpenProfile, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Person, contentDescription = "Profile", tint = PureBlack)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (statusMessage != null) {
                item {
                    SharpCard(
                        padding = 12.dp,
                        backgroundColor = SoftGrayBg,
                        modifier = Modifier.clickable { onClearStatus() }
                    ) {
                        Text(statusMessage, style = MaterialTheme.typography.bodyMedium)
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
                                Text("STREAK REVIVAL ELIGIBLE", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                                Text(
                                    "Complete ${rev.targetReps} push-ups today to rescue your ${rev.previousStreak}d streak.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureWhite.copy(alpha = 0.8f)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .background(PureWhite)
                                    .clickable { onStartStreakRevival() }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text("REVIVE", style = MaterialTheme.typography.labelLarge, color = PureBlack)
                            }
                        }
                    }
                }
            }

            // Local 48h Fatigue / Recovery Readiness Bar
            item {
                val r = state.recovery
                SharpCard(padding = 12.dp, backgroundColor = SoftGrayBg, borderColor = HairlineGray) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("RECOVERY READINESS", style = MaterialTheme.typography.labelSmall, color = TextGray)
                        SharpTag("${r.status} • ${r.score}%", inverted = r.status == "FRESH")
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    SharpProgressBar(progress = r.score / 100f, height = 5.dp)
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(r.message, style = MaterialTheme.typography.bodyMedium, color = TextGray)
                }
            }

            if (state.shouldShowBackupReminder) {
                item {
                    SharpCard(padding = 12.dp, backgroundColor = SoftGrayBg) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("BACKUP REMINDER", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "Export a JSON backup in Profile to protect your streak.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextGray
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            SharpOutlinedButton("OPEN", onOpenProfile, height = 38.dp)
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
                                Text("UNFINISHED SESSION SAVED", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "${state.restoredSession.planTitle} • Set ${state.restoredSession.currentSetIndex + 1}/${state.restoredSession.sets.size}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextGray
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SharpPrimaryButton("Resume", onResumeRestored, Modifier.weight(1f), height = 44.dp)
                            SharpOutlinedButton("DISCARD", onDiscardRestored, height = 44.dp)
                        }
                    }
                }
            }

            // Collapsible FORM LIBRARY
            item {
                CollapsibleSectionHeader(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    title = "FORM LIBRARY",
                    subtitle = "Strict push-up form guide",
                    expanded = showFormLibrary,
                    onToggle = { showFormLibrary = !showFormLibrary }
                )
                AnimatedVisibility(visible = showFormLibrary) {
                    Column(
                        modifier = Modifier.padding(top = 6.dp, bottom = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExerciseCatalog.all.forEach { ex ->
                            SharpCard(padding = 14.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    PushUpAnimationView(
                                        exerciseId = ex.id,
                                        modifier = Modifier
                                            .size(84.dp)
                                            .border(1.dp, HairlineGray)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ex.name.uppercase(), style = MaterialTheme.typography.titleMedium)
                                        Text(ex.description, style = MaterialTheme.typography.bodyMedium, color = TextGray)
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                MonoDivider()
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("KEY STEPS", style = MaterialTheme.typography.labelSmall)
                                ex.steps.forEachIndexed { idx, s ->
                                    Text("${idx + 1}. $s", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("AVOID", style = MaterialTheme.typography.labelSmall)
                                ex.commonMistakes.forEach { m ->
                                    Text("• $m", style = MaterialTheme.typography.bodyMedium, color = TextGray)
                                }
                            }
                        }
                    }
                }
            }

            item { MonoDivider() }

            // Collapsible MY PLAN Header
            item {
                CollapsibleSectionHeader(
                    icon = Icons.Rounded.EmojiEvents,
                    title = "MY PLAN",
                    subtitle = "$planPct% • Lv ${state.userLevel} • ${state.prefs.totalXp} XP",
                    expanded = showPlanCard,
                    onToggle = { showPlanCard = !showPlanCard }
                )
            }

            // Main GOAL: 100 PUSH-UPS Box + YOUR PATH Zig-Zag
            if (showPlanCard) {
                item {
                    SharpCard(padding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SharpTag("GOAL")
                            SharpTag("$planPct%")
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("100 PUSH-UPS", style = MaterialTheme.typography.headlineLarge)
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SharpCard(modifier = Modifier.weight(1f), padding = 12.dp) {
                                Text("$completedSteps/$totalSteps", style = MaterialTheme.typography.headlineMedium)
                                Text("STEPS", style = MaterialTheme.typography.labelSmall, color = TextGray)
                            }
                            SharpCard(modifier = Modifier.weight(1f), padding = 12.dp) {
                                Text("+${state.prefs.totalXp}", style = MaterialTheme.typography.headlineMedium)
                                Text("XP EARNED", style = MaterialTheme.typography.labelSmall, color = TextGray)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        SharpProgressBar(progress = planPct / 100f, height = 5.dp, bordered = true)
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("YOUR PATH", style = MaterialTheme.typography.labelLarge, color = TextGray)
                            SharpTag("+${remainingXp} XP", inverted = false)
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        // Zig-zag dashed path box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.2.dp, PureBlack)
                                .padding(horizontal = 14.dp, vertical = 18.dp)
                        ) {
                            PathZigZagView(
                                days = upcomingDays,
                                onStartDay = onStartDay
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .border(1.2.dp, PureBlack)
                                .clickable { showFullPathDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("VIEW FULL PATH", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // TODAY Action Card (exact reference match!)
            if (todayDay != null) {
                item {
                    SharpCard(padding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SharpTag("TODAY")
                            SharpTag(
                                if (todayDay.isRestDay) "RECOVERY" else "+${todayDay.totalTarget + 25} XP",
                                inverted = false
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (todayDay.isRestDay) "Rest Day"
                            else if (todayDay.isMaxTest) "Max Test"
                            else "Training",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (todayDay.isRestDay) "0" else "${todayDay.totalTarget}",
                                style = MaterialTheme.typography.displayMedium
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (todayDay.isRestDay) "recovery" else "reps",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextGray,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }

                        if (todayDay.targetSets.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                todayDay.targetSets.forEachIndexed { idx, target ->
                                    SharpCard(
                                        modifier = Modifier.weight(1f),
                                        padding = 10.dp
                                    ) {
                                        Text("$target", style = MaterialTheme.typography.headlineMedium)
                                        Text("Set ${idx + 1}", style = MaterialTheme.typography.labelSmall, color = TextGray)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        SharpPrimaryButton(
                            text = if (todayDay.isRestDay) "Do Bonus Set" else "DO IT",
                            onClick = { onStartDay(todayDay) },
                            height = 54.dp
                        )
                    }
                }
            }

            // Offline Path Coach Card (zero internet!)
            item {
                SharpCard(padding = 16.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(PureBlack))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Path coach", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.width(8.dp))
                        SharpTag("OFFLINE", inverted = false)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Adjust difficulty using your stats, recent sets, and current max.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SharpOutlinedButton("Easier", {
                            onAdjustPlan("easier")
                            coachReply = "Eased your remaining sessions by 15% so you can lock in strict form."
                        }, Modifier.weight(1f), height = 42.dp)
                        SharpOutlinedButton("Rebalance", {
                            onAdjustPlan("rebalance")
                            coachReply = "Rebalanced your remaining plan to match your ${state.prefs.maxPushUps}-rep max."
                        }, Modifier.weight(1.2f), height = 42.dp)
                        SharpOutlinedButton("Harder", {
                            onAdjustPlan("harder")
                            coachReply = "Scaled remaining sets up 12% to push your ceiling faster."
                        }, Modifier.weight(1f), height = 42.dp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SoftGrayBg)
                            .border(1.dp, PureBlack)
                            .padding(12.dp)
                    ) {
                        Text(coachReply, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SharpOutlinedButton("Today?", {
                            val d = state.currentPlanDay
                            coachReply = if (d == null) "Tap the black + button for a quick set."
                            else if (d.isRestDay) "Today is a rest day. Rest keeps your streak alive!"
                            else "Today: Day ${d.dayNumber} — ${d.targetSets.joinToString(" / ")} reps (${d.totalTarget} total) with ${d.restSeconds}s rest."
                        }, Modifier.weight(1f), height = 38.dp)
                        SharpOutlinedButton("Form?", {
                            coachReply = "Keep elbows ~45° from your torso, squeeze glutes, and lower chest all the way down."
                        }, Modifier.weight(1f), height = 38.dp)
                        SharpOutlinedButton("Recovery?", {
                            coachReply = "Rest days are built into your weekly path. Two misses auto-ease load by 15%."
                        }, Modifier.weight(1.1f), height = 38.dp)
                    }
                }
            }

            // Reset Path link
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showResetConfirm = true }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Reset path",
                        style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.Underline),
                        color = TextGray
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showFullPathDialog) {
        Dialog(onDismissRequest = { showFullPathDialog = false }) {
            SharpCard(padding = 16.dp, borderWidth = 2.dp) {
                Text("FULL 42-DAY PATH", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .height(420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    state.planDays.forEach { d ->
                        val isCurrent = state.currentPlanDay?.dayNumber == d.dayNumber
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (d.isCompleted) PureBlack else if (isCurrent) SoftGrayBg else PureWhite)
                                .border(1.dp, if (isCurrent || d.isCompleted) PureBlack else HairlineGray)
                                .clickable {
                                    showFullPathDialog = false
                                    onStartDay(d)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "DAY ${d.dayNumber} • W${d.weekNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (d.isCompleted) PureWhite else PureBlack
                            )
                            Text(
                                when {
                                    d.isCompleted -> "DONE (${d.achievedTotal})"
                                    d.isMaxTest -> "MAX TEST"
                                    d.isRestDay -> "REST"
                                    else -> "${d.totalTarget} reps"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (d.isCompleted) PureWhite else if (d.isRestDay) TextGray else PureBlack
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                SharpPrimaryButton("CLOSE", { showFullPathDialog = false }, height = 46.dp)
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = PureWhite,
            title = { Text("RESET PATH?", style = MaterialTheme.typography.titleLarge) },
            text = { Text("This resets your 42-day path back to Day 1 without deleting past workout history.", color = TextGray) },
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

@Composable
private fun PathZigZagView(
    days: List<RoadPlanDay>,
    onStartDay: (RoadPlanDay) -> Unit
) {
    // Live PathMeasure dashed-line draw & node unlock pop sequence
    val pathDraw = remember(days.firstOrNull()?.dayNumber) { Animatable(0f) }
    LaunchedEffect(days.firstOrNull()?.dayNumber) {
        pathDraw.snapTo(0f)
        pathDraw.animateTo(1f, tween(durationMillis = 680, easing = FastOutSlowInEasing))
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        days.forEachIndexed { idx, day ->
            val isActive = idx == 0
            val nodeLeft = idx % 2 == 0

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = isActive || day.isCompleted) { onStartDay(day) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (nodeLeft) Arrangement.Start else Arrangement.End
            ) {
                if (nodeLeft) {
                    PathNodeCircle(isActive = isActive, exerciseId = day.primaryExerciseId)
                    Spacer(modifier = Modifier.width(12.dp))
                    PathStepBox(day = day, isActive = isActive)
                } else {
                    PathStepBox(day = day, isActive = isActive)
                    Spacer(modifier = Modifier.width(12.dp))
                    PathNodeCircle(isActive = isActive, exerciseId = day.primaryExerciseId)
                }
            }

            if (idx < days.lastIndex) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                ) {
                    val startX = if (nodeLeft) size.width * 0.14f else size.width * 0.86f
                    val endX = if (nodeLeft) size.width * 0.86f else size.width * 0.14f
                    val fullPath = Path().apply {
                        moveTo(startX, 0f)
                        cubicTo(startX, size.height * 0.6f, endX, size.height * 0.4f, endX, size.height)
                    }
                    val pm = PathMeasure()
                    pm.setPath(fullPath, false)
                    val seg = Path()
                    val frac = if (isActive) pathDraw.value else 1f
                    pm.getSegment(0f, pm.length * frac, seg, true)
                    drawPath(
                        path = seg,
                        color = if (isActive) PureBlack else HairlineGray,
                        style = Stroke(
                            width = 4f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f))
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun PathNodeCircle(isActive: Boolean, exerciseId: String) {
    val popScale = remember(isActive) { Animatable(if (isActive) 0.72f else 1f) }
    LaunchedEffect(isActive) {
        if (isActive) {
            popScale.snapTo(0.72f)
            popScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
    }
    if (isActive) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .scale(popScale.value)
                .clip(CircleShape)
                .border(2.dp, PureBlack, CircleShape)
                .padding(5.dp)
                .clip(CircleShape)
                .background(PureBlack),
            contentAlignment = Alignment.Center
        ) {
            PushUpIconBox(exerciseId = exerciseId, size = 44.dp, inverted = true, bordered = false)
        }
    } else {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .border(1.5.dp, HairlineGray, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = MidGray, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun PathStepBox(day: RoadPlanDay, isActive: Boolean) {
    Column(
        modifier = Modifier
            .width(124.dp)
            .background(if (isActive) PureWhite else SoftGrayBg)
            .border(1.2.dp, if (isActive) PureBlack else HairlineGray)
    ) {
        if (isActive) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureBlack)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text("TODAY", style = MaterialTheme.typography.labelSmall, color = PureWhite)
            }
        }
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = if (day.isMaxTest) "MAX TEST" else if (day.isRestDay) "REST" else "TRAINING",
                style = MaterialTheme.typography.labelSmall,
                color = if (isActive) PureBlack else MidGray
            )
            Text(
                text = if (day.isRestDay) "Recovery" else "${day.totalTarget} reps",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = if (isActive) PureBlack else TextGray
            )
            Text(
                text = if (day.isRestDay) "0 XP" else "+${day.totalTarget + 25} XP",
                style = MaterialTheme.typography.labelSmall,
                color = TextGray
            )
        }
    }
}
