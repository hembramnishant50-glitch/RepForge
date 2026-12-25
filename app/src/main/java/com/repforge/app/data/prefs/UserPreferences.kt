package com.repforge.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.repforge.app.domain.model.InProgressSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "repforge_prefs")

data class UserPrefsData(
    val onboardingCompleted: Boolean = false,
    val safetyAccepted: Boolean = false,
    val displayName: String = "Athlete",
    val maxPushUps: Int = 10,
    val daysPerWeek: Int = 4,
    val dailyRepGoal: Int = 25,
    val totalXp: Int = 0,
    val currentPlanDayNumber: Int = 1,
    val consecutiveMisses: Int = 0,
    val planScaleFactor: Float = 1.0f,
    val freezeTokens: Int = 1,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val voiceCoachEnabled: Boolean = false,
    val tempoPacerEnabled: Boolean = false,
    val proximityDefaultEnabled: Boolean = false,
    val proximityCooldownMs: Int = 550,
    val proximityDwellMs: Int = 120,
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
    val lastDailyChallengeCompletedEpoch: Long = -1L,
    val lastBackupExportEpoch: Long = -1L,
    val inProgressSessionJson: String = "",
    // Grease the Groove daytime micro-sets
    val gtgEnabled: Boolean = false,
    val gtgIntervalHours: Int = 2,
    val gtgStartHour: Int = 9,
    val gtgEndHour: Int = 19,
    val gtgRepsPerSet: Int = 8,
    // Challenge preferences & records
    val split100Target: Int = 100,
    val bestDeckSeconds: Int = 0,
    val bestAmrap60: Int = 0,
    val bestAmrap120: Int = 0,
    val bestAmrap180: Int = 0,
    val lastStreakRevivalEpoch: Long = -1L,
    // v1.1.0 workout controls & reports
    val metronomeEnabled: Boolean = false,
    val metronomeBpm: Int = 60,
    val leftHandedMode: Boolean = false,
    val holdToFinishEnabled: Boolean = false,
    val warmUpEnabled: Boolean = true,
    val weeklyReportEnabled: Boolean = true,
    val bonusFreezeTokens: Int = 0
)

class UserPreferences(private val context: Context) {

    private val gson = Gson()

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SAFETY_ACCEPTED = booleanPreferencesKey("safety_accepted")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val MAX_PUSH_UPS = intPreferencesKey("max_push_ups")
        val DAYS_PER_WEEK = intPreferencesKey("days_per_week")
        val DAILY_REP_GOAL = intPreferencesKey("daily_rep_goal")
        val TOTAL_XP = intPreferencesKey("total_xp")
        val CURRENT_PLAN_DAY = intPreferencesKey("current_plan_day")
        val CONSECUTIVE_MISSES = intPreferencesKey("consecutive_misses")
        val PLAN_SCALE_FACTOR = floatPreferencesKey("plan_scale_factor")
        val FREEZE_TOKENS = intPreferencesKey("freeze_tokens")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VOICE_COACH_ENABLED = booleanPreferencesKey("voice_coach_enabled")
        val TEMPO_PACER_ENABLED = booleanPreferencesKey("tempo_pacer_enabled")
        val PROXIMITY_DEFAULT = booleanPreferencesKey("proximity_default")
        val PROXIMITY_COOLDOWN_MS = intPreferencesKey("proximity_cooldown_ms")
        val PROXIMITY_DWELL_MS = intPreferencesKey("proximity_dwell_ms")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val LAST_DAILY_EPOCH = longPreferencesKey("last_daily_epoch")
        val LAST_BACKUP_EPOCH = longPreferencesKey("last_backup_epoch")
        val IN_PROGRESS_SESSION = stringPreferencesKey("in_progress_session_json")
        val GTG_ENABLED = booleanPreferencesKey("gtg_enabled")
        val GTG_INTERVAL_HOURS = intPreferencesKey("gtg_interval_hours")
        val GTG_START_HOUR = intPreferencesKey("gtg_start_hour")
        val GTG_END_HOUR = intPreferencesKey("gtg_end_hour")
        val GTG_REPS_PER_SET = intPreferencesKey("gtg_reps_per_set")
        val SPLIT_100_TARGET = intPreferencesKey("split_100_target")
        val BEST_DECK_SECONDS = intPreferencesKey("best_deck_seconds")
        val BEST_AMRAP_60 = intPreferencesKey("best_amrap_60")
        val BEST_AMRAP_120 = intPreferencesKey("best_amrap_120")
        val BEST_AMRAP_180 = intPreferencesKey("best_amrap_180")
        val LAST_REVIVAL_EPOCH = longPreferencesKey("last_streak_revival_epoch")
        val METRONOME_ENABLED = booleanPreferencesKey("metronome_enabled")
        val METRONOME_BPM = intPreferencesKey("metronome_bpm")
        val LEFT_HANDED_MODE = booleanPreferencesKey("left_handed_mode")
        val HOLD_TO_FINISH = booleanPreferencesKey("hold_to_finish")
        val WARM_UP_ENABLED = booleanPreferencesKey("warm_up_enabled")
        val WEEKLY_REPORT_ENABLED = booleanPreferencesKey("weekly_report_enabled")
        val BONUS_FREEZE_TOKENS = intPreferencesKey("bonus_freeze_tokens")
    }

    val prefsFlow: Flow<UserPrefsData> = context.dataStore.data.map { p ->
        UserPrefsData(
            onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: false,
            safetyAccepted = p[Keys.SAFETY_ACCEPTED] ?: false,
            displayName = p[Keys.DISPLAY_NAME] ?: "Athlete",
            maxPushUps = p[Keys.MAX_PUSH_UPS] ?: 10,
            daysPerWeek = p[Keys.DAYS_PER_WEEK] ?: 4,
            dailyRepGoal = p[Keys.DAILY_REP_GOAL] ?: 25,
            totalXp = p[Keys.TOTAL_XP] ?: 0,
            currentPlanDayNumber = p[Keys.CURRENT_PLAN_DAY] ?: 1,
            consecutiveMisses = p[Keys.CONSECUTIVE_MISSES] ?: 0,
            planScaleFactor = p[Keys.PLAN_SCALE_FACTOR] ?: 1.0f,
            freezeTokens = p[Keys.FREEZE_TOKENS] ?: 1,
            hapticsEnabled = p[Keys.HAPTICS_ENABLED] ?: true,
            soundEnabled = p[Keys.SOUND_ENABLED] ?: true,
            voiceCoachEnabled = p[Keys.VOICE_COACH_ENABLED] ?: false,
            tempoPacerEnabled = p[Keys.TEMPO_PACER_ENABLED] ?: false,
            proximityDefaultEnabled = p[Keys.PROXIMITY_DEFAULT] ?: false,
            proximityCooldownMs = p[Keys.PROXIMITY_COOLDOWN_MS] ?: 550,
            proximityDwellMs = p[Keys.PROXIMITY_DWELL_MS] ?: 120,
            reminderEnabled = p[Keys.REMINDER_ENABLED] ?: true,
            reminderHour = p[Keys.REMINDER_HOUR] ?: 19,
            reminderMinute = p[Keys.REMINDER_MINUTE] ?: 0,
            lastDailyChallengeCompletedEpoch = p[Keys.LAST_DAILY_EPOCH] ?: -1L,
            lastBackupExportEpoch = p[Keys.LAST_BACKUP_EPOCH] ?: -1L,
            inProgressSessionJson = p[Keys.IN_PROGRESS_SESSION] ?: "",
            gtgEnabled = p[Keys.GTG_ENABLED] ?: false,
            gtgIntervalHours = p[Keys.GTG_INTERVAL_HOURS] ?: 2,
            gtgStartHour = p[Keys.GTG_START_HOUR] ?: 9,
            gtgEndHour = p[Keys.GTG_END_HOUR] ?: 19,
            gtgRepsPerSet = p[Keys.GTG_REPS_PER_SET] ?: 8,
            split100Target = p[Keys.SPLIT_100_TARGET] ?: 100,
            bestDeckSeconds = p[Keys.BEST_DECK_SECONDS] ?: 0,
            bestAmrap60 = p[Keys.BEST_AMRAP_60] ?: 0,
            bestAmrap120 = p[Keys.BEST_AMRAP_120] ?: 0,
            bestAmrap180 = p[Keys.BEST_AMRAP_180] ?: 0,
            lastStreakRevivalEpoch = p[Keys.LAST_REVIVAL_EPOCH] ?: -1L,
            metronomeEnabled = p[Keys.METRONOME_ENABLED] ?: false,
            metronomeBpm = p[Keys.METRONOME_BPM] ?: 60,
            leftHandedMode = p[Keys.LEFT_HANDED_MODE] ?: false,
            holdToFinishEnabled = p[Keys.HOLD_TO_FINISH] ?: false,
            warmUpEnabled = p[Keys.WARM_UP_ENABLED] ?: true,
            weeklyReportEnabled = p[Keys.WEEKLY_REPORT_ENABLED] ?: true,
            bonusFreezeTokens = p[Keys.BONUS_FREEZE_TOKENS] ?: 0
        )
    }

    suspend fun getOnce(): UserPrefsData = prefsFlow.first()

    suspend fun saveOnboarding(
        safetyAccepted: Boolean,
        maxPushUps: Int,
        daysPerWeek: Int,
        dailyRepGoal: Int,
        startingXp: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) {
        context.dataStore.edit { p ->
            p[Keys.SAFETY_ACCEPTED] = safetyAccepted
            p[Keys.ONBOARDING_COMPLETED] = true
            p[Keys.MAX_PUSH_UPS] = maxPushUps
            p[Keys.DAYS_PER_WEEK] = daysPerWeek.coerceIn(2, 6)
            p[Keys.DAILY_REP_GOAL] = dailyRepGoal.coerceAtLeast(10)
            p[Keys.TOTAL_XP] = startingXp
            p[Keys.CURRENT_PLAN_DAY] = 1
            p[Keys.CONSECUTIVE_MISSES] = 0
            p[Keys.PLAN_SCALE_FACTOR] = 1.0f
            p[Keys.FREEZE_TOKENS] = 1
            p[Keys.REMINDER_ENABLED] = reminderEnabled
            p[Keys.REMINDER_HOUR] = reminderHour
            p[Keys.REMINDER_MINUTE] = reminderMinute
        }
    }

    suspend fun updateAfterWorkout(
        newTotalXp: Int,
        newPlanDayNumber: Int? = null,
        newConsecutiveMisses: Int? = null,
        newPlanScaleFactor: Float? = null,
        newMaxPushUps: Int? = null,
        freezeTokens: Int? = null,
        dailyChallengeEpochCompleted: Long? = null
    ) {
        context.dataStore.edit { p ->
            p[Keys.TOTAL_XP] = newTotalXp
            newPlanDayNumber?.let { p[Keys.CURRENT_PLAN_DAY] = it }
            newConsecutiveMisses?.let { p[Keys.CONSECUTIVE_MISSES] = it }
            newPlanScaleFactor?.let { p[Keys.PLAN_SCALE_FACTOR] = it }
            newMaxPushUps?.let { p[Keys.MAX_PUSH_UPS] = it }
            freezeTokens?.let { p[Keys.FREEZE_TOKENS] = it }
            dailyChallengeEpochCompleted?.let { p[Keys.LAST_DAILY_EPOCH] = it }
        }
    }

    suspend fun setPlanScaleFactor(scale: Float) {
        context.dataStore.edit { it[Keys.PLAN_SCALE_FACTOR] = scale.coerceIn(0.6f, 1.8f) }
    }

    suspend fun resetPlanPointers() {
        context.dataStore.edit { p ->
            p[Keys.CURRENT_PLAN_DAY] = 1
            p[Keys.CONSECUTIVE_MISSES] = 0
            p[Keys.PLAN_SCALE_FACTOR] = 1.0f
        }
    }

    suspend fun setDisplayName(name: String) {
        context.dataStore.edit { it[Keys.DISPLAY_NAME] = name.trim().ifBlank { "Athlete" } }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setProximityDefault(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PROXIMITY_DEFAULT] = enabled }
    }

    suspend fun setVoiceCoachEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOICE_COACH_ENABLED] = enabled }
    }

    suspend fun setTempoPacerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TEMPO_PACER_ENABLED] = enabled }
    }

    suspend fun setProximityCalibration(cooldownMs: Int, dwellMs: Int) {
        context.dataStore.edit { p ->
            p[Keys.PROXIMITY_COOLDOWN_MS] = cooldownMs.coerceIn(400, 1000)
            p[Keys.PROXIMITY_DWELL_MS] = dwellMs.coerceIn(60, 300)
        }
    }

    suspend fun setLastBackupExportEpoch(epochDay: Long) {
        context.dataStore.edit { it[Keys.LAST_BACKUP_EPOCH] = epochDay }
    }

    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit { p ->
            p[Keys.REMINDER_ENABLED] = enabled
            p[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            p[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setDailyRepGoal(goal: Int) {
        context.dataStore.edit { it[Keys.DAILY_REP_GOAL] = goal.coerceIn(10, 500) }
    }

    suspend fun setGreaseTheGroove(
        enabled: Boolean,
        intervalHours: Int,
        startHour: Int,
        endHour: Int,
        repsPerSet: Int
    ) {
        context.dataStore.edit { p ->
            p[Keys.GTG_ENABLED] = enabled
            p[Keys.GTG_INTERVAL_HOURS] = intervalHours.coerceIn(1, 6)
            p[Keys.GTG_START_HOUR] = startHour.coerceIn(5, 21)
            p[Keys.GTG_END_HOUR] = endHour.coerceIn(startHour + 1, 23)
            p[Keys.GTG_REPS_PER_SET] = repsPerSet.coerceIn(3, 50)
        }
    }

    suspend fun setSplit100Target(target: Int) {
        context.dataStore.edit { it[Keys.SPLIT_100_TARGET] = target.coerceIn(50, 300) }
    }

    suspend fun updateBestDeckSeconds(seconds: Int) {
        context.dataStore.edit { p ->
            val prev = p[Keys.BEST_DECK_SECONDS] ?: 0
            if (seconds > 0 && (prev == 0 || seconds < prev)) {
                p[Keys.BEST_DECK_SECONDS] = seconds
            }
        }
    }

    suspend fun updateBestAmrap(durationSeconds: Int, reps: Int) {
        context.dataStore.edit { p ->
            val key = when (durationSeconds) {
                60 -> Keys.BEST_AMRAP_60
                120 -> Keys.BEST_AMRAP_120
                else -> Keys.BEST_AMRAP_180
            }
            if (reps > (p[key] ?: 0)) p[key] = reps
        }
    }

    suspend fun markStreakRevivalCompleted(epochDay: Long) {
        context.dataStore.edit { it[Keys.LAST_REVIVAL_EPOCH] = epochDay }
    }

    suspend fun setMetronome(enabled: Boolean, bpm: Int) {
        context.dataStore.edit { p ->
            p[Keys.METRONOME_ENABLED] = enabled
            p[Keys.METRONOME_BPM] = bpm.coerceIn(40, 100)
        }
    }

    suspend fun setLeftHandedMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LEFT_HANDED_MODE] = enabled }
    }

    suspend fun setHoldToFinish(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HOLD_TO_FINISH] = enabled }
    }

    suspend fun setWarmUpEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WARM_UP_ENABLED] = enabled }
    }

    suspend fun setWeeklyReportEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WEEKLY_REPORT_ENABLED] = enabled }
    }

    suspend fun buyFreezeWithXp(costXp: Int): Boolean {
        var bought = false
        context.dataStore.edit { p ->
            val currentXp = p[Keys.TOTAL_XP] ?: 0
            val currentBonus = p[Keys.BONUS_FREEZE_TOKENS] ?: 0
            if (currentXp >= costXp && currentBonus < 3) {
                p[Keys.TOTAL_XP] = currentXp - costXp
                p[Keys.BONUS_FREEZE_TOKENS] = currentBonus + 1
                bought = true
            }
        }
        return bought
    }

    suspend fun saveInProgressSession(session: InProgressSession?) {
        val encoded = if (session == null) "" else gson.toJson(session)
        context.dataStore.edit { it[Keys.IN_PROGRESS_SESSION] = encoded }
    }

    fun parseInProgressSession(json: String): InProgressSession? {
        if (json.isBlank()) return null
        return runCatching { gson.fromJson(json, InProgressSession::class.java) }.getOrNull()
    }

    suspend fun restoreFromBackup(data: UserPrefsData) {
        context.dataStore.edit { p ->
            p[Keys.ONBOARDING_COMPLETED] = data.onboardingCompleted
            p[Keys.SAFETY_ACCEPTED] = data.safetyAccepted
            p[Keys.DISPLAY_NAME] = data.displayName
            p[Keys.MAX_PUSH_UPS] = data.maxPushUps
            p[Keys.DAYS_PER_WEEK] = data.daysPerWeek
            p[Keys.DAILY_REP_GOAL] = data.dailyRepGoal
            p[Keys.TOTAL_XP] = data.totalXp
            p[Keys.CURRENT_PLAN_DAY] = data.currentPlanDayNumber
            p[Keys.CONSECUTIVE_MISSES] = data.consecutiveMisses
            p[Keys.PLAN_SCALE_FACTOR] = data.planScaleFactor
            p[Keys.FREEZE_TOKENS] = data.freezeTokens
            p[Keys.HAPTICS_ENABLED] = data.hapticsEnabled
            p[Keys.SOUND_ENABLED] = data.soundEnabled
            p[Keys.VOICE_COACH_ENABLED] = data.voiceCoachEnabled
            p[Keys.TEMPO_PACER_ENABLED] = data.tempoPacerEnabled
            p[Keys.PROXIMITY_DEFAULT] = data.proximityDefaultEnabled
            p[Keys.PROXIMITY_COOLDOWN_MS] = data.proximityCooldownMs
            p[Keys.PROXIMITY_DWELL_MS] = data.proximityDwellMs
            p[Keys.REMINDER_ENABLED] = data.reminderEnabled
            p[Keys.REMINDER_HOUR] = data.reminderHour
            p[Keys.REMINDER_MINUTE] = data.reminderMinute
            p[Keys.LAST_DAILY_EPOCH] = data.lastDailyChallengeCompletedEpoch
            p[Keys.LAST_BACKUP_EPOCH] = data.lastBackupExportEpoch
            p[Keys.IN_PROGRESS_SESSION] = ""
            p[Keys.GTG_ENABLED] = data.gtgEnabled
            p[Keys.GTG_INTERVAL_HOURS] = data.gtgIntervalHours
            p[Keys.GTG_START_HOUR] = data.gtgStartHour
            p[Keys.GTG_END_HOUR] = data.gtgEndHour
            p[Keys.GTG_REPS_PER_SET] = data.gtgRepsPerSet
            p[Keys.SPLIT_100_TARGET] = data.split100Target
            p[Keys.BEST_DECK_SECONDS] = data.bestDeckSeconds
            p[Keys.BEST_AMRAP_60] = data.bestAmrap60
            p[Keys.BEST_AMRAP_120] = data.bestAmrap120
            p[Keys.BEST_AMRAP_180] = data.bestAmrap180
            p[Keys.LAST_REVIVAL_EPOCH] = data.lastStreakRevivalEpoch
            p[Keys.METRONOME_ENABLED] = data.metronomeEnabled
            p[Keys.METRONOME_BPM] = data.metronomeBpm
            p[Keys.LEFT_HANDED_MODE] = data.leftHandedMode
            p[Keys.HOLD_TO_FINISH] = data.holdToFinishEnabled
            p[Keys.WARM_UP_ENABLED] = data.warmUpEnabled
            p[Keys.WEEKLY_REPORT_ENABLED] = data.weeklyReportEnabled
            p[Keys.BONUS_FREEZE_TOKENS] = data.bonusFreezeTokens
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }
}
