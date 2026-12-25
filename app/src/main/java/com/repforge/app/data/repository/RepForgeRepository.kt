package com.repforge.app.data.repository

import androidx.room.withTransaction
import com.repforge.app.data.backup.BackupSerializer
import com.repforge.app.data.backup.RepForgeBackup
import com.repforge.app.data.local.ChallengeProgressEntity
import com.repforge.app.data.local.CustomTemplateEntity
import com.repforge.app.data.local.PersonalRecordEntity
import com.repforge.app.data.local.RepForgeDatabase
import com.repforge.app.data.local.RoadPlanDayEntity
import com.repforge.app.data.local.UnlockedBadgeEntity
import com.repforge.app.data.local.WorkoutSessionEntity
import com.repforge.app.data.local.WorkoutSetEntity
import com.repforge.app.data.prefs.UserPreferences
import com.repforge.app.data.prefs.UserPrefsData
import com.repforge.app.domain.engine.AnalyticsEngine
import com.repforge.app.domain.engine.AnalyticsSessionRow
import com.repforge.app.domain.engine.AnalyticsSetRow
import com.repforge.app.domain.engine.PlanProgressionEngine
import com.repforge.app.domain.engine.RoadPlanDay
import com.repforge.app.domain.engine.SmartRestEngine
import com.repforge.app.domain.engine.StreakEngine
import com.repforge.app.domain.engine.XpEngine
import com.repforge.app.domain.model.AdaptationOutcome
import com.repforge.app.domain.model.BadgeId
import com.repforge.app.domain.model.ChallengeCatalog
import com.repforge.app.domain.model.CompletedSetSnapshot
import com.repforge.app.domain.model.ExerciseCatalog
import com.repforge.app.domain.model.InProgressSession
import com.repforge.app.domain.model.OnboardingAssessment
import com.repforge.app.domain.model.WorkoutMode
import com.repforge.app.domain.model.WorkoutSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class RepForgeRepository(
    private val db: RepForgeDatabase,
    private val prefs: UserPreferences,
    private val onDataChanged: () -> Unit = {}
) {
    val prefsFlow: Flow<UserPrefsData> = prefs.prefsFlow
    val sessionsFlow: Flow<List<WorkoutSessionEntity>> = db.workoutDao().observeAllSessions()
    val setsFlow: Flow<List<WorkoutSetEntity>> = db.workoutDao().observeAllSets()
    val recordsFlow: Flow<List<PersonalRecordEntity>> = db.recordDao().observeAllRecords()
    val planDaysFlow: Flow<List<RoadPlanDay>> = db.roadPlanDao().observePlanDays()
        .map { list -> list.map { it.toDomain() } }
    val challengeProgressFlow: Flow<List<ChallengeProgressEntity>> = db.challengeDao().observeAllProgress()
    val unlockedBadgeEntitiesFlow: Flow<List<UnlockedBadgeEntity>> = db.badgeDao().observeAllBadges()
    val unlockedBadgesFlow: Flow<Set<BadgeId>> = unlockedBadgeEntitiesFlow
        .map { list ->
            list.mapNotNull { row -> runCatching { BadgeId.valueOf(row.badgeId) }.getOrNull() }.toSet()
        }
    val customTemplatesFlow: Flow<List<CustomTemplateEntity>> = db.customTemplateDao().observeAll()

    suspend fun getPrefsOnce(): UserPrefsData = prefs.getOnce()

    suspend fun completeOnboarding(assessment: OnboardingAssessment) {
        val startingLevel = PlanProgressionEngine.calculateStartingLevel(assessment)
        val startingXp = XpEngine.xpRequiredForLevel(startingLevel)
        val dailyGoal = PlanProgressionEngine.calculateDailyRepGoal(assessment)
        val generatedPlan = PlanProgressionEngine.generatePlan(
            maxPushUps = assessment.maxPushUps,
            daysPerWeek = assessment.daysPerWeek,
            scaleFactor = 1.0f
        )

        db.withTransaction {
            db.roadPlanDao().clearAll()
            db.roadPlanDao().upsertAll(generatedPlan.map { RoadPlanDayEntity.fromDomain(it) })
            db.recordDao().clearAll()
            if (assessment.maxPushUps > 0) {
                db.recordDao().upsert(
                    PersonalRecordEntity(
                        exerciseId = ExerciseCatalog.STANDARD_ID,
                        bestSingleSet = assessment.maxPushUps,
                        bestSessionTotal = assessment.maxPushUps,
                        bestDurationForMaxSetSeconds = 45,
                        achievedAtMillis = System.currentTimeMillis()
                    )
                )
            }
        }

        prefs.saveOnboarding(
            safetyAccepted = true,
            maxPushUps = assessment.maxPushUps,
            daysPerWeek = assessment.daysPerWeek,
            dailyRepGoal = dailyGoal,
            startingXp = startingXp,
            reminderEnabled = assessment.reminderEnabled,
            reminderHour = assessment.reminderHour,
            reminderMinute = assessment.reminderMinute
        )
        onDataChanged()
    }

    suspend fun adjustPlanDifficulty(action: String): String {
        val currentPrefs = prefs.getOnce()
        val days = db.roadPlanDao().getPlanDaysOnce().map { it.toDomain() }
        val (updatedDays, newScale, msg) = when (action) {
            "easier" -> Triple(
                PlanProgressionEngine.adjustRemainingDays(days, currentPrefs.currentPlanDayNumber, 0.85f),
                (currentPrefs.planScaleFactor * 0.85f).coerceAtLeast(0.6f),
                "Remaining steps eased by 15%."
            )
            "harder" -> Triple(
                PlanProgressionEngine.adjustRemainingDays(days, currentPrefs.currentPlanDayNumber, 1.12f),
                (currentPrefs.planScaleFactor * 1.12f).coerceAtMost(1.8f),
                "Remaining steps bumped up by 12%."
            )
            else -> {
                val fresh = PlanProgressionEngine.generatePlan(currentPrefs.maxPushUps, currentPrefs.daysPerWeek, 1.0f)
                val merged = days.map { old ->
                    if (old.isCompleted) old
                    else fresh.firstOrNull { it.dayNumber == old.dayNumber } ?: old
                }
                Triple(merged, 1.0f, "Plan rebalanced to your current max (${currentPrefs.maxPushUps} reps).")
            }
        }
        db.roadPlanDao().upsertAll(updatedDays.map { RoadPlanDayEntity.fromDomain(it) })
        prefs.setPlanScaleFactor(newScale)
        onDataChanged()
        return msg
    }

    suspend fun resetPath() {
        val currentPrefs = prefs.getOnce()
        val fresh = PlanProgressionEngine.generatePlan(currentPrefs.maxPushUps, currentPrefs.daysPerWeek, 1.0f)
        db.withTransaction {
            db.roadPlanDao().clearAll()
            db.roadPlanDao().upsertAll(fresh.map { RoadPlanDayEntity.fromDomain(it) })
        }
        prefs.resetPlanPointers()
        onDataChanged()
    }

    suspend fun saveInProgressSession(session: InProgressSession?) {
        prefs.saveInProgressSession(session)
    }

    fun parseInProgressSession(json: String): InProgressSession? = prefs.parseInProgressSession(json)

    suspend fun finishWorkout(
        title: String,
        mode: WorkoutMode,
        startedAtMillis: Long,
        durationSeconds: Int,
        completedSets: List<CompletedSetSnapshot>,
        planDayNumber: Int? = null,
        challengeId: String? = null,
        challengeDayNumber: Int? = null,
        isMaxTest: Boolean = false,
        ghostTargetReps: Int = 0,
        countdownSeconds: Int = 0,
        deckCardCount: Int = 0
    ): WorkoutSummary {
        val now = System.currentTimeMillis()
        val today = LocalDate.now()
        val epochDay = today.toEpochDay()
        val currentPrefs = prefs.getOnce()
        val existingTodaySessions = db.workoutDao().getAllSessionsOnce().any { it.dateEpochDay == epochDay }
        val isFirstSetToday = !existingTodaySessions
        val deckFullComplete = mode == WorkoutMode.DECK_OF_CARDS && deckCardCount > 0 && completedSets.size >= deckCardCount

        val totalReps = completedSets.sumOf { it.completed }
        if (totalReps <= 0) {
            prefs.saveInProgressSession(null)
            return WorkoutSummary(
                sessionId = 0L,
                title = title,
                mode = mode,
                totalReps = 0,
                durationSeconds = durationSeconds,
                xpEarned = 0,
                newLevel = XpEngine.levelFromXp(currentPrefs.totalXp),
                leveledUp = false,
                newRecords = emptyList(),
                newlyUnlockedBadges = emptyList(),
                streakAfter = 0,
                adaptationOutcome = AdaptationOutcome.NONE,
                adaptationNote = "No reps logged — session not saved."
            )
        }
        val ghostWon = if (mode == WorkoutMode.GHOST_MODE && ghostTargetReps > 0) {
            totalReps > ghostTargetReps
        } else null

        val newRecords = mutableListOf<String>()
        var adaptationOutcome = AdaptationOutcome.NONE
        var adaptationNote: String? = null
        var nextPlanDay: Int? = null
        var nextMisses: Int? = null
        var nextScale: Float? = null
        var updatedMaxPushUps: Int? = null
        var sessionId = 0L

        val oldLevel = XpEngine.levelFromXp(currentPrefs.totalXp)
        val xpBefore = currentPrefs.totalXp

        // Personal records (Push-ups)
        val bestSetInSession = completedSets.maxOfOrNull { it.completed } ?: 0
        val bestSetDuration = completedSets.firstOrNull { it.completed == bestSetInSession }?.durationSeconds ?: 0
        val exId = completedSets.firstOrNull()?.exerciseId ?: ExerciseCatalog.STANDARD_ID
        val existing = db.recordDao().getRecord(exId)
        val recordToSave = if (bestSetInSession > 0) {
            val beatSingle = existing == null || bestSetInSession > existing.bestSingleSet
            val beatTotal = existing == null || totalReps > existing.bestSessionTotal
            if (beatSingle && existing != null) {
                newRecords.add("Best set: $bestSetInSession reps (prev ${existing.bestSingleSet})")
            } else if (beatTotal && existing != null) {
                newRecords.add("Session total: $totalReps reps (prev ${existing.bestSessionTotal})")
            }
            if (beatSingle || beatTotal) {
                PersonalRecordEntity(
                    exerciseId = exId,
                    bestSingleSet = maxOf(bestSetInSession, existing?.bestSingleSet ?: 0),
                    bestSessionTotal = maxOf(totalReps, existing?.bestSessionTotal ?: 0),
                    bestDurationForMaxSetSeconds = if (beatSingle) bestSetDuration
                    else existing?.bestDurationForMaxSetSeconds ?: bestSetDuration,
                    achievedAtMillis = now
                )
            } else null
        } else null

        // Road to 100 adaptive update
        val updatedPlanEntities = mutableListOf<RoadPlanDayEntity>()
        if (mode == WorkoutMode.ROAD_TO_100 || (planDayNumber != null && isMaxTest)) {
            val targetDayNum = planDayNumber ?: currentPrefs.currentPlanDayNumber
            val currentDays = db.roadPlanDao().getPlanDaysOnce().map { it.toDomain() }
            val eval = PlanProgressionEngine.evaluateWorkout(
                days = currentDays,
                completedDayNumber = targetDayNum,
                achievedTotal = totalReps,
                currentConsecutiveMisses = currentPrefs.consecutiveMisses,
                currentScaleFactor = currentPrefs.planScaleFactor,
                daysPerWeek = currentPrefs.daysPerWeek
            )
            adaptationOutcome = eval.outcome
            adaptationNote = eval.note
            nextPlanDay = eval.nextDayNumber
            nextMisses = eval.consecutiveMissesAfter
            nextScale = eval.scaleFactorAfter
            if (eval.outcome == AdaptationOutcome.MAX_TEST_UPDATED && totalReps > 0) {
                updatedMaxPushUps = totalReps
            }
            updatedPlanEntities.addAll(eval.updatedDays.map { RoadPlanDayEntity.fromDomain(it) })
        } else if (mode == WorkoutMode.MAX_TEST && totalReps > 0) {
            updatedMaxPushUps = maxOf(currentPrefs.maxPushUps, totalReps)
        }

        val xpEarned = XpEngine.calculateSessionXp(
            completedSets = completedSets,
            mode = mode,
            newRecordCount = newRecords.size,
            ghostWon = ghostWon == true
        )
        val newTotalXp = currentPrefs.totalXp + xpEarned
        val newLevel = XpEngine.levelFromXp(newTotalXp)
        val leveledUp = newLevel > oldLevel

        db.withTransaction {
            sessionId = db.workoutDao().insertSession(
                WorkoutSessionEntity(
                    title = title,
                    mode = mode.name,
                    startedAtMillis = startedAtMillis,
                    finishedAtMillis = now,
                    dateEpochDay = epochDay,
                    durationSeconds = durationSeconds.coerceAtLeast(1),
                    totalReps = totalReps,
                    totalHoldSeconds = 0,
                    xpEarned = xpEarned,
                    planDayNumber = planDayNumber,
                    challengeId = challengeId,
                    challengeDayNumber = challengeDayNumber,
                    isMaxTest = isMaxTest,
                    ghostWon = ghostWon,
                    adaptationNote = if (deckFullComplete) "DECK_COMPLETE" else adaptationNote
                )
            )
            db.workoutDao().insertSets(
                completedSets.mapIndexed { idx, set ->
                    WorkoutSetEntity(
                        sessionId = sessionId,
                        dateEpochDay = epochDay,
                        exerciseId = set.exerciseId,
                        setIndex = idx,
                        target = set.target,
                        completed = set.completed,
                        durationSeconds = set.durationSeconds
                    )
                }
            )
            recordToSave?.let { db.recordDao().upsert(it) }
            if (updatedPlanEntities.isNotEmpty()) db.roadPlanDao().upsertAll(updatedPlanEntities)
            if (mode == WorkoutMode.CHALLENGE_30_DAY && challengeId != null && challengeDayNumber != null) {
                db.challengeDao().upsert(
                    ChallengeProgressEntity(challengeId, challengeDayNumber, now, totalReps)
                )
            }
        }

        val allSessions = db.workoutDao().getAllSessionsOnce()
        val allChallengeProgress = db.challengeDao().getAllProgressOnce()
        val existingBadges = db.badgeDao().getAllBadgesOnce().map { it.badgeId }.toSet()

        val streakResult = StreakEngine.computeStreak(
            workoutEpochDays = allSessions.map { it.dateEpochDay }.toSet(),
            todayEpochDay = epochDay,
            trainingDaysOfWeek = PlanProgressionEngine.trainingDaySlots(currentPrefs.daysPerWeek),
            startingFreezeTokens = (StreakEngine.INITIAL_FREEZE_TOKENS + currentPrefs.bonusFreezeTokens).coerceAtMost(StreakEngine.MAX_FREEZE_TOKENS)
        )

        val earnedBadges = XpEngine.evaluateUnlockedBadges(
            buildBadgeContext(allSessions, allChallengeProgress, streakResult.longestStreak)
        )

        val newBadges = earnedBadges.filter { !existingBadges.contains(it.name) }
        if (newBadges.isNotEmpty()) {
            db.badgeDao().insertAll(newBadges.map { UnlockedBadgeEntity(it.name, now) })
        }

        // Mode-specific bests & Streak Revival tracking
        var streakRevived = false
        if (deckFullComplete) {
            prefs.updateBestDeckSeconds(durationSeconds)
        }
        if (mode == WorkoutMode.AMRAP && countdownSeconds > 0) {
            prefs.updateBestAmrap(countdownSeconds, totalReps)
        }
        if (mode == WorkoutMode.STREAK_REVIVAL) {
            prefs.markStreakRevivalCompleted(epochDay)
            streakRevived = true
        }

        prefs.updateAfterWorkout(
            newTotalXp = newTotalXp,
            newPlanDayNumber = nextPlanDay,
            newConsecutiveMisses = nextMisses,
            newPlanScaleFactor = nextScale,
            newMaxPushUps = updatedMaxPushUps,
            freezeTokens = streakResult.freezeTokensRemaining,
            dailyChallengeEpochCompleted = if (mode == WorkoutMode.DAILY_CHALLENGE) epochDay else null
        )
        prefs.saveInProgressSession(null)
        onDataChanged()

        return WorkoutSummary(
            sessionId = sessionId,
            title = title,
            mode = mode,
            totalReps = totalReps,
            durationSeconds = durationSeconds,
            xpEarned = xpEarned,
            xpBefore = xpBefore,
            xpAfter = newTotalXp,
            oldLevel = oldLevel,
            newLevel = newLevel,
            leveledUp = leveledUp,
            newRecords = newRecords,
            newlyUnlockedBadges = newBadges,
            streakAfter = streakResult.currentStreak,
            isFirstSetToday = isFirstSetToday,
            adaptationOutcome = adaptationOutcome,
            adaptationNote = adaptationNote,
            ghostWon = ghostWon,
            streakRevived = streakRevived
        )
    }

    private fun buildBadgeContext(
        sessions: List<WorkoutSessionEntity>,
        challengeProgress: List<ChallengeProgressEntity>,
        longestStreak: Int
    ): XpEngine.BadgeContext = XpEngine.BadgeContext(
        totalWorkouts = sessions.size,
        totalReps = sessions.sumOf { it.totalReps },
        longestStreak = longestStreak,
        maxPushUpsInSingleSession = sessions.maxOfOrNull { it.totalReps } ?: 0,
        ghostWins = sessions.count { it.ghostWon == true },
        maxTestsCompleted = sessions.count { it.isMaxTest },
        completed30DayChallenge = challengeProgress.count {
            it.challengeId == ChallengeCatalog.CHALLENGE_30_DAY_ID
        } >= 30,
        weekendBossWins = sessions.count { it.mode == WorkoutMode.WEEKEND_BOSS.name },
        emomCompleted = sessions.count { it.mode == WorkoutMode.EMOM.name },
        amrapCompleted = sessions.count { it.mode == WorkoutMode.AMRAP.name },
        maxDeathByRound = sessions
            .filter { it.mode == WorkoutMode.DEATH_BY_PUSHUPS.name }
            .maxOfOrNull {
                // Triangular estimate or stored note: check completed sessions count directly
                val r = it.adaptationNote?.toIntOrNull() ?: 0
                if (r > 0) r else triangularRound(it.totalReps)
            } ?: 0,
        deckClearedCount = sessions.count {
            it.mode == WorkoutMode.DECK_OF_CARDS.name && it.adaptationNote == "DECK_COMPLETE"
        },
        sallyCompletedCount = sessions.count {
            it.mode == WorkoutMode.BRING_SALLY_UP.name && it.durationSeconds >= 170
        },
        pyramidCompletedCount = sessions.count { it.mode == WorkoutMode.PYRAMID.name },
        redemptionsCompleted = sessions.count { it.mode == WorkoutMode.STREAK_REVIVAL.name }
    )

    private fun triangularRound(totalReps: Int): Int {
        var r = 0
        var sum = 0
        while (sum + (r + 1) <= totalReps) {
            r += 1
            sum += r
        }
        return r
    }

    suspend fun setSessionQualityTag(sessionId: Long, tag: String?) {
        db.workoutDao().updateSessionQualityTag(sessionId, tag)
    }

    suspend fun saveCustomTemplate(name: String, sets: List<Int>, restSeconds: Int) {
        val cleanName = name.trim().ifBlank { "Custom Push-Ups" }
        val cleanSets = sets.filter { it > 0 }.ifEmpty { listOf(10, 10, 10) }
        db.customTemplateDao().upsert(
            CustomTemplateEntity(
                name = cleanName,
                setsCsv = cleanSets.joinToString(","),
                restSeconds = restSeconds.coerceIn(15, 180)
            )
        )
    }

    suspend fun deleteCustomTemplate(id: Long) {
        db.customTemplateDao().deleteById(id)
    }

    suspend fun setGreaseTheGroove(
        enabled: Boolean,
        intervalHours: Int,
        startHour: Int,
        endHour: Int,
        repsPerSet: Int
    ) = prefs.setGreaseTheGroove(enabled, intervalHours, startHour, endHour, repsPerSet)

    suspend fun setSplit100Target(target: Int) = prefs.setSplit100Target(target)

    suspend fun logQuickMicroSet(reps: Int, title: String = "GREASE THE GROOVE"): WorkoutSummary {
        val now = System.currentTimeMillis()
        val safeReps = reps.coerceAtLeast(1)
        return finishWorkout(
            title = title,
            mode = WorkoutMode.QUICK_PUSHUP,
            startedAtMillis = now - 25_000L,
            durationSeconds = 25,
            completedSets = listOf(CompletedSetSnapshot(0, ExerciseCatalog.STANDARD_ID, safeReps, safeReps, 25))
        )
    }

    suspend fun exportBackupJson(): String {
        val backup = RepForgeBackup(
            preferences = prefs.getOnce(),
            sessions = db.workoutDao().getAllSessionsOnce(),
            sets = db.workoutDao().getAllSetsOnce(),
            personalRecords = db.recordDao().getAllRecordsOnce(),
            roadPlanDays = db.roadPlanDao().getPlanDaysOnce(),
            challengeProgress = db.challengeDao().getAllProgressOnce(),
            unlockedBadges = db.badgeDao().getAllBadgesOnce(),
            customTemplates = db.customTemplateDao().getAllOnce()
        )
        prefs.setLastBackupExportEpoch(LocalDate.now().toEpochDay())
        return BackupSerializer.encode(backup)
    }

    suspend fun exportCsv(): String {
        val sessions = db.workoutDao().getAllSessionsOnce()
        val sets = db.workoutDao().getAllSetsOnce()
        return BackupSerializer.exportCsv(sessions, sets)
    }

    suspend fun deleteSession(sessionId: Long): String {
        val currentPrefs = prefs.getOnce()
        val existingSessions = db.workoutDao().getAllSessionsOnce()
        val target = existingSessions.firstOrNull { it.id == sessionId }
            ?: return "Session not found."

        db.withTransaction {
            db.workoutDao().deleteSessionById(sessionId)
            val remainingSessions = db.workoutDao().getAllSessionsOnce()
            val remainingSets = db.workoutDao().getAllSetsOnce()

            // Rebuild Personal Records cleanly from remaining sets + onboarding baseline max
            db.recordDao().clearAll()
            val bestSet = remainingSets.maxOfOrNull { it.completed } ?: 0
            val bestSession = remainingSessions.maxOfOrNull { it.totalReps } ?: 0
            val baseline = currentPrefs.maxPushUps
            val topSingle = maxOf(bestSet, baseline)
            val topSession = maxOf(bestSession, baseline)
            if (topSingle > 0 || topSession > 0) {
                val dur = remainingSets.firstOrNull { it.completed == bestSet }?.durationSeconds ?: 45
                db.recordDao().upsert(
                    PersonalRecordEntity(
                        exerciseId = ExerciseCatalog.STANDARD_ID,
                        bestSingleSet = topSingle,
                        bestSessionTotal = topSession,
                        bestDurationForMaxSetSeconds = dur,
                        achievedAtMillis = remainingSessions.maxOfOrNull { it.finishedAtMillis }
                            ?: System.currentTimeMillis()
                    )
                )
            }

            // Recompute badges cleanly
            val startFreezes = (StreakEngine.INITIAL_FREEZE_TOKENS + currentPrefs.bonusFreezeTokens)
                .coerceAtMost(StreakEngine.MAX_FREEZE_TOKENS)
            val streakAfter = StreakEngine.computeStreak(
                workoutEpochDays = remainingSessions.map { it.dateEpochDay }.toSet(),
                todayEpochDay = LocalDate.now().toEpochDay(),
                trainingDaysOfWeek = PlanProgressionEngine.trainingDaySlots(currentPrefs.daysPerWeek),
                startingFreezeTokens = startFreezes
            )
            val chalProgress = db.challengeDao().getAllProgressOnce()
            val validBadges = XpEngine.evaluateUnlockedBadges(
                buildBadgeContext(remainingSessions, chalProgress, streakAfter.longestStreak)
            )
            db.badgeDao().clearAll()
            if (validBadges.isNotEmpty()) {
                val now = System.currentTimeMillis()
                db.badgeDao().insertAll(validBadges.map { UnlockedBadgeEntity(it.name, now) })
            }
        }

        val updatedSessions = db.workoutDao().getAllSessionsOnce()
        val updatedStreak = StreakEngine.computeStreak(
            workoutEpochDays = updatedSessions.map { it.dateEpochDay }.toSet(),
            todayEpochDay = LocalDate.now().toEpochDay(),
            trainingDaysOfWeek = PlanProgressionEngine.trainingDaySlots(currentPrefs.daysPerWeek),
            startingFreezeTokens = (StreakEngine.INITIAL_FREEZE_TOKENS + currentPrefs.bonusFreezeTokens)
                .coerceAtMost(StreakEngine.MAX_FREEZE_TOKENS)
        )
        val newXp = (currentPrefs.totalXp - target.xpEarned).coerceAtLeast(0)
        prefs.updateAfterWorkout(
            newTotalXp = newXp,
            freezeTokens = updatedStreak.freezeTokensRemaining
        )
        onDataChanged()
        return "Deleted \"${target.title}\" (${target.totalReps} reps). Stats updated."
    }

    suspend fun importBackupJson(json: String): Result<String> {
        val backup = BackupSerializer.decode(json).getOrElse { return Result.failure(it) }
        db.withTransaction {
            db.workoutDao().clearSessions()
            db.recordDao().clearAll()
            db.roadPlanDao().clearAll()
            db.challengeDao().clearAll()
            db.badgeDao().clearAll()
            db.customTemplateDao().clearAll()

            backup.sessions.forEach { db.workoutDao().upsertSessionRaw(it) }
            if (backup.sets.isNotEmpty()) db.workoutDao().upsertSetsRaw(backup.sets)
            if (backup.personalRecords.isNotEmpty()) db.recordDao().upsertAll(backup.personalRecords)
            if (backup.roadPlanDays.isNotEmpty()) db.roadPlanDao().upsertAll(backup.roadPlanDays)
            if (backup.challengeProgress.isNotEmpty()) db.challengeDao().upsertAll(backup.challengeProgress)
            if (backup.unlockedBadges.isNotEmpty()) db.badgeDao().insertAll(backup.unlockedBadges)
            backup.customTemplates?.takeIf { it.isNotEmpty() }?.let { db.customTemplateDao().upsertAll(it) }
        }
        prefs.restoreFromBackup(backup.preferences)
        onDataChanged()
        return Result.success("Restored ${backup.sessions.size} workouts.")
    }

    suspend fun resetAllData() {
        db.withTransaction {
            db.workoutDao().clearSessions()
            db.recordDao().clearAll()
            db.roadPlanDao().clearAll()
            db.challengeDao().clearAll()
            db.badgeDao().clearAll()
            db.customTemplateDao().clearAll()
        }
        prefs.resetAll()
        onDataChanged()
    }

    suspend fun setDisplayName(name: String) = prefs.setDisplayName(name)
    suspend fun setHapticsEnabled(enabled: Boolean) = prefs.setHapticsEnabled(enabled)
    suspend fun setSoundEnabled(enabled: Boolean) = prefs.setSoundEnabled(enabled)
    suspend fun setProximityDefault(enabled: Boolean) = prefs.setProximityDefault(enabled)
    suspend fun setVoiceCoachEnabled(enabled: Boolean) = prefs.setVoiceCoachEnabled(enabled)
    suspend fun setTempoPacerEnabled(enabled: Boolean) = prefs.setTempoPacerEnabled(enabled)
    suspend fun setProximityCalibration(cooldownMs: Int, dwellMs: Int) =
        prefs.setProximityCalibration(cooldownMs, dwellMs)
    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) = prefs.setReminder(enabled, hour, minute)
    suspend fun setDailyRepGoal(goal: Int) {
        prefs.setDailyRepGoal(goal)
        onDataChanged()
    }

    suspend fun setMetronome(enabled: Boolean, bpm: Int) = prefs.setMetronome(enabled, bpm)
    suspend fun setLeftHandedMode(enabled: Boolean) = prefs.setLeftHandedMode(enabled)
    suspend fun setHoldToFinish(enabled: Boolean) = prefs.setHoldToFinish(enabled)
    suspend fun setWarmUpEnabled(enabled: Boolean) = prefs.setWarmUpEnabled(enabled)
    suspend fun setWeeklyReportEnabled(enabled: Boolean) = prefs.setWeeklyReportEnabled(enabled)

    suspend fun buyFreezeWithXp(): String {
        val p = prefs.getOnce()
        val streak = StreakEngine.computeStreak(
            workoutEpochDays = db.workoutDao().getAllSessionsOnce().map { it.dateEpochDay }.toSet(),
            todayEpochDay = LocalDate.now().toEpochDay(),
            trainingDaysOfWeek = PlanProgressionEngine.trainingDaySlots(p.daysPerWeek),
            startingFreezeTokens = (StreakEngine.INITIAL_FREEZE_TOKENS + p.bonusFreezeTokens).coerceAtMost(StreakEngine.MAX_FREEZE_TOKENS)
        )
        if (streak.freezeTokensRemaining >= StreakEngine.MAX_FREEZE_TOKENS) {
            return "You already hold the maximum (${StreakEngine.MAX_FREEZE_TOKENS}) streak freezes."
        }
        if (p.totalXp < SmartRestEngine.FREEZE_COST_XP) {
            return "Need ${SmartRestEngine.FREEZE_COST_XP} XP to buy a streak freeze."
        }
        val ok = prefs.buyFreezeWithXp(SmartRestEngine.FREEZE_COST_XP)
        if (ok) onDataChanged()
        return if (ok) "Bought +1 streak freeze for ${SmartRestEngine.FREEZE_COST_XP} XP!"
        else "Could not purchase freeze token."
    }

    fun buildAnalytics(
        sessions: List<WorkoutSessionEntity>,
        sets: List<WorkoutSetEntity>,
        daysPerWeek: Int,
        freezeTokens: Int
    ) = run {
        val today = LocalDate.now()
        val streak = StreakEngine.computeStreak(
            workoutEpochDays = sessions.map { it.dateEpochDay }.toSet(),
            todayEpochDay = today.toEpochDay(),
            trainingDaysOfWeek = PlanProgressionEngine.trainingDaySlots(daysPerWeek),
            startingFreezeTokens = (StreakEngine.INITIAL_FREEZE_TOKENS + freezeTokens).coerceAtMost(StreakEngine.MAX_FREEZE_TOKENS)
        )
        AnalyticsEngine.buildProgressSnapshot(
            sessions = sessions.map {
                AnalyticsSessionRow(it.id, it.finishedAtMillis, it.dateEpochDay, it.totalReps, it.durationSeconds, it.mode)
            },
            sets = sets.map {
                AnalyticsSetRow(it.sessionId, it.dateEpochDay, it.completed)
            },
            today = today,
            currentStreak = streak.currentStreak,
            longestStreak = streak.longestStreak
        ) to streak
    }
}
