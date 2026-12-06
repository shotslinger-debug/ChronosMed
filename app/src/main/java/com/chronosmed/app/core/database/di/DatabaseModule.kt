package com.chronosmed.app.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.chronosmed.app.core.database.ChronosMedDatabase
import com.chronosmed.app.core.database.dao.DoctorDao
import com.chronosmed.app.core.database.dao.PatientPlanDao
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

    @Provides
    @Singleton
    fun provideChronosMedDatabase(
        @ApplicationContext context: Context
    ): ChronosMedDatabase = Room.databaseBuilder(
        context,
        ChronosMedDatabase::class.java,
        DATABASE_NAME
    )
        .addMigrations(MIGRATION_1_2)
        .build()

    @Provides
    fun provideDoctorDao(database: ChronosMedDatabase): DoctorDao = database.doctorDao()

    @Provides
    fun providePatientPlanDao(database: ChronosMedDatabase): PatientPlanDao =
        database.patientPlanDao()
}
