package com.example.banglatranslator.data.tutor

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LearnerProfileEntity::class,
        TutorSessionEntity::class,
        TutorTurnEntity::class,
        LearningAttemptEntity::class,
        CriterionResultEntity::class,
        RecurringErrorEntity::class,
        PendingLearningEventEntity::class,
        RecommendationFeedbackEntity::class,
        DailyMissionStateEntity::class,
        CommunicationAttemptEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class TutorDatabase : RoomDatabase() {
    abstract fun tutorSessionDao(): TutorSessionDao

    companion object {
        private const val DB_NAME = "bhasha_tutor.db"

        /**
         * Explicit migration list. Add every future schema transition here
         * instead of using destructive fallback migration.
         */
        val ALL_MIGRATIONS: Array<Migration> = arrayOf(TutorMigrations.MIGRATION_1_2)

        @Volatile
        private var instance: TutorDatabase? = null

        fun getInstance(context: Context): TutorDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TutorDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    .addCallback(object : Callback() {
                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            db.execSQL("PRAGMA foreign_keys = ON;")
                        }
                    })
                    .build()
                    .also { instance = it }
            }
        }
    }
}
