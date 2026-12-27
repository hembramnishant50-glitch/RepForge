package com.repforge.app.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.repforge.app.RepForgeApp
import com.repforge.app.data.local.CustomTemplateEntity
import com.repforge.app.data.local.PersonalRecordEntity
import com.repforge.app.data.local.WorkoutSessionEntity
import com.repforge.app.data.local.WorkoutSetEntity
import com.repforge.app.data.prefs.UserPrefsData
import com.repforge.app.domain.engine.PlanProgressionEngine
import com.repforge.app.domain.engine.RecoveryEngine
import com.repforge.app.domain.engine.RoadPlanDay
import com.repforge.app.domain.engine.XpEngine
import com.repforge.app.domain.model.ActiveWorkoutPlan
import com.repforge.app.domain.model.BadgeId
import com.repforge.app.domain.model.ChallengeCatalog
import com.repforge.app.domain.model.CompletedSetSnapshot
import com.repforge.app.domain.model.DailyChallengeSpec
import com.repforge.app.domain.model.ExerciseCatalog
import com.repforge.app.domain.model.InProgressSession
import com.repforge.app.domain.model.OnboardingAssessment
import com.repforge.app.domain.model.PlannedSet
import com.repforge.app.domain.model.ProgressSnapshot
import com.repforge.app.domain.model.RecoveryReadiness
import com.repforge.app.domain.model.StreakResult
import com.repforge.app.domain.model.StreakRevivalState
import com.repforge.app.domain.model.WeeklyRouteSpec
import com.repforge.app.domain.model.WorkoutMode
import com.repforge.app.domain.model.WorkoutSummary
import com.repforge.app.reminders.GreaseTheGrooveScheduler
import com.repforge.app.reminders.NotificationHelper
import com.repforge.app.reminders.ReminderScheduler
import com.repforge.app.reminders.WeeklyReportScheduler
import com.repforge.app.ui.components.formatTime12Hour
import com.repforge.app.widget.RepForgeWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class MainUiState(
    val isLoaded: Boolean = false,
    val prefs: UserPrefsData = UserPrefsData(),
    val userLevel: Int = 1,
    val rankTitle: String = "ROOKIE",
    val levelBandCurrent: Int = 0,
    val levelBandTotal: Int = 250,
    val levelProgress: Float = 0f,
    val xpToNextLevel: Int = 250,
    val todayReps: Int = 0,
    val sessions: List<WorkoutSessionEntity> = emptyList(),
    val allSets: List<WorkoutSetEntity> = emptyList(),
    val records: Map<String, PersonalRecordEntity> = emptyMap(),
    val bestSingleSet: Int = 0,
    val planDays: List<RoadPlanDay> = emptyList(),
    val currentPlanDay: RoadPlanDay? = null,
    val completed30DaySet: Set<Int> = emptySet(),
    val unlockedBadges: Set<BadgeId> = emptySet(),
    val unlockedBadgeTimes: Map<BadgeId, Long> = emptyMap(),
    val customTemplates: List<CustomTemplateEntity> = emptyList(),
    val recovery: RecoveryReadiness = RecoveryReadiness("FRESH", 100, 0, "Ready to train."),
    val streakRevival: StreakRevivalState? = null,
    val streak: StreakResult = StreakResult(0, 0, 1, 0, false),
    val progress: ProgressSnapshot = ProgressSnapshot(),
    val dailyChallenge: DailyChallengeSpec = ChallengeCatalog.dailyPushUpChallenge(LocalDate.now(), 10),
    val dailyChallengeDoneToday: Boolean = false,
    val weeklyRoute: WeeklyRouteSpec = ChallengeCatalog.weeklyRouteSpec(10, 0),
    val restoredSession: InProgressSession? = null,
    val shouldShowBackupReminder: Boolean = false
)

class RepForgeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as RepForgeApp
    val repository = app.container.repository
    val feedbackHelper = app.container.feedbackHelper
    val voiceCoach = app.container.voiceCoach

    private val _pendingLaunchAction = MutableStateFlow<String?>(null)
    val pendingLaunchAction: StateFlow<String?> = _pendingLaunchAction

    private val _activeWorkout = MutableStateFlow<ActiveWorkoutPlan?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutPlan?> = _activeWorkout

    private val _restoreToResume = MutableStateFlow<InProgressSession?>(null)
    val restoreToResume: StateFlow<InProgressSession?> = _restoreToResume

    private val _lastSummary = MutableStateFlow<WorkoutSummary?>(null)
    val lastSummary: StateFlow<WorkoutSummary?> = _lastSummary

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage

    val uiState: StateFlow<MainUiState> = combine(
        repository.prefsFlow,
        repository.sessionsFlow,
        repository.setsFlow,
        repository.recordsFlow,
        combine(
            repository.planDaysFlow,
            repository.challengeProgressFlow,
            repository.unlockedBadgeEntitiesFlow,
            repository.customTemplatesFlow
        ) { plan, challenge, badges, templates -> listOf(plan, challenge, badges, templates) }
    ) { prefs, sessions, sets, records, extra ->
        @Suppress("UNCHECKED_CAST")
        val planDays = extra[0] as List<RoadPlanDay>
        @Suppress("UNCHECKED_CAST")
        val challengeRows = extra[1] as List<com.repforge.app.data.local.ChallengeProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val badgeEntities = extra[2] as List<com.repforge.app.data.local.UnlockedBadgeEntity>
        @Suppress("UNCHECKED_CAST")
        val templates = extra[3] as List<CustomTemplateEntity>
        val badgeTimes = badgeEntities.mapNotNull { row ->
            runCatching { BadgeId.valueOf(row.badgeId) to row.unlockedAtMillis }.getOrNull()
        }.toMap()
        val badges = badgeTimes.keys
        val today = LocalDate.now()
        val todayEpoch = today.toEpochDay()
        val level = XpEngine.levelFromXp(prefs.totalXp)
        val (progress, streak) = repository.buildAnalytics(
            sessions = sessions,
            sets = sets,
            daysPerWeek = prefs.daysPerWeek,
            freezeTokens = prefs.bonusFreezeTokens
        )
        val todayReps = sessions.filter { it.dateEpochDay == todayEpoch }.sumOf { it.totalReps }
        val currentDay = planDays.firstOrNull { it.dayNumber == prefs.currentPlanDayNumber }
            ?: planDays.firstOrNull { !it.isCompleted }
            ?: planDays.lastOrNull()
        val recordsMap = records.associateBy { it.exerciseId }
        val bestSet = recordsMap.values.maxOfOrNull { it.bestSingleSet } ?: prefs.maxPushUps
        val completed30 = challengeRows
            .filter { it.challengeId == ChallengeCatalog.CHALLENGE_30_DAY_ID }
            .map { it.dayNumber }
            .toSet()

        val backupReminder = when {
            sessions.isEmpty() -> false
            prefs.lastBackupExportEpoch < 0L -> sessions.size >= 3
            else -> (todayEpoch - prefs.lastBackupExportEpoch) >= 14L
        }

        val recovery = RecoveryEngine.computeReadiness(
            sessions = sessions.map {
                com.repforge.app.domain.engine.AnalyticsSessionRow(
                    it.id, it.finishedAtMillis, it.dateEpochDay, it.totalReps, it.durationSeconds, it.mode
                )
            },
            todayEpochDay = todayEpoch,
            dailyGoal = prefs.dailyRepGoal
        )
        val streakRevival = RecoveryEngine.checkRedemptionEligibility(
            workoutEpochDays = sessions.map { it.dateEpochDay }.toSet(),
            todayEpochDay = todayEpoch,
            trainingDaysOfWeek = PlanProgressionEngine.trainingDaySlots(prefs.daysPerWeek),
            dailyGoal = prefs.dailyRepGoal,
            lastRevivalEpoch = prefs.lastStreakRevivalEpoch,
            bonusFreezeTokens = prefs.bonusFreezeTokens
        )

        MainUiState(
            isLoaded = true,
            prefs = prefs,
            userLevel = level,
            rankTitle = XpEngine.rankTitle(level),
            levelBandCurrent = XpEngine.levelBandCurrent(prefs.totalXp),
            levelBandTotal = XpEngine.levelBandTotal(prefs.totalXp),
            levelProgress = XpEngine.levelProgressFraction(prefs.totalXp),
            xpToNextLevel = XpEngine.xpToNextLevel(prefs.totalXp),
            todayReps = todayReps,
            sessions = sessions,
            allSets = sets,
            records = recordsMap,
            bestSingleSet = bestSet,
            planDays = planDays,
            currentPlanDay = currentDay,
            completed30DaySet = completed30,
            unlockedBadges = badges,
            unlockedBadgeTimes = badgeTimes,
            customTemplates = templates,
            recovery = recovery,
            streakRevival = streakRevival,
            streak = streak,
            progress = progress,
            dailyChallenge = ChallengeCatalog.dailyPushUpChallenge(today, prefs.maxPushUps),
            dailyChallengeDoneToday = prefs.lastDailyChallengeCompletedEpoch == todayEpoch,
            weeklyRoute = ChallengeCatalog.weeklyRouteSpec(prefs.maxPushUps, progress.thisWeekReps),
            restoredSession = repository.parseInProgressSession(prefs.inProgressSessionJson),
            shouldShowBackupReminder = backupReminder
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    fun completeOnboarding(assessment: OnboardingAssessment) {
        viewModelScope.launch {
            repository.completeOnboarding(assessment)
            ReminderScheduler.scheduleDaily(
                app,
                assessment.reminderEnabled,
                assessment.reminderHour,
                assessment.reminderMinute
            )
        }
    }

    fun startRoadTo100Day(day: RoadPlanDay) {
        val plan = if (day.isRestDay) {
            ActiveWorkoutPlan(
                title = "RECOVERY PUSH-UPS",
                subtitle = "Light movement on your rest day",
                mode = WorkoutMode.QUICK_PUSHUP,
                sets = listOf(PlannedSet(day.primaryExerciseId, 10, 45))
            )
        } else {
            ActiveWorkoutPlan(
                title = if (day.isMaxTest) "DAY ${day.dayNumber} MAX TEST" else "DAY ${day.dayNumber} TRAINING",
                subtitle = "${day.totalTarget} target push-ups",
                mode = if (day.isMaxTest) WorkoutMode.MAX_TEST else WorkoutMode.ROAD_TO_100,
                planDayNumber = day.dayNumber,
                isMaxTest = day.isMaxTest,
                sets = day.toPlannedSets()
            )
        }
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = plan
    }

    fun startQuickPushUps(target: Int = 0) {
        val safeTarget = if (target > 0) target else uiState.value.prefs.maxPushUps.coerceAtLeast(10)
        val plan = ActiveWorkoutPlan(
            title = "QUICK PUSH-UPS",
            subtitle = "Single open set • Target $safeTarget reps",
            mode = WorkoutMode.QUICK_PUSHUP,
            sets = listOf(PlannedSet(ExerciseCatalog.STANDARD_ID, safeTarget, 45))
        )
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = plan
    }

    fun startFormVariationPractice(variationName: String, target: Int = 10) {
        val safeTarget = target.coerceAtLeast(1)
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = variationName.uppercase(),
            subtitle = "Form practice • Strict push-up standard",
            mode = WorkoutMode.QUICK_PUSHUP,
            sets = listOf(PlannedSet(ExerciseCatalog.STANDARD_ID, safeTarget, 45))
        )
    }

    fun startDailyChallenge() {
        val daily = uiState.value.dailyChallenge
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = "DAILY: ${daily.title.uppercase()}",
            subtitle = "+${daily.bonusXp} XP BONUS",
            mode = WorkoutMode.DAILY_CHALLENGE,
            sets = daily.sets
        )
    }

    fun startWeeklyRouteSet() {
        val route = uiState.value.weeklyRoute
        val remaining = (route.targetReps - route.achievedReps).coerceAtLeast(10)
        val perSet = (uiState.value.prefs.maxPushUps * 0.7f).toInt().coerceIn(8, remaining)
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = "WEEKLY ROUTE SET",
            subtitle = "${route.achievedReps}/${route.targetReps} reps this week",
            mode = WorkoutMode.WEEKLY_ROUTE,
            sets = listOf(
                PlannedSet(ExerciseCatalog.STANDARD_ID, perSet, 50),
                PlannedSet(ExerciseCatalog.STANDARD_ID, perSet, 50)
            )
        )
    }

    fun start30DayChallenge(dayNumber: Int) {
        val target = ChallengeCatalog.targetFor30Day(dayNumber, uiState.value.prefs.maxPushUps)
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = "30-DAY • DAY $dayNumber",
            subtitle = "Target: $target push-ups",
            mode = WorkoutMode.CHALLENGE_30_DAY,
            challengeId = ChallengeCatalog.CHALLENGE_30_DAY_ID,
            challengeDayNumber = dayNumber,
            sets = listOf(PlannedSet(ExerciseCatalog.STANDARD_ID, target, 45))
        )
    }

    fun startGhostMode(customReps: Int = 0, customSeconds: Int = 0, label: String = "GHOST MODE") {
        val rec = uiState.value.records[ExerciseCatalog.STANDARD_ID]
        val ghostTarget = if (customReps > 0) customReps
        else rec?.bestSingleSet?.takeIf { it > 0 } ?: uiState.value.prefs.maxPushUps.coerceAtLeast(10)
        val ghostSeconds = if (customSeconds > 0) customSeconds
        else rec?.bestDurationForMaxSetSeconds?.takeIf { it > 5 } ?: 45
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = label,
            subtitle = "Beat $ghostTarget reps in ${ghostSeconds}s",
            mode = WorkoutMode.GHOST_MODE,
            ghostTargetReps = ghostTarget,
            ghostTargetSeconds = ghostSeconds,
            sets = listOf(PlannedSet(ExerciseCatalog.STANDARD_ID, ghostTarget + 1, 60))
        )
    }

    fun startMaxTestNow() {
        val goal = uiState.value.bestSingleSet + 2
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = "MAX TEST",
            subtitle = "One clean set to failure — beat $goal reps",
            mode = WorkoutMode.MAX_TEST,
            isMaxTest = true,
            sets = listOf(PlannedSet(ExerciseCatalog.STANDARD_ID, goal, 90))
        )
    }

    fun startEmom(repsPerRound: Int, rounds: Int) {
        val r = repsPerRound.coerceIn(2, 50)
        val n = rounds.coerceIn(2, 30)
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = "EMOM • ${r}×${n}",
            subtitle = "$r push-ups every minute on the minute",
            mode = WorkoutMode.EMOM,
            intervalSeconds = 60,
            sets = List(n) { PlannedSet(ExerciseCatalog.STANDARD_ID, r, 60) }
        )
    }

    fun startAmrap(durationSeconds: Int) {
        val dur = durationSeconds.coerceIn(60, 180)
        val mins = dur / 60
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = "AMRAP • $mins MIN",
            subtitle = "Maximum clean push-ups before 0:00",
            mode = WorkoutMode.AMRAP,
            countdownSeconds = dur,
            sets = listOf(PlannedSet(ExerciseCatalog.STANDARD_ID, uiState.value.bestSingleSet.coerceAtLeast(15), 0))
        )
    }

    fun startDeathByPushUps() {
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = "DEATH BY PUSH-UPS",
            subtitle = "Min 1 = 1 rep, Min 2 = 2… survive!",
            mode = WorkoutMode.DEATH_BY_PUSHUPS,
            intervalSeconds = 60,
            sets = (1..25).map { PlannedSet(ExerciseCatalog.STANDARD_ID, it, 60) }
        )
    }

    fun startBringSallyUp() {
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = "BRING SALLY UP",
            subtitle = "3-min tempo hold • obey DOWN & UP",
            mode = WorkoutMode.BRING_SALLY_UP,
            countdownSeconds = 180,
            sets = listOf(PlannedSet(ExerciseCatalog.STANDARD_ID, 18, 0))
        )
    }

    fun startDeckOfCards(cardCount: Int) {
        val count = cardCount.coerceIn(5, 52)
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = "DECK OF CARDS ($count)",
            subtitle = "Clear every card as fast as possible",
            mode = WorkoutMode.DECK_OF_CARDS,
            deckCardCount = count,
            sets = listOf(PlannedSet(ExerciseCatalog.STANDARD_ID, count * 8, 0))
        )
    }

    fun startPyramid(peak: Int) {
        val sets = ChallengeCatalog.buildPyramidSets(peak)
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = "PYRAMID TO $peak",
            subtitle = "1 → $peak → 1 • auto-scaling rest",
            mode = WorkoutMode.PYRAMID,
            sets = sets
        )
    }

    fun startWeekendBoss() {
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ChallengeCatalog.buildWeekendBossPlan(uiState.value.prefs.maxPushUps)
    }

    fun startStreakRevival() {
        val revival = uiState.value.streakRevival ?: return
        val half = (revival.targetReps / 2).coerceAtLeast(10)
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = "STREAK REVIVAL",
            subtitle = "Complete ${revival.targetReps} reps to save your ${revival.previousStreak}d streak",
            mode = WorkoutMode.STREAK_REVIVAL,
            sets = listOf(
                PlannedSet(ExerciseCatalog.STANDARD_ID, half, 60),
                PlannedSet(ExerciseCatalog.STANDARD_ID, revival.targetReps - half, 60)
            )
        )
    }

    fun startCustomTemplate(template: CustomTemplateEntity) {
        _restoreToResume.value = null
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = template.name.uppercase(),
            subtitle = "${template.setsList.sum()} target reps • ${template.restSeconds}s rest",
            mode = WorkoutMode.CUSTOM_TEMPLATE,
            sets = template.setsList.map { PlannedSet(ExerciseCatalog.STANDARD_ID, it, template.restSeconds) }
        )
    }

    fun saveCustomTemplate(name: String, sets: List<Int>, restSeconds: Int) {
        viewModelScope.launch {
            repository.saveCustomTemplate(name, sets, restSeconds)
            _statusMessage.value = "Saved template \"$name\"."
        }
    }

    fun deleteCustomTemplate(id: Long) {
        viewModelScope.launch { repository.deleteCustomTemplate(id) }
    }

    fun setSessionQualityTag(sessionId: Long, tag: String?) {
        viewModelScope.launch { repository.setSessionQualityTag(sessionId, tag) }
    }

    fun setGreaseTheGroove(
        enabled: Boolean,
        intervalHours: Int,
        startHour: Int,
        endHour: Int,
        repsPerSet: Int
    ) {
        viewModelScope.launch {
            repository.setGreaseTheGroove(enabled, intervalHours, startHour, endHour, repsPerSet)
            GreaseTheGrooveScheduler.scheduleNext(app, enabled, intervalHours, startHour, endHour)
            _statusMessage.value = if (enabled) {
                "Grease the Groove ON: $repsPerSet reps every ${intervalHours}h."
            } else "Grease the Groove turned off."
        }
    }

    fun sendTestGtgNotification() {
        GreaseTheGrooveScheduler.showGtgNotification(app, uiState.value.prefs.gtgRepsPerSet)
        _statusMessage.value = "Grease the Groove notification sent."
    }

    fun setSplit100Target(target: Int) {
        viewModelScope.launch { repository.setSplit100Target(target) }
    }

    fun setMetronome(enabled: Boolean, bpm: Int) {
        viewModelScope.launch { repository.setMetronome(enabled, bpm) }
    }

    fun setLeftHandedMode(enabled: Boolean) {
        viewModelScope.launch { repository.setLeftHandedMode(enabled) }
    }

    fun setHoldToFinish(enabled: Boolean) {
        viewModelScope.launch { repository.setHoldToFinish(enabled) }
    }

    fun setWarmUpEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setWarmUpEnabled(enabled) }
    }

    fun setWeeklyReportEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setWeeklyReportEnabled(enabled)
            WeeklyReportScheduler.scheduleNextSunday(app, enabled)
            _statusMessage.value = if (enabled) "Weekly Sunday report ON." else "Weekly report turned off."
        }
    }

    fun sendTestWeeklyReport() {
        viewModelScope.launch {
            WeeklyReportScheduler.showWeeklyReport(app)
            _statusMessage.value = "Weekly report notification sent."
        }
    }

    fun buyFreezeWithXp() {
        viewModelScope.launch {
            _statusMessage.value = repository.buyFreezeWithXp()
        }
    }

    fun resumeRestoredSession() {
        val restored = uiState.value.restoredSession ?: return
        _restoreToResume.value = restored
        _lastSummary.value = null
        _activeWorkout.value = ActiveWorkoutPlan(
            title = restored.planTitle,
            subtitle = restored.planSubtitle,
            mode = restored.mode,
            planDayNumber = restored.planDayNumber,
            challengeId = restored.challengeId,
            challengeDayNumber = restored.challengeDayNumber,
            isMaxTest = restored.isMaxTest,
            ghostTargetReps = restored.ghostTargetReps,
            ghostTargetSeconds = restored.ghostTargetSeconds,
            intervalSeconds = restored.intervalSeconds,
            countdownSeconds = restored.countdownSeconds,
            deckCardCount = restored.deckCardCount,
            sets = restored.sets
        )
    }

    fun discardRestoredSession() {
        viewModelScope.launch {
            repository.saveInProgressSession(null)
            _restoreToResume.value = null
        }
    }

    fun persistInProgress(session: InProgressSession?) {
        viewModelScope.launch { repository.saveInProgressSession(session) }
    }

    fun commitFinishedWorkout(
        plan: ActiveWorkoutPlan,
        startedAtMillis: Long,
        durationSeconds: Int,
        completedSets: List<CompletedSetSnapshot>
    ) {
        if (completedSets.sumOf { it.completed } <= 0) {
            viewModelScope.launch { repository.saveInProgressSession(null) }
            clearActiveWorkout()
            return
        }
        viewModelScope.launch {
            val summary = repository.finishWorkout(
                title = plan.title,
                mode = plan.mode,
                startedAtMillis = startedAtMillis,
                durationSeconds = durationSeconds,
                completedSets = completedSets,
                planDayNumber = plan.planDayNumber,
                challengeId = plan.challengeId,
                challengeDayNumber = plan.challengeDayNumber,
                isMaxTest = plan.isMaxTest,
                ghostTargetReps = plan.ghostTargetReps,
                countdownSeconds = plan.countdownSeconds,
                deckCardCount = plan.deckCardCount
            )
            _lastSummary.value = summary
            val p = uiState.value.prefs
            if (summary.newRecords.isNotEmpty() || summary.leveledUp) {
                feedbackHelper.celebration(p.hapticsEnabled, p.soundEnabled)
            } else {
                feedbackHelper.setComplete(p.hapticsEnabled, p.soundEnabled)
            }
        }
    }

    fun clearActiveWorkout() {
        _activeWorkout.value = null
        _restoreToResume.value = null
        _lastSummary.value = null
    }

    fun adjustPlan(action: String) {
        viewModelScope.launch {
            _statusMessage.value = repository.adjustPlanDifficulty(action)
        }
    }

    fun resetPath() {
        viewModelScope.launch {
            repository.resetPath()
            _statusMessage.value = "Plan path reset to Day 1."
        }
    }

    fun setDisplayName(name: String) {
        viewModelScope.launch { repository.setDisplayName(name) }
    }

    fun setHaptics(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun setSound(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun queueLaunchAction(action: String) {
        _pendingLaunchAction.value = action
    }

    fun consumeLaunchAction() {
        val action = _pendingLaunchAction.value ?: return
        _pendingLaunchAction.value = null
        val state = uiState.value
        if (!state.prefs.onboardingCompleted) return
        when (action) {
            RepForgeWidgetProvider.ACTION_QUICK_PUSHUP -> startQuickPushUps()
            RepForgeWidgetProvider.ACTION_TODAYS_PLAN -> {
                state.currentPlanDay?.let { startRoadTo100Day(it) } ?: startQuickPushUps()
            }
            RepForgeWidgetProvider.ACTION_GHOST_MODE -> startGhostMode()
        }
    }

    fun setVoiceCoach(enabled: Boolean) {
        viewModelScope.launch { repository.setVoiceCoachEnabled(enabled) }
    }

    fun setTempoPacer(enabled: Boolean) {
        viewModelScope.launch { repository.setTempoPacerEnabled(enabled) }
    }

    fun setProximityCalibration(cooldownMs: Int, dwellMs: Int) {
        viewModelScope.launch {
            repository.setProximityCalibration(cooldownMs, dwellMs)
            _statusMessage.value = "Sensor tuned: ${cooldownMs}ms cooldown, ${dwellMs}ms dwell."
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            _statusMessage.value = repository.deleteSession(sessionId)
        }
    }

    suspend fun exportCsv(): String = repository.exportCsv()

    fun setProximityDefault(enabled: Boolean) {
        viewModelScope.launch { repository.setProximityDefault(enabled) }
    }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.setReminder(enabled, hour, minute)
            ReminderScheduler.scheduleDaily(app, enabled, hour, minute)
            _statusMessage.value = if (enabled) "Reminder set for ${formatTime12Hour(hour, minute)} daily."
            else "Reminder turned off."
        }
    }

    fun setDailyRepGoal(goal: Int) {
        viewModelScope.launch { repository.setDailyRepGoal(goal) }
    }

    fun sendTestNotification() {
        NotificationHelper.showReminderNotification(
            app,
            title = "REPFORGE REMINDER",
            body = "Time to hit your daily push-ups. Keep your streak alive."
        )
        _statusMessage.value = "Test reminder sent."
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val res = repository.importBackupJson(json)
            _statusMessage.value = res.fold(
                onSuccess = { it },
                onFailure = { "Import failed: ${it.message ?: "invalid file"}" }
            )
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            ReminderScheduler.scheduleDaily(app, false, 19, 0)
            GreaseTheGrooveScheduler.scheduleNext(app, false, 2, 9, 19)
        }
    }

    fun showStatus(message: String) {
        _statusMessage.value = message
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        feedbackHelper.release()
        voiceCoach.shutdown()
    }
}
