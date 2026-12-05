package com.chronosmed.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.chronosmed.app.core.database.dao.DoctorDao
import com.chronosmed.app.core.database.entity.MeasurementEntity
import com.chronosmed.app.core.database.entity.PatientRecordEntity

@Database(
    entities = [
        PatientRecordEntity::class,
        MeasurementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ChronosMedDatabase : RoomDatabase() {
    abstract fun doctorDao(): DoctorDao
}
