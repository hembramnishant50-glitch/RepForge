package com.repforge.app.ui.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Adjust
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.repforge.app.ui.screens.ChallengesScreen
import com.repforge.app.ui.screens.MyPlanScreen
import com.repforge.app.ui.screens.OnboardingScreen
import com.repforge.app.ui.screens.PracticeScreen
import com.repforge.app.ui.screens.ProfileScreen
import com.repforge.app.ui.screens.SplashScreen
import com.repforge.app.ui.screens.WidgetsScreen
import com.repforge.app.ui.screens.WorkoutScreen
import com.repforge.app.ui.state.MainUiState
import com.repforge.app.ui.state.RepForgeViewModel
import com.repforge.app.ui.theme.PureBlack
import com.repforge.app.ui.theme.PureWhite
import com.repforge.app.ui.theme.RepForgeTheme
import com.repforge.app.ui.theme.TextGray

private object Routes {
    const val MY_PLAN = "my_plan"
    const val CHALLENGES = "challenges"
    const val PRACTICE = "practice"
    const val PROFILE = "profile"
    const val WIDGETS = "widgets"
}

@Composable
fun RepForgeAppRoot(viewModel: RepForgeViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activeWorkout by viewModel.activeWorkout.collectAsStateWithLifecycle()
    val restoreToResume by viewModel.restoreToResume.collectAsStateWithLifecycle()
    val lastSummary by viewModel.lastSummary.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val pendingLaunchAction by viewModel.pendingLaunchAction.collectAsStateWithLifecycle()

    var splashDone by remember { mutableStateOf(false) }

    LaunchedEffect(pendingLaunchAction, state.isLoaded, state.prefs.onboardingCompleted) {
        if (pendingLaunchAction != null && state.isLoaded && state.prefs.onboardingCompleted) {
            splashDone = true
            viewModel.consumeLaunchAction()
        }
    }

    RepForgeTheme {
        Crossfade(
            targetState = Triple(splashDone, state.isLoaded, state.prefs.onboardingCompleted),
            label = "root"
        ) { (finishedSplash, loaded, onboarded) ->
            when {
                !finishedSplash || !loaded -> SplashScreen(onFinished = { splashDone = true })
                !onboarded -> OnboardingScreen(onComplete = { viewModel.completeOnboarding(it) })
                activeWorkout != null -> {
                    val plan = activeWorkout!!
                    WorkoutScreen(
                        plan = plan,
                        restored = restoreToResume,
                        summary = lastSummary,
                        hapticsEnabled = state.prefs.hapticsEnabled,
                        soundEnabled = state.prefs.soundEnabled,
                        voiceCoachDefault = state.prefs.voiceCoachEnabled,
                        tempoPacerDefault = state.prefs.tempoPacerEnabled,
                        metronomeDefault = state.prefs.metronomeEnabled,
                        metronomeBpm = state.prefs.metronomeBpm,
                        leftHandedMode = state.prefs.leftHandedMode,
                        holdToFinish = state.prefs.holdToFinishEnabled,
                        warmUpEnabled = state.prefs.warmUpEnabled,
                        proximityDefaultEnabled = state.prefs.proximityDefaultEnabled,
                        proximityCooldownMs = state.prefs.proximityCooldownMs.toLong(),
                        proximityDwellMs = state.prefs.proximityDwellMs.toLong(),
                        lifetimeRepsBefore = state.progress.totalReps,
                        alreadyUnlockedBadges = state.unlockedBadges,
                        feedbackHelper = viewModel.feedbackHelper,
                        voiceCoach = viewModel.voiceCoach,
                        onPersistProgress = { viewModel.persistInProgress(it) },
                        onFinishWorkout = { start, dur, sets -> viewModel.commitFinishedWorkout(plan, start, dur, sets) },
                        onTagQuality = { id, tag -> viewModel.setSessionQualityTag(id, tag) },
                        onExit = { viewModel.clearActiveWorkout() }
                    )
                }
                else -> MainMonoShell(state, statusMessage, viewModel)
            }
        }
    }
}

@Composable
private fun MainMonoShell(
    state: MainUiState,
    statusMessage: String?,
    viewModel: RepForgeViewModel
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.MY_PLAN

    fun go(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Column(
        modifier = Modifier
            .background(PureWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Box(modifier = Modifier.weight(1f)) {
            NavHost(navController = navController, startDestination = Routes.MY_PLAN) {
                composable(Routes.MY_PLAN) {
                    MyPlanScreen(
                        state = state,
                        statusMessage = statusMessage,
                        onStartDay = { viewModel.startRoadTo100Day(it) },
                        onStartStreakRevival = { viewModel.startStreakRevival() },
                        onStartVariationPractice = { viewModel.startFormVariationPractice(it, 10) },
                        onResumeRestored = { viewModel.resumeRestoredSession() },
                        onDiscardRestored = { viewModel.discardRestoredSession() },
                        onOpenProfile = { go(Routes.PROFILE) },
                        onResetPath = { viewModel.resetPath() },
                        onClearStatus = { viewModel.clearStatusMessage() }
                    )
                }
                composable(Routes.CHALLENGES) {
                    ChallengesScreen(
                        state = state,
                        onStartDaily = { viewModel.startDailyChallenge() },
                        onStartWeeklyRoute = { viewModel.startWeeklyRouteSet() },
                        onStart30Day = { viewModel.start30DayChallenge(it) },
                        onStartGhost = { viewModel.startGhostMode() },
                        onStartGhostSession = { r, s, lbl -> viewModel.startGhostMode(r, s, lbl) },
                        onStartMaxTest = { viewModel.startMaxTestNow() },
                        onStartEmom = { r, n -> viewModel.startEmom(r, n) },
                        onStartAmrap = { viewModel.startAmrap(it) },
                        onStartDeathBy = { viewModel.startDeathByPushUps() },
                        onStartSallyUp = { viewModel.startBringSallyUp() },
                        onStartDeck = { viewModel.startDeckOfCards(it) },
                        onStartPyramid = { viewModel.startPyramid(it) },
                        onStartWeekendBoss = { viewModel.startWeekendBoss() },
                        onStartStreakRevival = { viewModel.startStreakRevival() },
                        onStartSplitQuick = { viewModel.startQuickPushUps(it) },
                        onChangeSplitTarget = { viewModel.setSplit100Target(it) },
                        onStartTemplate = { viewModel.startCustomTemplate(it) },
                        onSaveTemplate = { name, sets, rest -> viewModel.saveCustomTemplate(name, sets, rest) },
                        onDeleteTemplate = { viewModel.deleteCustomTemplate(it) },
                        onOpenProfile = { go(Routes.PROFILE) }
                    )
                }
                composable(Routes.PRACTICE) {
                    PracticeScreen(
                        state = state,
                        onStartWorkout = {
                            state.currentPlanDay?.let { viewModel.startRoadTo100Day(it) }
                                ?: viewModel.startQuickPushUps()
                        },
                        onDeleteSession = { viewModel.deleteSession(it) },
                        onOpenProfile = { go(Routes.PROFILE) }
                    )
                }
                composable(Routes.PROFILE) {
                    ProfileScreen(
                        state = state,
                        statusMessage = statusMessage,
                        onDisplayNameChange = { viewModel.setDisplayName(it) },
                        onHapticsChange = { viewModel.setHaptics(it) },
                        onSoundChange = { viewModel.setSound(it) },
                        onVoiceCoachChange = { viewModel.setVoiceCoach(it) },
                        onTempoPacerChange = { viewModel.setTempoPacer(it) },
                        onMetronomeChange = { en, bpm -> viewModel.setMetronome(en, bpm) },
                        onLeftHandedChange = { viewModel.setLeftHandedMode(it) },
                        onHoldToFinishChange = { viewModel.setHoldToFinish(it) },
                        onWarmUpChange = { viewModel.setWarmUpEnabled(it) },
                        onWeeklyReportChange = { viewModel.setWeeklyReportEnabled(it) },
                        onSendTestWeeklyReport = { viewModel.sendTestWeeklyReport() },
                        onProximityChange = { viewModel.setProximityDefault(it) },
                        onProximityCalibrate = { c, d -> viewModel.setProximityCalibration(c, d) },
                        onReminderChange = { en, h, m -> viewModel.setReminder(en, h, m) },
                        onGreaseTheGrooveChange = { en, iv, sh, eh, rp -> viewModel.setGreaseTheGroove(en, iv, sh, eh, rp) },
                        onSendTestGtg = { viewModel.sendTestGtgNotification() },
                        onDailyGoalChange = { viewModel.setDailyRepGoal(it) },
                        onSendTestNotification = { viewModel.sendTestNotification() },
                        onExportJson = { viewModel.exportBackupJson() },
                        onExportCsv = { viewModel.exportCsv() },
                        onImportJson = { viewModel.importBackupJson(it) },
                        onOpenWidgets = { navController.navigate(Routes.WIDGETS) },
                        onResetAll = { viewModel.resetAllData() },
                        onStatusMessage = { viewModel.showStatus(it) },
                        onClearStatus = { viewModel.clearStatusMessage() }
                    )
                }
                composable(Routes.WIDGETS) {
                    WidgetsScreen(
                        state = state,
                        statusMessage = statusMessage,
                        onBack = { navController.popBackStack() },
                        onStatusMessage = { viewModel.showStatus(it) },
                        onClearStatus = { viewModel.clearStatusMessage() }
                    )
                }
            }
        }

        // Neo-Swiss bottom nav bar: FORGE | ARENA | [+] | PROGRESS | ATHLETE
        HorizontalDivider(thickness = 2.dp, color = PureBlack)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .background(PureWhite)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MonoNavTab("FORGE", Icons.AutoMirrored.Rounded.Assignment, currentRoute == Routes.MY_PLAN, Modifier.weight(1f)) { go(Routes.MY_PLAN) }
            MonoNavTab("ARENA", Icons.Rounded.EmojiEvents, currentRoute == Routes.CHALLENGES, Modifier.weight(1f)) { go(Routes.CHALLENGES) }

            // Signature centered solid black sharp square + button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(66.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(PureBlack)
                        .border(2.dp, PureBlack)
                        .clickable {
                            if (state.restoredSession != null) viewModel.resumeRestoredSession()
                            else viewModel.startQuickPushUps()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Quick Push-Ups", tint = PureWhite, modifier = Modifier.size(26.dp))
                }
            }

            MonoNavTab("PROGRESS", Icons.Rounded.Adjust, currentRoute == Routes.PRACTICE, Modifier.weight(1f)) { go(Routes.PRACTICE) }
            MonoNavTab("ATHLETE", Icons.Rounded.Person, currentRoute == Routes.PROFILE, Modifier.weight(1f)) { go(Routes.PROFILE) }
        }
    }
}

@Composable
private fun MonoNavTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tint = if (selected) PureBlack else TextGray
    Column(
        modifier = modifier
            .height(66.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 8.5.sp,
            fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = tint,
            maxLines = 1
        )
    }
}
