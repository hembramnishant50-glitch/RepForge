package com.repforge.app.data.backup

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.repforge.app.data.local.ChallengeProgressEntity
import com.repforge.app.data.local.CustomTemplateEntity
import com.repforge.app.data.local.PersonalRecordEntity
import com.repforge.app.data.local.RoadPlanDayEntity
import com.repforge.app.data.local.UnlockedBadgeEntity
import com.repforge.app.data.local.WorkoutSessionEntity
import com.repforge.app.data.local.WorkoutSetEntity
import com.repforge.app.data.prefs.UserPrefsData
import com.repforge.app.domain.engine.XpEngine
import java.time.LocalDate

data class RepForgeBackup(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val app: String = "RepForge",
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val preferences: UserPrefsData,
    val sessions: List<WorkoutSessionEntity>,
    val sets: List<WorkoutSetEntity>,
    val personalRecords: List<PersonalRecordEntity>,
    val roadPlanDays: List<RoadPlanDayEntity>,
    val challengeProgress: List<ChallengeProgressEntity>,
    val unlockedBadges: List<UnlockedBadgeEntity>,
    val customTemplates: List<CustomTemplateEntity>? = null
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}

data class BackupPreviewSummary(
    val planDaysCount: Int,
    val workoutsCount: Int,
    val totalReps: Int,
    val level: Int,
    val badgesCount: Int
) {
    fun formatLabel(): String =
        "$planDaysCount days • $workoutsCount workouts • $totalReps reps • Lv $level • $badgesCount badges"
}

object BackupSerializer {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    fun encode(backup: RepForgeBackup): String = gson.toJson(backup)

    @Suppress("SENSELESS_COMPARISON")
    fun decode(json: String): Result<RepForgeBackup> = runCatching {
        require(json.isNotBlank()) { "Backup file is empty." }
        val parsed = gson.fromJson(json, RepForgeBackup::class.java)
            ?: error("Could not parse backup JSON.")
        require(parsed.app == "RepForge") { "This file is not a valid RepForge backup." }
        require(parsed.schemaVersion in 1..RepForgeBackup.CURRENT_SCHEMA_VERSION) {
            "Unsupported backup schema version: ${parsed.schemaVersion}"
        }
        require(parsed.preferences != null) { "Backup is missing preferences data." }
        require(
            parsed.sessions != null && parsed.sets != null &&
                parsed.personalRecords != null && parsed.roadPlanDays != null &&
                parsed.challengeProgress != null && parsed.unlockedBadges != null
        ) { "Backup is missing one or more required data sections." }
        parsed
    }

    fun summarize(backup: RepForgeBackup): BackupPreviewSummary = BackupPreviewSummary(
        planDaysCount = backup.roadPlanDays.size,
        workoutsCount = backup.sessions.size,
        totalReps = backup.sessions.sumOf { it.totalReps },
        level = XpEngine.levelFromXp(backup.preferences.totalXp),
        badgesCount = backup.unlockedBadges.size
    )

    fun exportCsv(
        sessions: List<WorkoutSessionEntity>,
        sets: List<WorkoutSetEntity>
    ): String {
        val setsBySession = sets.groupBy { it.sessionId }
        val sb = StringBuilder()
        sb.appendLine("date,title,mode,total_reps,duration_seconds,xp_earned,quality,set_splits")
        sessions.sortedByDescending { it.finishedAtMillis }.forEach { s ->
            val date = LocalDate.ofEpochDay(s.dateEpochDay).toString()
            val safeTitle = "\"" + s.title.replace("\"", "\"\"") + "\""
            val splits = setsBySession[s.id]
                ?.sortedBy { it.setIndex }
                ?.joinToString(" / ") { "${it.completed}/${it.target}" }
                ?: ""
            val q = s.qualityTag ?: ""
            sb.appendLine("$date,$safeTitle,${s.mode},${s.totalReps},${s.durationSeconds},${s.xpEarned},$q,\"$splits\"")
        }
        return sb.toString()
    }
}
