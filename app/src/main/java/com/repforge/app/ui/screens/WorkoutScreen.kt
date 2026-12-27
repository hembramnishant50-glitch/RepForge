package com.repforge.app.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.repforge.app.domain.engine.RepCounter
import com.repforge.app.domain.engine.SmartRestEngine
import com.repforge.app.domain.engine.XpEngine
import com.repforge.app.domain.model.ActiveWorkoutPlan
import com.repforge.app.domain.model.BadgeId
import com.repforge.app.domain.model.ChallengeCatalog
import com.repforge.app.domain.model.CompletedSetSnapshot
import com.repforge.app.domain.model.ExerciseCatalog
import com.repforge.app.domain.model.FormQuality
import com.repforge.app.domain.model.InProgressSession
import com.repforge.app.domain.model.WorkoutMode
import com.repforge.app.domain.model.WorkoutSummary
import com.repforge.app.sensor.FeedbackHelper
import com.repforge.app.sensor.OfflineVoiceCoach
import com.repforge.app.sensor.ProximityRepSensor
import com.repforge.app.ui.components.BadgeStampSlamOverlay
import com.repforge.app.ui.components.BreathingPacerCircle
import com.repforge.app.ui.components.HoldToFinishButton
import com.repforge.app.ui.components.InkFillCurtainContent
import com.repforge.app.ui.components.LiveUnlockToastBanner
import com.repforge.app.ui.components.MechanicalDigitDrum
import com.repforge.app.ui.components.MonoDivider
import com.repforge.app.ui.components.MonochromeParticleBurst
import com.repforge.app.ui.components.OdometerNumber
import com.repforge.app.ui.components.PushUpAnimationView
import com.repforge.app.ui.components.ScreenEdgeHeartbeatPulse
import com.repforge.app.ui.components.SharpCard
import com.repforge.app.ui.components.SharpOutlinedButton
import com.repforge.app.ui.components.SharpPrimaryButton
import com.repforge.app.ui.components.SharpProgressBar
import com.repforge.app.ui.components.SharpTag
import com.repforge.app.ui.components.SlidingDeckCardContainer
import com.repforge.app.ui.components.StreakIgnitionCard
import com.repforge.app.ui.components.XpSweepLevelFlipCard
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
    metronomeDefault: Boolean = false,
    metronomeBpm: Int = 60,
    leftHandedMode: Boolean = false,
    holdToFinish: Boolean = false,
    warmUpEnabled: Boolean = true,
    proximityDefaultEnabled: Boolean,
    proximityCooldownMs: Long = 550L,
    proximityDwellMs: Long = 120L,
    lifetimeRepsBefore: Int = 0,
    alreadyUnlockedBadges: Set<BadgeId> = emptySet(),
    feedbackHelper: FeedbackHelper,
    voiceCoach: OfflineVoiceCoach? = null,
    onPersistProgress: (InProgressSession?) -> Unit,
    onFinishWorkout: (Long, Int, List<CompletedSetSnapshot>) -> Unit,
    onTagQuality: (Long, String?) -> Unit = { _, _ -> },
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    if (summary != null) {
        MonoWorkoutSummary(
            summary = summary,
            hapticsEnabled = hapticsEnabled,
            soundEnabled = soundEnabled,
            feedbackHelper = feedbackHelper,
            onTagQuality = onTagQuality,
            onDone = onExit
        )
        return
    }

    val isIntervalMode = plan.mode == WorkoutMode.EMOM || plan.mode == WorkoutMode.DEATH_BY_PUSHUPS
    val isAmrapMode = plan.mode == WorkoutMode.AMRAP
    val isSallyMode = plan.mode == WorkoutMode.BRING_SALLY_UP
    val isDeckMode = plan.mode == WorkoutMode.DECK_OF_CARDS

    val startedAtMillis = remember { restored?.startedAtMillis ?: System.currentTimeMillis() }
    val repCounter = remember { RepCounter(initialCount = restored?.currentSetCount ?: 0) }
    var currentSetIndex by remember { mutableIntStateOf(restored?.currentSetIndex ?: 0) }
    var currentCount by remember { mutableIntStateOf(restored?.currentSetCount ?: 0) }
    var elapsedSeconds by remember { mutableIntStateOf(restored?.elapsedSeconds ?: 0) }
    var setStartElapsed by remember { mutableIntStateOf(restored?.elapsedSeconds ?: 0) }
    var restRemaining by remember { mutableIntStateOf(restored?.restRemainingSeconds ?: 0) }
    var intervalRemaining by remember { mutableIntStateOf(plan.intervalSeconds.coerceAtLeast(20)) }
    var countdownRemaining by remember { mutableIntStateOf(plan.countdownSeconds.coerceAtLeast(60)) }
    var isResting by remember { mutableStateOf(restored?.isResting ?: false) }
    var isPaused by remember { mutableStateOf(restored?.isPaused ?: false) }
    var proximityEnabled by remember { mutableStateOf(proximityDefaultEnabled) }
    var voiceEnabled by remember { mutableStateOf(voiceCoachDefault || isSallyMode || isIntervalMode) }
    var tempoEnabled by remember { mutableStateOf(tempoPacerDefault) }
    var metronomeEnabled by remember { mutableStateOf(metronomeDefault) }
    var smartRestNote by remember { mutableStateOf<String?>(null) }
    var showWarmUp by remember {
        mutableStateOf(
            warmUpEnabled && restored == null &&
                (plan.mode == WorkoutMode.MAX_TEST || plan.mode == WorkoutMode.WEEKEND_BOSS)
        )
    }
    var warmUpRemaining by remember { mutableIntStateOf(60) }
    var tempoPhaseText by remember { mutableStateOf("DOWN • 2S") }
    var tempoProgress by remember { mutableFloatStateOf(0f) }
    var sensorNear by remember { mutableStateOf(false) }
    var showFinishEarlyDialog by remember { mutableStateOf(false) }
    var hasFinished by remember { mutableStateOf(false) }
    var tapPulse by remember { mutableLongStateOf(0L) }
    var liveToastBadge by remember { mutableStateOf<BadgeId?>(null) }
    val toastedThisSession = remember { mutableStateListOf<BadgeId>() }
    val completedSets = remember {
        mutableStateListOf<CompletedSetSnapshot>().apply {
            restored?.completedSets?.let { addAll(it) }
        }
    }

    // Deck of Cards state
    val deck = remember(plan.mode, plan.deckCardCount) {
        if (isDeckMode) ChallengeCatalog.buildDeck(plan.deckCardCount.coerceAtLeast(12)) else emptyList()
    }
    var deckIndex by remember { mutableIntStateOf(0) }
    var deckClearedReps by remember { mutableIntStateOf(0) }

    // Sally Up phase tracking
    var sallyIsDown by remember { mutableStateOf(true) }

    val safeSetIdx = currentSetIndex.coerceIn(0, (plan.sets.size - 1).coerceAtLeast(0))
    val currentPlannedSet = plan.sets[safeSetIdx]
    val exercise = ExerciseCatalog.getById(currentPlannedSet.exerciseId)

    fun sessionRepsSoFar(): Int =
        if (isDeckMode) deckClearedReps else completedSets.sumOf { it.completed } + currentCount

    fun checkMidWorkoutBadge(prevSessionReps: Int, nextSessionReps: Int) {
        val badge = XpEngine.checkMidWorkoutRepBadge(
            previousTotalReps = lifetimeRepsBefore + prevSessionReps,
            projectedTotalReps = lifetimeRepsBefore + nextSessionReps,
            projectedSessionReps = nextSessionReps,
            alreadyUnlocked = alreadyUnlockedBadges + toastedThisSession.toSet()
        )
        if (badge != null) {
            toastedThisSession.add(badge)
            liveToastBadge = badge
            feedbackHelper.setComplete(hapticsEnabled, soundEnabled)
        }
    }

    LaunchedEffect(liveToastBadge) {
        if (liveToastBadge != null) {
            delay(2600)
            liveToastBadge = null
        }
    }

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
                intervalSeconds = plan.intervalSeconds,
                countdownSeconds = plan.countdownSeconds,
                deckCardCount = plan.deckCardCount,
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

    // Auto-pause / screen-off safety via Lifecycle
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                if (!isPaused) {
                    isPaused = true
                    persistNow()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun recordSingleRep() {
        if (isPaused || isResting) return
        if (isDeckMode) {
            if (deckIndex >= deck.size) return
            val card = deck[deckIndex]
            val prev = deckClearedReps
            completedSets.add(
                CompletedSetSnapshot(
                    setIndex = deckIndex,
                    exerciseId = ExerciseCatalog.STANDARD_ID,
                    target = card.reps,
                    completed = card.reps,
                    durationSeconds = (elapsedSeconds - setStartElapsed).coerceAtLeast(1)
                )
            )
            deckClearedReps += card.reps
            deckIndex += 1
            setStartElapsed = elapsedSeconds
            tapPulse += 1
            feedbackHelper.setComplete(hapticsEnabled, soundEnabled)
            checkMidWorkoutBadge(prev, deckClearedReps)
            if (deckIndex >= deck.size) {
                onFinishWorkout(startedAtMillis, elapsedSeconds.coerceAtLeast(1), completedSets.toList())
            } else {
                persistNow()
            }
            return
        }
        val prev = sessionRepsSoFar()
        if (repCounter.tap()) {
            currentCount = repCounter.count
            tapPulse += 1
            feedbackHelper.repTick(hapticsEnabled, soundEnabled)
            if (voiceEnabled && !isSallyMode) voiceCoach?.announceRep(currentCount, currentPlannedSet.target)
            checkMidWorkoutBadge(prev, sessionRepsSoFar())
            persistNow()
        }
    }

    fun undoLastRep() {
        if (isResting || isDeckMode) return
        if (repCounter.undo()) {
            currentCount = repCounter.count
            feedbackHelper.undoTick(hapticsEnabled)
            persistNow()
        }
    }

    // Intercept hardware Back cleanly during warm-up / workout
    BackHandler {
        if (showWarmUp) showWarmUp = false
        else showFinishEarlyDialog = true
    }

    fun finalizeWorkout(includeCurrentPartial: Boolean) {
        if (hasFinished) return
        hasFinished = true
        val list = completedSets.toMutableList()
        if (!isDeckMode && includeCurrentPartial && currentCount > 0 && currentSetIndex < plan.sets.size) {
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
            if (hasFinished) return
            hasFinished = true
            val totalLogged = completedSets.sumOf { it.completed }
            if (totalLogged <= 0) {
                onPersistProgress(null)
                onExit()
            } else {
                onFinishWorkout(startedAtMillis, elapsedSeconds.coerceAtLeast(1), completedSets.toList())
            }
        } else {
            val setDuration = (elapsedSeconds - setStartElapsed).coerceAtLeast(1)
            val prevCount = currentCount
            currentSetIndex += 1
            repCounter.reset()
            currentCount = 0
            setStartElapsed = elapsedSeconds
            if (isIntervalMode) {
                intervalRemaining = plan.intervalSeconds.coerceAtLeast(20)
                isResting = false
                smartRestNote = null
            } else {
                val smart = SmartRestEngine.suggestRestSeconds(
                    baseRestSeconds = currentPlannedSet.restSeconds,
                    targetReps = currentPlannedSet.target,
                    completedReps = prevCount,
                    durationSeconds = setDuration
                )
                restRemaining = smart.restSeconds
                smartRestNote = smart.note
                isResting = true
            }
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

    DisposableEffect(proximityEnabled, isResting, isPaused, isDeckMode) {
        if (proximityEnabled && !isResting && !isPaused && !isDeckMode && proximitySensor.isAvailable) {
            proximitySensor.start()
        } else {
            proximitySensor.stop()
        }
        onDispose { proximitySensor.stop() }
    }

    // Core 1-second workout clock handling Warm-Up, Normal, Rest, EMOM, Death By, AMRAP, Bring Sally Up
    LaunchedEffect(showWarmUp) {
        if (!showWarmUp) return@LaunchedEffect
        warmUpRemaining = 60
        while (showWarmUp && warmUpRemaining > 0) {
            delay(1000)
            warmUpRemaining -= 1
        }
        showWarmUp = false
    }

    // Offline synthesized Audio Metronome / BPM Pacer (40-100 BPM)
    LaunchedEffect(metronomeEnabled, metronomeBpm, isPaused, isResting, showWarmUp) {
        if (!metronomeEnabled || isPaused || isResting || showWarmUp || isDeckMode) return@LaunchedEffect
        val intervalMs = (60_000L / metronomeBpm.coerceIn(40, 100))
        var beat = 0
        while (metronomeEnabled && !isPaused && !isResting && !showWarmUp) {
            feedbackHelper.metronomeTick(accentBeat = (beat % 4 == 0), sound = soundEnabled)
            beat += 1
            delay(intervalMs)
        }
    }

    LaunchedEffect(isPaused, isResting, plan.mode, showWarmUp) {
        while (!isPaused && !showWarmUp) {
            delay(1000)
            elapsedSeconds += 1

            when {
                isResting -> {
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
                isIntervalMode -> {
                    intervalRemaining -= 1
                    if (voiceEnabled && intervalRemaining in 1..3) {
                        voiceCoach?.announceCountdown(intervalRemaining)
                    }
                    if (intervalRemaining <= 0) {
                        if (plan.mode == WorkoutMode.DEATH_BY_PUSHUPS && currentCount < currentPlannedSet.target) {
                            // Failed to finish round within the minute -> end session
                            feedbackHelper.setComplete(hapticsEnabled, soundEnabled)
                            finalizeWorkout(includeCurrentPartial = currentCount > 0)
                        } else {
                            if (voiceEnabled) voiceCoach?.speak("Go!", flush = true)
                            completeCurrentSet()
                        }
                    }
                }
                isAmrapMode -> {
                    countdownRemaining -= 1
                    if (voiceEnabled && countdownRemaining in 1..3) {
                        voiceCoach?.announceCountdown(countdownRemaining)
                    }
                    if (countdownRemaining <= 0) {
                        feedbackHelper.celebration(hapticsEnabled, soundEnabled)
                        if (voiceEnabled) voiceCoach?.speak("Time!", flush = true)
                        finalizeWorkout(includeCurrentPartial = true)
                    }
                }
                isSallyMode -> {
                    countdownRemaining -= 1
                    val nextIsDown = ChallengeCatalog.sallyUpCueIsDown(elapsedSeconds)
                    if (nextIsDown != sallyIsDown) {
                        sallyIsDown = nextIsDown
                        feedbackHelper.sallyCue(sallyIsDown, hapticsEnabled, soundEnabled)
                        if (voiceEnabled) voiceCoach?.speak(if (sallyIsDown) "Down" else "Up", flush = true)
                        if (!sallyIsDown) {
                            // Auto-count completed Sally rep on UP transition
                            repCounter.tap()
                            currentCount = repCounter.count
                        }
                    }
                    if (countdownRemaining <= 0) {
                        feedbackHelper.celebration(hapticsEnabled, soundEnabled)
                        if (voiceEnabled) voiceCoach?.speak("Sally complete!", flush = true)
                        finalizeWorkout(includeCurrentPartial = true)
                    }
                }
            }
        }
    }

    // Optional Tempo / Cadence Pacer: 2s DOWN -> 1s UP
    LaunchedEffect(tempoEnabled, isPaused, isResting) {
        if (!tempoEnabled || isPaused || isResting || isDeckMode || isSallyMode) {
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

    val last5SecondsWarning = !isPaused && !isResting && !showWarmUp && (
        (isIntervalMode && intervalRemaining in 1..5) ||
            (isAmrapMode && countdownRemaining in 1..5)
        )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .systemBarsPadding()
    ) {
        if (showWarmUp) {
            val stepLabel = when {
                warmUpRemaining > 40 -> "WRIST CIRCLES"
                warmUpRemaining > 20 -> "SHOULDER ROLLS"
                else -> "ARM SWINGS"
            }
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                SharpTag("PRE-WORKOUT WARM-UP")
                Spacer(modifier = Modifier.height(16.dp))
                BreathingPacerCircle(
                    fraction = (warmUpRemaining % 4) / 4f + 0.25f,
                    label = stepLabel,
                    size = 156.dp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text("${warmUpRemaining}s", style = MaterialTheme.typography.displayLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Loosen joints before pushing maximum effort.", style = MaterialTheme.typography.bodyLarge, color = TextGray, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(28.dp))
                SharpOutlinedButton("SKIP WARM-UP", { showWarmUp = false }, Modifier.fillMaxWidth(), height = 52.dp)
            }
            return@Box
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Header (Neo-Swiss bordered square actions)
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .border(1.5.dp, PureBlack)
                        .background(PureWhite)
                        .clickable { showFinishEarlyDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Finish Early", tint = PureBlack, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(plan.title, fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp, maxLines = 1)
                    val subtitleInfo = when {
                        isDeckMode -> "CARD ${deckIndex + 1}/${deck.size} • $deckClearedReps REPS • ${formatDuration(elapsedSeconds)}"
                        isAmrapMode || isSallyMode -> "LEFT ${formatDuration(countdownRemaining.coerceAtLeast(0))} • ${formatDuration(elapsedSeconds)}"
                        isIntervalMode -> "ROUND ${currentSetIndex + 1} • ${formatDuration(intervalRemaining.coerceAtLeast(0))} LEFT"
                        else -> "SET ${currentSetIndex + 1} OF ${plan.sets.size} • ${formatDuration(elapsedSeconds)}"
                    }
                    Text(subtitleInfo, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = TextGray)
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .border(1.5.dp, PureBlack)
                        .background(if (isPaused) PureBlack else PureWhite)
                        .clickable { isPaused = !isPaused; persistNow() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (isPaused) "Resume" else "Pause",
                        tint = if (isPaused) PureWhite else PureBlack,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            MonoDivider(thickness = 2.dp)
            Spacer(modifier = Modifier.height(6.dp))
            val topProg = when {
                isDeckMode -> deckIndex.toFloat() / deck.size.coerceAtLeast(1)
                isAmrapMode || isSallyMode -> 1f - (countdownRemaining.toFloat() / plan.countdownSeconds.coerceAtLeast(1))
                else -> currentSetIndex.toFloat() / plan.sets.size.coerceAtLeast(1)
            }
            SharpProgressBar(progress = topProg, height = 4.dp)

            // Ghost pace bar
            if (plan.mode == WorkoutMode.GHOST_MODE && plan.ghostTargetReps > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                val ghostPace = if (plan.ghostTargetSeconds > 0) {
                    ((elapsedSeconds.toFloat() / plan.ghostTargetSeconds) * plan.ghostTargetReps)
                        .toInt().coerceIn(0, plan.ghostTargetReps)
                } else plan.ghostTargetReps
                SharpCard(padding = 10.dp, backgroundColor = SoftGrayBg) {
                    val delta = currentCount - ghostPace
                    val deltaText = when {
                        delta > 0 -> "+$delta AHEAD"
                        delta < 0 -> "$delta BEHIND"
                        else -> "TIED"
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("GHOST PACE: $ghostPace / ${plan.ghostTargetReps}", style = MaterialTheme.typography.labelMedium)
                        SharpTag(deltaText, inverted = delta >= 0)
                    }
                }
            }

            // Live minute clock bar for EMOM / Death By Push-Ups
            if (isIntervalMode) {
                Spacer(modifier = Modifier.height(10.dp))
                SharpCard(padding = 10.dp, backgroundColor = PureBlack, contentColor = PureWhite) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (plan.mode == WorkoutMode.DEATH_BY_PUSHUPS) "MINUTE ${currentSetIndex + 1} • DO ${currentPlannedSet.target}"
                            else "EMOM ROUND ${currentSetIndex + 1}/${plan.sets.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite
                        )
                        Text(
                            formatDuration(intervalRemaining.coerceAtLeast(0)),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = PureWhite
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(targetState = isResting, modifier = Modifier.weight(1f), label = "restOrWork") { resting ->
                if (resting) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        SharpTag(smartRestNote ?: "REST & RECOVER")
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = formatDuration(restRemaining),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 72.sp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        BreathingPacerCircle(
                            fraction = 0.45f + 0.45f * ((restRemaining % 4) / 3f),
                            label = if (restRemaining % 4 >= 2) "INHALE" else "EXHALE",
                            size = 96.dp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "NEXT: SET ${currentSetIndex + 1} • ${currentPlannedSet.target} PUSH-UPS",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextGray
                        )
                        Spacer(modifier = Modifier.height(12.dp))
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
                } else if (isDeckMode) {
                    val card = deck.getOrNull(deckIndex)
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (card != null) {
                            SlidingDeckCardContainer(
                                cardKey = deckIndex,
                                card = card,
                                modifier = Modifier.fillMaxWidth().weight(1f)
                            ) { c ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(PureBlack)
                                        .border(2.dp, PureBlack)
                                        .clickable(enabled = !isPaused) { recordSingleRep() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "CARD ${c.rankLabel}",
                                            style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.sp),
                                            color = PureWhite.copy(alpha = 0.72f)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text("${c.reps}", fontSize = 108.sp, fontWeight = FontWeight.Black, color = PureWhite, modifier = Modifier.scale(numScale))
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("PUSH-UPS • TAP WHEN DONE", style = MaterialTheme.typography.labelLarge, color = PureWhite.copy(alpha = 0.78f))
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text("${deck.size - deckIndex} CARDS LEFT • $deckClearedReps TOTAL", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.6f))
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        HoldToFinishButton("Finish Deck Early", holdToFinish, { finalizeWorkout(false) }, height = 54.dp)
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Compact form animation + toggles (Neo-Swiss #F7F7F7 strip)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SoftGrayBg)
                                .border(1.5.dp, PureBlack)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .background(PureWhite)
                                    .border(1.5.dp, PureBlack),
                                contentAlignment = Alignment.Center
                            ) {
                                PushUpAnimationView(exerciseId = exercise.id, modifier = Modifier.size(54.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exercise.name.uppercase(), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    when {
                                        isAmrapMode -> "AMRAP • ${formatDuration(countdownRemaining)} LEFT"
                                        isSallyMode -> if (sallyIsDown) "HOLD DOWN • ${formatDuration(countdownRemaining)}" else "PUSH UP • ${formatDuration(countdownRemaining)}"
                                        else -> "TARGET: ${currentPlannedSet.target} REPS"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextGray
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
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
                                    Box(
                                        modifier = Modifier
                                            .background(if (metronomeEnabled) PureBlack else PureWhite)
                                            .border(1.dp, PureBlack)
                                            .clickable { metronomeEnabled = !metronomeEnabled }
                                            .padding(horizontal = 7.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (metronomeEnabled) "${metronomeBpm}B" else "BPM",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (metronomeEnabled) PureWhite else PureBlack
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // GIANT SHARP B&W TAP ZONE with Ink Fill Curtain + (x,y) Rep Impact Ripple + Mechanical Digit Drum!
                        val targetMet = !isAmrapMode && !isSallyMode && currentCount >= currentPlannedSet.target
                        val curtainFill = when {
                            isSallyMode -> if (sallyIsDown) 1f else 0f
                            isAmrapMode -> 1f - (countdownRemaining.toFloat() / plan.countdownSeconds.coerceAtLeast(1))
                            else -> (currentCount.toFloat() / currentPlannedSet.target.coerceAtLeast(1)).coerceIn(0f, 1f)
                        }
                        val rem = (currentPlannedSet.target - currentCount).coerceAtLeast(0)
                        InkFillCurtainContent(
                            progress = curtainFill,
                            enabled = !isPaused,
                            onTapAt = { recordSingleRep() },
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        ) { zoneFg ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = when {
                                        isPaused -> "PAUSED — TAP RESUME"
                                        isSallyMode && sallyIsDown -> "HOLD DOWN..."
                                        isSallyMode -> "PUSH UP!"
                                        else -> "TAP ANYWHERE = +1 REP"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = zoneFg.copy(alpha = 0.72f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                MechanicalDigitDrum(
                                    number = currentCount,
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 118.sp,
                                        lineHeight = 120.sp
                                    ),
                                    color = zoneFg,
                                    modifier = Modifier.scale(numScale)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = when {
                                        isAmrapMode -> "TIME LEFT: ${formatDuration(countdownRemaining)}"
                                        isSallyMode -> "TEMPO REPS LOGGED"
                                        targetMet -> "TARGET REACHED"
                                        else -> "$rem REPS REMAINING"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = zoneFg
                                )
                                if ((tempoEnabled || isSallyMode) && !isPaused) {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    BreathingPacerCircle(
                                        fraction = if (isSallyMode) (if (sallyIsDown) 0.35f else 0.95f) else (0.3f + 0.7f * tempoProgress),
                                        label = if (isSallyMode) (if (sallyIsDown) "DOWN" else "UP") else (if (tempoPhaseText.startsWith("DOWN")) "DOWN" else "UP"),
                                        color = zoneFg,
                                        size = 86.dp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val undoBox: @Composable () -> Unit = {
                            Box(
                                modifier = Modifier
                                    .height(54.dp)
                                    .background(PureWhite)
                                    .border(2.dp, if (currentCount > 0) PureBlack else PureBlack.copy(alpha = 0.25f))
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
                        }
                        val finishLabel = when {
                            isAmrapMode || isSallyMode -> "Finish Now"
                            currentSetIndex + 1 >= plan.sets.size -> "Finish Workout"
                            else -> "Complete Set"
                        }
                        val finishAction = {
                            if (isAmrapMode || isSallyMode) finalizeWorkout(true)
                            else completeCurrentSet()
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (leftHandedMode) {
                                HoldToFinishButton(finishLabel, holdToFinish, finishAction, Modifier.weight(1f), height = 54.dp)
                                undoBox()
                            } else {
                                undoBox()
                                HoldToFinishButton(finishLabel, holdToFinish, finishAction, Modifier.weight(1f), height = 54.dp)
                            }
                        }
                    }
                }
            }
        }

        // Screen-edge heartbeat pulse during final 5s of AMRAP / EMOM / Death by Push-Ups
        ScreenEdgeHeartbeatPulse(active = last5SecondsWarning)

        // Live non-blocking mid-workout unlock toast sliding down from top
        LiveUnlockToastBanner(
            badge = liveToastBadge,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }

    if (showFinishEarlyDialog) {
        val hasAny = currentCount > 0 || completedSets.isNotEmpty() || deckClearedReps > 0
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
private fun MonoWorkoutSummary(
    summary: WorkoutSummary,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    feedbackHelper: FeedbackHelper,
    onTagQuality: (Long, String?) -> Unit,
    onDone: () -> Unit
) {
    var pendingSlamIndex by remember { mutableIntStateOf(0) }
    var selectedQuality by remember { mutableStateOf<FormQuality?>(null) }
    val showParticles = summary.newRecords.isNotEmpty() || summary.leveledUp || summary.ghostWon == true || summary.mode == WorkoutMode.MAX_TEST

    BackHandler { onDone() }

    Box(modifier = Modifier.fillMaxSize().background(PureWhite).systemBarsPadding()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SharpTag(
                when {
                    summary.streakRevived -> "STREAK REVIVED!"
                    summary.newRecords.isNotEmpty() || summary.leveledUp -> "NEW RECORD!"
                    else -> "SESSION COMPLETE"
                }
            )
            Text(summary.title.uppercase(), style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)

            // Odometer roll-up reps + time cards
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
                    OdometerNumber(
                        target = summary.totalReps,
                        style = MaterialTheme.typography.displayLarge,
                        color = PureWhite
                    )
                }
                SharpCard(modifier = Modifier.weight(1f)) {
                    Text("TIME", style = MaterialTheme.typography.labelSmall, color = TextGray)
                    Text(formatDuration(summary.durationSeconds), style = MaterialTheme.typography.displayMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    OdometerNumber(
                        target = summary.streakAfter,
                        suffix = "d streak",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            // Animated XP sweep + invert flash + mechanical level-up flip
            XpSweepLevelFlipCard(
                xpEarned = summary.xpEarned,
                xpBefore = summary.xpBefore,
                xpAfter = summary.xpAfter,
                oldLevel = summary.oldLevel,
                newLevel = summary.newLevel,
                leveledUp = summary.leveledUp
            )

            // Streak ignition expanding shockwave card
            StreakIgnitionCard(
                streak = summary.streakAfter,
                ignite = summary.isFirstSetToday || summary.streakRevived
            )

            // Optional 1-tap Form Quality Tag
            SharpCard(padding = 12.dp, backgroundColor = SoftGrayBg) {
                Text("HOW DID IT FEEL? (OPTIONAL)", style = MaterialTheme.typography.labelSmall, color = TextGray)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FormQuality.entries.forEach { q ->
                        val active = selectedQuality == q
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (active) PureBlack else PureWhite)
                                .border(1.2.dp, PureBlack)
                                .clickable {
                                    val next = if (active) null else q
                                    selectedQuality = next
                                    if (summary.sessionId > 0L) onTagQuality(summary.sessionId, next?.name)
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(q.label, style = MaterialTheme.typography.labelSmall, color = if (active) PureWhite else PureBlack)
                        }
                    }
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

        // Pure B&W falling/exploding lines, dots & '+' burst
        if (showParticles) {
            MonochromeParticleBurst(active = true, modifier = Modifier.fillMaxSize())
        }

        // Full-screen Badge Stamp Slam overlay (dismisses sequentially for each newly earned badge)
        val currentSlam = summary.newlyUnlockedBadges.getOrNull(pendingSlamIndex)
        if (currentSlam != null) {
            BadgeStampSlamOverlay(
                badge = currentSlam,
                onDismiss = { pendingSlamIndex += 1 },
                onSlamHaptic = { feedbackHelper.stampSlam(hapticsEnabled, soundEnabled) }
            )
        }
    }
}
