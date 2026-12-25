package com.repforge.app.data.backup

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.repforge.app.data.local.ChallengeProgressEntity
import com.repforge.app.data.local.PersonalRecordEntity
import com.repforge.app.data.local.RoadPlanDayEntity
import com.repforge.app.data.local.UnlockedBadgeEntity
import com.repforge.app.data.local.WorkoutSessionEntity
import com.repforge.app.data.local.WorkoutSetEntity
import com.repforge.app.data.prefs.UserPrefsData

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
    val unlockedBadges: List<UnlockedBadgeEntity>
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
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
        require(parsed.sessions != null && parsed.sets != null &&
            parsed.personalRecords != null && parsed.roadPlanDays != null &&
            parsed.challengeProgress != null && parsed.unlockedBadges != null
        ) { "Backup is missing one or more required data sections." }
        parsed
    }
}
