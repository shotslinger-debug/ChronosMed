package com.chronosmed.app.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.chronosmed.app.core.database.ChronosMedDatabase
import com.chronosmed.app.core.database.dao.DoctorDao
import com.chronosmed.app.core.database.dao.PatientPlanDao
import com.chronosmed.app.core.database.dao.TrackingDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "chronosmed_offline.db"

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `patient_plan` (
                    `id` TEXT NOT NULL,
                    `patientName` TEXT NOT NULL,
                    `condition` TEXT NOT NULL,
                    `targetRange` TEXT NOT NULL,
                    `medicationPlan` TEXT NOT NULL,
                    `medicationName` TEXT NOT NULL,
                    `dosage` TEXT NOT NULL,
                    `scheduleLabel` TEXT NOT NULL,
                    `trackGlucose` INTEGER NOT NULL,
                    `trackBloodPressure` INTEGER NOT NULL,
                    `doctorName` TEXT NOT NULL,
                    `doctorPhone` TEXT NOT NULL,
                    `doctorEmail` TEXT NOT NULL,
                    `updatedAtEpochMs` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `tracking_measurements` (
                    `id` TEXT NOT NULL,
                    `measurementType` TEXT NOT NULL,
                    `glucoseMgDl` REAL,
                    `systolicMmHg` INTEGER,
                    `diastolicMmHg` INTEGER,
                    `note` TEXT NOT NULL,
                    `recordedAtEpochMs` INTEGER NOT NULL,
                    `syncStatus` TEXT NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `medication_logs` (
                    `id` TEXT NOT NULL,
                    `medicationName` TEXT NOT NULL,
                    `dosage` TEXT NOT NULL,
                    `photoUri` TEXT NOT NULL,
                    `note` TEXT NOT NULL,
                    `takenAtEpochMs` INTEGER NOT NULL,
                    `syncStatus` TEXT NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `patient_records` ADD COLUMN `trackHeartRate` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE `patient_records` ADD COLUMN `trackSpo2` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE `patient_records` ADD COLUMN `trackWeight` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE `patient_plan` ADD COLUMN `trackHeartRate` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE `patient_plan` ADD COLUMN `trackSpo2` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE `patient_plan` ADD COLUMN `trackWeight` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE `tracking_measurements` ADD COLUMN `heartRateBpm` INTEGER")
            db.execSQL("ALTER TABLE `tracking_measurements` ADD COLUMN `spo2Percent` INTEGER")
            db.execSQL("ALTER TABLE `tracking_measurements` ADD COLUMN `weightKg` REAL")
        }
    }

    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `patient_records` ADD COLUMN `nextAppointmentEpochMs` INTEGER")
            db.execSQL("ALTER TABLE `patient_plan` ADD COLUMN `nextAppointmentEpochMs` INTEGER")
        }
    }

    val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `patient_plan` ADD COLUMN `doctorSpecialty` TEXT NOT NULL DEFAULT 'Medicina General'")
        }
    }

    @Provides
    @Singleton
    fun provideChronosMedDatabase(
        @ApplicationContext context: Context
    ): ChronosMedDatabase = Room.databaseBuilder(
        context,
        ChronosMedDatabase::class.java,
        DATABASE_NAME
    )
        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_7_8)
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()

    @Provides
    fun provideDoctorDao(database: ChronosMedDatabase): DoctorDao = database.doctorDao()

    @Provides
    fun providePatientPlanDao(database: ChronosMedDatabase): PatientPlanDao =
        database.patientPlanDao()

    @Provides
    fun provideTrackingDao(database: ChronosMedDatabase): TrackingDao =
        database.trackingDao()
}
