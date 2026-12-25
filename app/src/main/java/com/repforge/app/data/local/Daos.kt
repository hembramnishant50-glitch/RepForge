package com.repforge.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Insert
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Insert
    suspend fun insertSets(sets: List<WorkoutSetEntity>)

    @Query("SELECT * FROM workout_sessions ORDER BY finishedAtMillis DESC")
    fun observeAllSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY finishedAtMillis DESC")
    suspend fun getAllSessionsOnce(): List<WorkoutSessionEntity>

    @Query("SELECT * FROM workout_sessions WHERE dateEpochDay = :epochDay ORDER BY finishedAtMillis DESC")
    fun observeSessionsForDay(epochDay: Long): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sets ORDER BY id ASC")
    fun observeAllSets(): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets ORDER BY id ASC")
    suspend fun getAllSetsOnce(): List<WorkoutSetEntity>

    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY setIndex ASC")
    suspend fun getSetsForSession(sessionId: Long): List<WorkoutSetEntity>

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: Long)

    @Query("UPDATE workout_sessions SET qualityTag = :tag WHERE id = :sessionId")
    suspend fun updateSessionQualityTag(sessionId: Long, tag: String?)

    @Query("DELETE FROM workout_sessions")
    suspend fun clearSessions()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSessionRaw(session: WorkoutSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSetsRaw(sets: List<WorkoutSetEntity>)
}

@Dao
interface RecordDao {
    @Query("SELECT * FROM personal_records")
    fun observeAllRecords(): Flow<List<PersonalRecordEntity>>

    @Query("SELECT * FROM personal_records")
    suspend fun getAllRecordsOnce(): List<PersonalRecordEntity>

    @Query("SELECT * FROM personal_records WHERE exerciseId = :exerciseId")
    suspend fun getRecord(exerciseId: String): PersonalRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: PersonalRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<PersonalRecordEntity>)

    @Query("DELETE FROM personal_records")
    suspend fun clearAll()
}

@Dao
interface RoadPlanDao {
    @Query("SELECT * FROM road_plan_days ORDER BY dayNumber ASC")
    fun observePlanDays(): Flow<List<RoadPlanDayEntity>>

    @Query("SELECT * FROM road_plan_days ORDER BY dayNumber ASC")
    suspend fun getPlanDaysOnce(): List<RoadPlanDayEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(days: List<RoadPlanDayEntity>)

    @Query("DELETE FROM road_plan_days")
    suspend fun clearAll()
}

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenge_progress")
    fun observeAllProgress(): Flow<List<ChallengeProgressEntity>>

    @Query("SELECT * FROM challenge_progress")
    suspend fun getAllProgressOnce(): List<ChallengeProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: ChallengeProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<ChallengeProgressEntity>)

    @Query("DELETE FROM challenge_progress")
    suspend fun clearAll()
}

@Dao
interface BadgeDao {
    @Query("SELECT * FROM unlocked_badges")
    fun observeAllBadges(): Flow<List<UnlockedBadgeEntity>>

    @Query("SELECT * FROM unlocked_badges")
    suspend fun getAllBadgesOnce(): List<UnlockedBadgeEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(badges: List<UnlockedBadgeEntity>)

    @Query("DELETE FROM unlocked_badges")
    suspend fun clearAll()
}

@Dao
interface CustomTemplateDao {
    @Query("SELECT * FROM custom_templates ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<CustomTemplateEntity>>

    @Query("SELECT * FROM custom_templates ORDER BY createdAtMillis DESC")
    suspend fun getAllOnce(): List<CustomTemplateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(template: CustomTemplateEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(templates: List<CustomTemplateEntity>)

    @Query("DELETE FROM custom_templates WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM custom_templates")
    suspend fun clearAll()
}
