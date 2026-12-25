package com.repforge.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WorkoutSessionEntity::class,
        WorkoutSetEntity::class,
        PersonalRecordEntity::class,
        RoadPlanDayEntity::class,
        ChallengeProgressEntity::class,
        UnlockedBadgeEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class RepForgeDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
    abstract fun recordDao(): RecordDao
    abstract fun roadPlanDao(): RoadPlanDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun badgeDao(): BadgeDao

    companion object {
        const val DB_NAME = "repforge.db"

        fun create(context: Context): RepForgeDatabase = Room.databaseBuilder(
            context.applicationContext,
            RepForgeDatabase::class.java,
            DB_NAME
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
}
