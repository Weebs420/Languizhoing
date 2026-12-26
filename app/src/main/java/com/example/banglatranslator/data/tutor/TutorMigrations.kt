package com.example.banglatranslator.data.tutor

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Explicit non-destructive Room migrations for `bhasha_tutor.db`.
 */
object TutorMigrations {

    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `pending_learning_event` (
                    `idempotencyKey` TEXT NOT NULL,
                    `eventName` TEXT NOT NULL,
                    `targetLanguage` TEXT NOT NULL,
                    `assistanceLevel` TEXT NOT NULL,
                    `verificationState` TEXT NOT NULL,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`idempotencyKey`)
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_pending_learning_event_verificationState` ON `pending_learning_event` (`verificationState`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_pending_learning_event_createdAtEpochMs` ON `pending_learning_event` (`createdAtEpochMs`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `recommendation_feedback` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `recommendationKey` TEXT NOT NULL,
                    `option` TEXT NOT NULL,
                    `recordedAtEpochMs` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_recommendation_feedback_recommendationKey` ON `recommendation_feedback` (`recommendationKey`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_recommendation_feedback_recordedAtEpochMs` ON `recommendation_feedback` (`recordedAtEpochMs`)"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `daily_mission_state` (
                    `localDayIndex` INTEGER NOT NULL,
                    `completedStepIdsCsv` TEXT NOT NULL,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`localDayIndex`)
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `communication_attempt` (
                    `id` TEXT NOT NULL,
                    `scenarioId` TEXT NOT NULL,
                    `assistanceMode` TEXT NOT NULL,
                    `outcomeStatus` TEXT NOT NULL,
                    `evidenceOrigin` TEXT NOT NULL,
                    `createdAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_communication_attempt_scenarioId` ON `communication_attempt` (`scenarioId`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_communication_attempt_createdAtEpochMs` ON `communication_attempt` (`createdAtEpochMs`)"
            )
        }
    }
}
