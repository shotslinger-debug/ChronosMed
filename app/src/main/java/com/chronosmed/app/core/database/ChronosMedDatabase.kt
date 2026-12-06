package com.chronosmed.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.chronosmed.app.core.database.dao.DoctorDao
import com.chronosmed.app.core.database.dao.PatientPlanDao
import com.chronosmed.app.core.database.entity.MeasurementEntity
import com.chronosmed.app.core.database.entity.PatientPlanEntity
import com.chronosmed.app.core.database.entity.PatientRecordEntity

@Database(
    entities = [
        PatientRecordEntity::class,
        MeasurementEntity::class,
        PatientPlanEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ChronosMedDatabase : RoomDatabase() {
    abstract fun doctorDao(): DoctorDao
    abstract fun patientPlanDao(): PatientPlanDao
}
