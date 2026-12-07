package com.chronosmed.app.features.doctor.domain.repository

import com.chronosmed.app.features.doctor.domain.model.DoctorMedicationLog
import com.chronosmed.app.features.doctor.domain.model.DoctorRecipeEntry
import com.chronosmed.app.features.doctor.domain.model.MeasurementEntry
import com.chronosmed.app.features.doctor.domain.model.PatientRecord
import kotlinx.coroutines.flow.Flow

interface DoctorRepository {
    fun observePatients(): Flow<List<PatientRecord>>
    suspend fun savePatientRecord(record: PatientRecord)
    suspend fun getPatientEvolution(patientId: String): Pair<List<MeasurementEntry>, List<MeasurementEntry>>
    suspend fun getPatientMedicationLogs(patientId: String): List<DoctorMedicationLog> = emptyList()
    suspend fun getPatientRecipeHistory(patientId: String): List<DoctorRecipeEntry> = emptyList()
    suspend fun sharePatientRecord(patientId: String, targetDoctorEmail: String): Result<String> =
        Result.failure(UnsupportedOperationException("Compartir expediente no disponible."))
}
