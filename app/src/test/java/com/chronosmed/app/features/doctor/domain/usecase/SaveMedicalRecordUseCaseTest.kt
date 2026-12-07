package com.chronosmed.app.features.doctor.domain.usecase

import com.chronosmed.app.features.doctor.domain.model.MeasurementEntry
import com.chronosmed.app.features.doctor.domain.model.PatientRecord
import com.chronosmed.app.features.doctor.domain.repository.DoctorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveMedicalRecordUseCaseTest {

    @Test
    fun `fails when patient email is invalid`() = runTest {
        val fakeRepo = FakeDoctorRepository()
        val useCase = SaveMedicalRecordUseCase(fakeRepo)

        val result = useCase(sampleRecord(email = "sin-arroba"))

        assertTrue(result.isFailure)
        assertTrue(fakeRepo.savedRecords.isEmpty())
    }

    @Test
    fun `fails when medication plan is blank`() = runTest {
        val fakeRepo = FakeDoctorRepository()
        val useCase = SaveMedicalRecordUseCase(fakeRepo)

        val result = useCase(sampleRecord(medicationPlan = "   "))

        assertTrue(result.isFailure)
        assertTrue(fakeRepo.savedRecords.isEmpty())
    }

    @Test
    fun `persists valid medical record in repository`() = runTest {
        val fakeRepo = FakeDoctorRepository()
        val useCase = SaveMedicalRecordUseCase(fakeRepo)
        val record = sampleRecord()

        val result = useCase(record)

        assertTrue(result.isSuccess)
        assertEquals(listOf(record), fakeRepo.savedRecords)
    }

    private fun sampleRecord(
        email: String = "paciente@chronosmed.mx",
        medicationPlan: String = "Metformina 850 mg cada 12h"
    ) = PatientRecord(
        id = "p-10",
        patientName = "Roberto Méndez",
        patientEmail = email,
        condition = "Diabetes Tipo 2",
        targetRange = "70-130 mg/dL",
        medicationPlan = medicationPlan,
        trackGlucose = true,
        trackBloodPressure = true,
        latestValueLabel = "Última glucosa: 118 mg/dL"
    )

    private class FakeDoctorRepository : DoctorRepository {
        val savedRecords = mutableListOf<PatientRecord>()
        private val flow = MutableStateFlow<List<PatientRecord>>(emptyList())

        override fun observePatients(): Flow<List<PatientRecord>> = flow

        override suspend fun savePatientRecord(record: PatientRecord) {
            savedRecords.add(record)
            flow.value = savedRecords.toList()
        }

        override suspend fun getPatientEvolution(
            patientId: String
        ): Pair<List<MeasurementEntry>, List<MeasurementEntry>> = emptyList<MeasurementEntry>() to emptyList()
    }
}
