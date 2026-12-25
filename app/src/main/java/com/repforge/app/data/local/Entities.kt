package com.repforge.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.repforge.app.domain.engine.RoadPlanDay

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val mode: String, // WorkoutMode.name
    val startedAtMillis: Long,
    val finishedAtMillis: Long,
    val dateEpochDay: Long,
    val durationSeconds: Int,
    val totalReps: Int,
    val totalHoldSeconds: Int,
    val xpEarned: Int,
    val planDayNumber: Int? = null,
    val challengeId: String? = null,
    val challengeDayNumber: Int? = null,
    val isMaxTest: Boolean = false,
    val ghostWon: Boolean? = null,
    val adaptationNote: String? = null,
    val qualityTag: String? = null
)

@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("exerciseId"), Index("dateEpochDay")]
)
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val dateEpochDay: Long,
    val exerciseId: String,
    val setIndex: Int,
    val target: Int,
    val completed: Int,
    val durationSeconds: Int
)

@Entity(tableName = "personal_records")
data class PersonalRecordEntity(
    @PrimaryKey val exerciseId: String,
    val bestSingleSet: Int,
    val bestSessionTotal: Int,
    val bestDurationForMaxSetSeconds: Int,
    val achievedAtMillis: Long
)

@Entity(tableName = "road_plan_days")
data class RoadPlanDayEntity(
    @PrimaryKey val dayNumber: Int,
    val weekNumber: Int,
    val dayInWeek: Int,
    val isRestDay: Boolean,
    val isMaxTest: Boolean,
    val primaryExerciseId: String,
    val targetSetsCsv: String, // e.g. "10,12,10,8"
    val restSeconds: Int,
    val title: String,
    val isCompleted: Boolean,
    val achievedTotal: Int,
    val missedCount: Int
) {
    fun toDomain(): RoadPlanDay = RoadPlanDay(
        dayNumber = dayNumber,
        weekNumber = weekNumber,
        dayInWeek = dayInWeek,
        isRestDay = isRestDay,
        isMaxTest = isMaxTest,
        primaryExerciseId = primaryExerciseId,
        targetSets = if (targetSetsCsv.isBlank()) emptyList()
        else targetSetsCsv.split(",").mapNotNull { it.trim().toIntOrNull() },
        restSeconds = restSeconds,
        title = title,
        isCompleted = isCompleted,
        achievedTotal = achievedTotal,
        missedCount = missedCount
    )

    companion object {
        fun fromDomain(day: RoadPlanDay): RoadPlanDayEntity = RoadPlanDayEntity(
            dayNumber = day.dayNumber,
            weekNumber = day.weekNumber,
            dayInWeek = day.dayInWeek,
            isRestDay = day.isRestDay,
            isMaxTest = day.isMaxTest,
            primaryExerciseId = day.primaryExerciseId,
            targetSetsCsv = day.targetSets.joinToString(","),
            restSeconds = day.restSeconds,
            title = day.title,
            isCompleted = day.isCompleted,
            achievedTotal = day.achievedTotal,
            missedCount = day.missedCount
        )
    }
}

@Entity(
    tableName = "challenge_progress",
    primaryKeys = ["challengeId", "dayNumber"]
)
data class ChallengeProgressEntity(
    val challengeId: String,
    val dayNumber: Int,
    val completedAtMillis: Long,
    val achievedValue: Int
)

@Entity(tableName = "unlocked_badges")
data class UnlockedBadgeEntity(
    @PrimaryKey val badgeId: String,
    val unlockedAtMillis: Long
)

@Entity(tableName = "custom_templates")
data class CustomTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val setsCsv: String,
    val restSeconds: Int,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val setsList: List<Int>
        get() = if (setsCsv.isBlank()) listOf(10, 10, 10)
        else setsCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.ifEmpty { listOf(10, 10, 10) }
}
