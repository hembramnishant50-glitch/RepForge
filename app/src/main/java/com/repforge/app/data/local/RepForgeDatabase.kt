package com.repforge.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        WorkoutSessionEntity::class,
        WorkoutSetEntity::class,
        PersonalRecordEntity::class,
        RoadPlanDayEntity::class,
        ChallengeProgressEntity::class,
        UnlockedBadgeEntity::class,
        CustomTemplateEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class RepForgeDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
    abstract fun recordDao(): RecordDao
    abstract fun roadPlanDao(): RoadPlanDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun badgeDao(): BadgeDao
    abstract fun customTemplateDao(): CustomTemplateDao

    companion object {
        const val DB_NAME = "repforge.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workout_sessions ADD COLUMN qualityTag TEXT")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS custom_templates (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        setsCsv TEXT NOT NULL,
                        restSeconds INTEGER NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun create(context: Context): RepForgeDatabase = Room.databaseBuilder(
            context.applicationContext,
            RepForgeDatabase::class.java,
            DB_NAME
        )
            .addMigrations(MIGRATION_1_2)
            .build()
    }
}
