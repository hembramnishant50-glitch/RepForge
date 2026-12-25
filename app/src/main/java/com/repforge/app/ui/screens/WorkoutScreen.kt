package com.repforge.app.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repforge.app.domain.engine.RepCounter
import com.repforge.app.domain.model.ActiveWorkoutPlan
import com.repforge.app.domain.model.CompletedSetSnapshot
import com.repforge.app.domain.model.ExerciseCatalog
import com.repforge.app.domain.model.InProgressSession
import com.repforge.app.domain.model.WorkoutMode
import com.repforge.app.domain.model.WorkoutSummary
import com.repforge.app.sensor.FeedbackHelper
import com.repforge.app.sensor.OfflineVoiceCoach
import com.repforge.app.sensor.ProximityRepSensor
import com.repforge.app.ui.components.MonoDivider
import com.repforge.app.ui.components.PushUpAnimationView
import com.repforge.app.ui.components.SharpCard
import com.repforge.app.ui.components.SharpOutlinedButton
import com.repforge.app.ui.components.SharpPrimaryButton
import com.repforge.app.ui.components.SharpProgressBar
import com.repforge.app.ui.components.SharpTag
import com.repforge.app.ui.components.formatDuration
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.SoftGrayBg
import com.repforge.app.ui.theme.TextGray
import kotlinx.coroutines.delay

@Composable
fun WorkoutScreen(
    plan: ActiveWorkoutPlan,
    restored: InProgressSession?,
    summary: WorkoutSummary?,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    voiceCoachDefault: Boolean = false,
    tempoPacerDefault: Boolean = false,
    proximityDefaultEnabled: Boolean,
    proximityCooldownMs: Long = 550L,
    proximityDwellMs: Long = 120L,
    feedbackHelper: FeedbackHelper,
    voiceCoach: OfflineVoiceCoach? = null,
    onPersistProgress: (InProgressSession?) -> Unit,
    onFinishWorkout: (Long, Int, List<CompletedSetSnapshot>) -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current

    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    if (summary != null) {
        MonoWorkoutSummary(summary = summary, onDone = onExit)
        return
    }

    val startedAtMillis = remember { restored?.startedAtMillis ?: System.currentTimeMillis() }
    val repCounter = remember { RepCounter(initialCount = restored?.currentSetCount ?: 0) }
    var currentSetIndex by remember { mutableIntStateOf(restored?.currentSetIndex ?: 0) }
    var currentCount by remember { mutableIntStateOf(restored?.currentSetCount ?: 0) }
    var elapsedSeconds by remember { mutableIntStateOf(restored?.elapsedSeconds ?: 0) }
    var setStartElapsed by remember { mutableIntStateOf(restored?.elapsedSeconds ?: 0) }
    var restRemaining by remember { mutableIntStateOf(restored?.restRemainingSeconds ?: 0) }
    var isResting by remember { mutableStateOf(restored?.isResting ?: false) }
    var isPaused by remember { mutableStateOf(restored?.isPaused ?: false) }
    var proximityEnabled by remember { mutableStateOf(proximityDefaultEnabled) }
    var voiceEnabled by remember { mutableStateOf(voiceCoachDefault) }
    var tempoEnabled by remember { mutableStateOf(tempoPacerDefault) }
    var tempoPhaseText by remember { mutableStateOf("DOWN • 2S") }
    var tempoProgress by remember { mutableStateOf(0f) }
    var sensorNear by remember { mutableStateOf(false) }
    var showFinishEarlyDialog by remember { mutableStateOf(false) }
    var tapPulse by remember { mutableLongStateOf(0L) }
    val completedSets = remember {
        mutableStateListOf<CompletedSetSnapshot>().apply {
            restored?.completedSets?.let { addAll(it) }
        }
    }

    val safeSetIdx = currentSetIndex.coerceIn(0, (plan.sets.size - 1).coerceAtLeast(0))
    val currentPlannedSet = plan.sets[safeSetIdx]
    val exercise = ExerciseCatalog.getById(currentPlannedSet.exerciseId)

    fun persistNow() {
        onPersistProgress(
            InProgressSession(
                planTitle = plan.title,
                planSubtitle = plan.subtitle,
                mode = plan.mode,
                planDayNumber = plan.planDayNumber,
                challengeId = plan.challengeId,
                challengeDayNumber = plan.challengeDayNumber,
                isMaxTest = plan.isMaxTest,
                ghostTargetReps = plan.ghostTargetReps,
                ghostTargetSeconds = plan.ghostTargetSeconds,
                sets = plan.sets,
                currentSetIndex = currentSetIndex,
                currentSetCount = currentCount,
                elapsedSeconds = elapsedSeconds,
                restRemainingSeconds = restRemaining,
                isResting = isResting,
                isPaused = isPaused,
                completedSets = completedSets.toList(),
                startedAtMillis = startedAtMillis
            )
        )
    }

    fun recordSingleRep() {
        if (isPaused || isResting) return
        if (repCounter.tap()) {
            currentCount = repCounter.count
            tapPulse += 1
            feedbackHelper.repTick(hapticsEnabled, soundEnabled)
            if (voiceEnabled) voiceCoach?.announceRep(currentCount, currentPlannedSet.target)
            persistNow()
        }
    }

    fun undoLastRep() {
        if (isResting) return
        if (repCounter.undo()) {
            currentCount = repCounter.count
            feedbackHelper.undoTick(hapticsEnabled)
            persistNow()
        }
    }

    fun finalizeWorkout(includeCurrentPartial: Boolean) {
        val list = completedSets.toMutableList()
        if (includeCurrentPartial && currentCount > 0 && currentSetIndex < plan.sets.size) {
            list.add(
                CompletedSetSnapshot(
                    setIndex = currentSetIndex,
                    exerciseId = currentPlannedSet.exerciseId,
                    target = currentPlannedSet.target,
                    completed = currentCount,
                    durationSeconds = (elapsedSeconds - setStartElapsed).coerceAtLeast(1)
                )
            )
        }
        onFinishWorkout(startedAtMillis, elapsedSeconds.coerceAtLeast(1), list)
    }

    fun completeCurrentSet() {
        completedSets.add(
            CompletedSetSnapshot(
                setIndex = currentSetIndex,
                exerciseId = currentPlannedSet.exerciseId,
                target = currentPlannedSet.target,
                completed = currentCount,
                durationSeconds = (elapsedSeconds - setStartElapsed).coerceAtLeast(1)
            )
        )
        feedbackHelper.setComplete(hapticsEnabled, soundEnabled)
        if (currentSetIndex + 1 >= plan.sets.size) {
            val totalLogged = completedSets.sumOf { it.completed }
            if (totalLogged <= 0) {
                onPersistProgress(null)
                onExit()
            } else {
                onFinishWorkout(startedAtMillis, elapsedSeconds.coerceAtLeast(1), completedSets.toList())
            }
        } else {
            currentSetIndex += 1
            repCounter.reset()
            currentCount = 0
            setStartElapsed = elapsedSeconds
            restRemaining = currentPlannedSet.restSeconds.coerceAtLeast(10)
            isResting = true
            persistNow()
        }
    }

    val proximitySensor = remember(context, proximityCooldownMs, proximityDwellMs) {
        ProximityRepSensor(
            context = context,
            cooldownMs = proximityCooldownMs,
            minNearDurationMs = proximityDwellMs,
            onRepDetected = { recordSingleRep() },
            onNearChanged = { sensorNear = it }
        )
    }

    DisposableEffect(proximityEnabled, isResting, isPaused) {
        if (proximityEnabled && !isResting && !isPaused && proximitySensor.isAvailable) {
            proximitySensor.start()
        } else {
            proximitySensor.stop()
        }
        onDispose { proximitySensor.stop() }
    }

    LaunchedEffect(isPaused, isResting) {
        while (!isPaused) {
            delay(1000)
            elapsedSeconds += 1
            if (isResting) {
                restRemaining -= 1
                if (voiceEnabled && restRemaining in 1..3) {
                    voiceCoach?.announceCountdown(restRemaining)
                }
                if (restRemaining <= 0) {
                    isResting = false
                    restRemaining = 0
                    feedbackHelper.setComplete(hapticsEnabled, soundEnabled)
                    if (voiceEnabled) voiceCoach?.announceCountdown(0)
                    persistNow()
                }
            }
        }
    }

    // Optional Tempo / Cadence Pacer: 2s DOWN -> 1s UP
    LaunchedEffect(tempoEnabled, isPaused, isResting) {
        if (!tempoEnabled || isPaused || isResting) {
            tempoProgress = 0f
            return@LaunchedEffect
        }
        val stepMs = 100L
        while (tempoEnabled && !isPaused && !isResting) {
            tempoPhaseText = "DOWN • 2S"
            for (i in 1..20) {
                tempoProgress = i / 20f
                delay(stepMs)
            }
            tempoPhaseText = "UP • 1S"
            for (i in 10 downTo 0) {
                tempoProgress = i / 10f
                delay(stepMs)
            }
        }
    }

    var scaleUp by remember { mutableStateOf(false) }
    LaunchedEffect(tapPulse) {
        if (tapPulse > 0) {
            scaleUp = true
            delay(80)
            scaleUp = false
        }
    }
    val numScale by animateFloatAsState(if (scaleUp) 1.08f else 1f, tween(80), label = "repScale")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .systemBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { showFinishEarlyDialog = true }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Finish Early", tint = PureBlack)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(plan.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    "SET ${currentSetIndex + 1} OF ${plan.sets.size} • ${formatDuration(elapsedSeconds)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextGray
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .border(1.2.dp, PureBlack)
                    .clickable { isPaused = !isPaused; persistNow() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = if (isPaused) "Resume" else "Pause",
                    tint = PureBlack
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        SharpProgressBar(progress = currentSetIndex.toFloat() / plan.sets.size.coerceAtLeast(1), height = 4.dp)

        // Ghost pace bar
        if (plan.mode == WorkoutMode.GHOST_MODE && plan.ghostTargetReps > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            val ghostPace = if (plan.ghostTargetSeconds > 0) {
                ((elapsedSeconds.toFloat() / plan.ghostTargetSeconds) * plan.ghostTargetReps)
                    .toInt().coerceIn(0, plan.ghostTargetReps)
            } else plan.ghostTargetReps
            SharpCard(padding = 10.dp, backgroundColor = SoftGrayBg) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("GHOST PACE: $ghostPace / ${plan.ghostTargetReps}", style = MaterialTheme.typography.labelMedium)
                    SharpTag(if (currentCount >= ghostPace) "AHEAD" else "BEHIND", inverted = currentCount >= ghostPace)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AnimatedContent(targetState = isResting, modifier = Modifier.weight(1f), label = "restOrWork") { resting ->
            if (resting) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    SharpTag("REST & RECOVER")
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = formatDuration(restRemaining),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 80.sp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "NEXT: SET ${currentSetIndex + 1} • ${currentPlannedSet.target} PUSH-UPS",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextGray
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    PushUpAnimationView(
                        exerciseId = exercise.id,
                        modifier = Modifier.size(124.dp)
                    )
                    // Edit last set right on the Rest screen
                    if (completedSets.isNotEmpty()) {
                        val lastIdx = completedSets.lastIndex
                        val lastSet = completedSets[lastIdx]
                        Spacer(modifier = Modifier.height(14.dp))
                        SharpCard(padding = 12.dp, backgroundColor = SoftGrayBg) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("LAST SET (SET ${lastIdx + 1})", style = MaterialTheme.typography.labelSmall, color = TextGray)
                                    Text("${lastSet.completed} / ${lastSet.target} reps", style = MaterialTheme.typography.titleMedium)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SharpOutlinedButton("-1", {
                                        if (lastSet.completed > 0) {
                                            completedSets[lastIdx] = lastSet.copy(completed = lastSet.completed - 1)
                                            persistNow()
                                        }
                                    }, height = 38.dp)
                                    SharpOutlinedButton("+1", {
                                        completedSets[lastIdx] = lastSet.copy(completed = lastSet.completed + 1)
                                        persistNow()
                                    }, height = 38.dp)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SharpOutlinedButton("+15 SEC", { restRemaining += 15; persistNow() }, Modifier.weight(1f), height = 52.dp)
                        SharpPrimaryButton("SKIP REST", { isResting = false; restRemaining = 0; persistNow() }, Modifier.weight(1f), height = 52.dp)
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Compact form animation + proximity toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .border(1.2.dp, PureBlack),
                            contentAlignment = Alignment.Center
                        ) {
                            PushUpAnimationView(exerciseId = exercise.id, modifier = Modifier.size(66.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exercise.name.uppercase(), style = MaterialTheme.typography.titleMedium)
                            Text(
                                "TARGET: ${currentPlannedSet.target} REPS",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextGray
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier
                                        .background(if (proximityEnabled && proximitySensor.isAvailable) PureBlack else PureWhite)
                                        .border(1.dp, PureBlack)
                                        .clickable { proximityEnabled = !proximityEnabled }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.Sensors,
                                        contentDescription = null,
                                        tint = if (proximityEnabled && proximitySensor.isAvailable) PureWhite else PureBlack,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = when {
                                            !proximitySensor.isAvailable -> "TAP ONLY"
                                            proximityEnabled && sensorNear -> "NEAR"
                                            proximityEnabled -> "PROX ON"
                                            else -> "PROX OFF"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (proximityEnabled && proximitySensor.isAvailable) PureWhite else PureBlack
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(if (tempoEnabled) PureBlack else PureWhite)
                                        .border(1.dp, PureBlack)
                                        .clickable { tempoEnabled = !tempoEnabled }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (tempoEnabled) "PACER ON" else "PACER",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (tempoEnabled) PureWhite else PureBlack
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(if (voiceEnabled) PureBlack else PureWhite)
                                        .border(1.dp, PureBlack)
                                        .clickable { voiceEnabled = !voiceEnabled }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (voiceEnabled) "TTS ON" else "TTS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (voiceEnabled) PureWhite else PureBlack
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // GIANT SHARP B&W TAP ZONE (1 tap = exact +1 rep)
                    val targetMet = currentCount >= currentPlannedSet.target
                    val zoneBg = if (targetMet || sensorNear) PureBlack else SoftGrayBg
                    val zoneFg = if (targetMet || sensorNear) PureWhite else PureBlack
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(zoneBg)
                            .border(2.dp, PureBlack)
                            .clickable(
                                enabled = !isPaused,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { recordSingleRep() },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isPaused) "PAUSED" else "TAP ANYWHERE = +1 REP",
                                style = MaterialTheme.typography.labelLarge,
                                color = zoneFg.copy(alpha = 0.7f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "$currentCount",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 118.sp,
                                    lineHeight = 120.sp
                                ),
                                color = zoneFg,
                                modifier = Modifier.scale(numScale)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val rem = (currentPlannedSet.target - currentCount).coerceAtLeast(0)
                            Text(
                                text = if (targetMet) "TARGET REACHED" else "$rem REPS REMAINING",
                                style = MaterialTheme.typography.labelMedium,
                                color = zoneFg
                            )
                            if (tempoEnabled && !isPaused) {
                                Spacer(modifier = Modifier.height(22.dp))
                                Text(
                                    text = tempoPhaseText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = zoneFg
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.65f)
                                        .height(6.dp)
                                        .background(zoneFg.copy(alpha = 0.25f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(tempoProgress.coerceIn(0f, 1f))
                                            .height(6.dp)
                                            .background(zoneFg)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .height(54.dp)
                                .border(1.5.dp, if (currentCount > 0) PureBlack else PureBlack.copy(alpha = 0.25f))
                                .clickable(enabled = currentCount > 0) { undoLastRep() }
                                .padding(horizontal = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Undo,
                                    contentDescription = "Undo",
                                    tint = if (currentCount > 0) PureBlack else TextGray,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "UNDO",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (currentCount > 0) PureBlack else TextGray
                                )
                            }
                        }
                        SharpPrimaryButton(
                            text = if (currentSetIndex + 1 >= plan.sets.size) "Finish Workout" else "Complete Set",
                            onClick = { completeCurrentSet() },
                            modifier = Modifier.weight(1f),
                            height = 54.dp
                        )
                    }
                }
            }
        }
    }

    if (showFinishEarlyDialog) {
        val hasAny = currentCount > 0 || completedSets.isNotEmpty()
        AlertDialog(
            onDismissRequest = { showFinishEarlyDialog = false },
            containerColor = PureWhite,
            title = { Text("FINISH EARLY?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    if (hasAny) "Save the push-ups you completed so far, or discard this session?"
                    else "Leave this session without saving?",
                    color = TextGray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showFinishEarlyDialog = false
                    if (hasAny) finalizeWorkout(includeCurrentPartial = true)
                    else { onPersistProgress(null); onExit() }
                }) {
                    Text(if (hasAny) "SAVE & FINISH" else "LEAVE", color = PureBlack, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                Row {
                    if (hasAny) {
                        TextButton(onClick = {
                            showFinishEarlyDialog = false
                            onPersistProgress(null)
                            onExit()
                        }) { Text("DISCARD", color = TextGray) }
                    }
                    TextButton(onClick = { showFinishEarlyDialog = false }) { Text("KEEP GOING", color = PureBlack) }
                }
            }
        )
    }
}

@Composable
private fun MonoWorkoutSummary(summary: WorkoutSummary, onDone: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SharpTag(if (summary.newRecords.isNotEmpty() || summary.leveledUp) "NEW RECORD!" else "SESSION COMPLETE")
        Text(summary.title.uppercase(), style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SharpCard(
                modifier = Modifier.weight(1f),
                backgroundColor = PureBlack,
                contentColor = PureWhite
            ) {
                Text("REPS", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.7f))
                Text("${summary.totalReps}", style = MaterialTheme.typography.displayLarge, color = PureWhite)
            }
            SharpCard(modifier = Modifier.weight(1f)) {
                Text("TIME", style = MaterialTheme.typography.labelSmall, color = TextGray)
                Text(formatDuration(summary.durationSeconds), style = MaterialTheme.typography.displayMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text("+${summary.xpEarned} XP  •  ${summary.streakAfter}d", style = MaterialTheme.typography.labelSmall)
            }
        }

        if (summary.leveledUp) {
            SharpCard {
                Text("LEVEL UP — LVL ${summary.newLevel}", style = MaterialTheme.typography.titleMedium)
            }
        }

        if (summary.ghostWon != null) {
            SharpCard(backgroundColor = SoftGrayBg) {
                Text(
                    if (summary.ghostWon) "GHOST DEFEATED — NEW PERSONAL BEST."
                    else "GHOST WON THIS ROUND — TRY AGAIN.",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        if (!summary.adaptationNote.isNullOrBlank()) {
            SharpCard {
                Text("PLAN UPDATE", style = MaterialTheme.typography.labelSmall, color = TextGray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(summary.adaptationNote, style = MaterialTheme.typography.bodyLarge)
            }
        }

        if (summary.newRecords.isNotEmpty()) {
            SharpCard {
                Text("PERSONAL RECORDS", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                summary.newRecords.forEachIndexed { idx, r ->
                    if (idx > 0) MonoDivider()
                    Text(r, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }

        if (summary.newlyUnlockedBadges.isNotEmpty()) {
            SharpCard {
                Text("BADGES UNLOCKED", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                summary.newlyUnlockedBadges.forEach { b ->
                    Text("• ${b.title} — ${b.description}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        SharpPrimaryButton("Back to My Plan", onClick = onDone)
    }
}
