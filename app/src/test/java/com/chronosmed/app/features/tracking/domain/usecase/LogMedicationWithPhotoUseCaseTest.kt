package com.chronosmed.app.features.tracking.domain.usecase

import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.features.tracking.data.mapper.toRequestDto
import com.chronosmed.app.features.tracking.domain.model.MedicationLog
import com.chronosmed.app.features.tracking.domain.model.TrackingMeasurement
import com.chronosmed.app.features.tracking.domain.repository.TrackingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogMedicationWithPhotoUseCaseTest {

    private val fakeRepository = FakeMedicationRepository()
    private val fixedClock = 1_765_000_123_000L
    private val useCase = LogMedicationWithPhotoUseCase(fakeRepository) { fixedClock }

    @Test
    fun invoke_persistsPendingMedicationLogAndMapsToEndpointContract() = runTest {
        val result = useCase(
            medicationName = "Metformina",
            dosage = "850 mg",
            photoUri = "file:///data/user/0/com.chronosmed.app/files/medication_evidence/med_1.jpg",
            note = "Con desayuno"
        )

        assertTrue(result.isSuccess)
        val stored = fakeRepository.observeMedicationLogs().first()
        assertEquals(1, stored.size)
        val log = stored.single()
        assertEquals("Metformina", log.medicationName)
        assertEquals("850 mg", log.dosage)
        assertEquals(fixedClock, log.takenAtEpochMs)
        assertEquals(SyncStatus.PENDING_UPLOAD, log.syncStatus)

        val dto = log.toRequestDto()
        assertEquals(log.id, dto.clientLogId)
        assertEquals(log.photoUri, dto.photoEvidenceRef)
        assertEquals(fixedClock, dto.takenAtEpochMs)
    }

    @Test
    fun invoke_failsWhenPhotoUriIsBlank() = runTest {
        val result = useCase(
            medicationName = "Metformina",
            dosage = "850 mg",
            photoUri = "   "
        )

        assertTrue(result.isFailure)
        assertTrue(fakeRepository.observeMedicationLogs().first().isEmpty())
    }

    @Test
    fun invoke_failsWhenMedicationNameIsBlank() = runTest {
        val result = useCase(
            medicationName = "",
            dosage = "850 mg",
            photoUri = "file:///photo.jpg"
        )

        assertTrue(result.isFailure)
        assertTrue(fakeRepository.observeMedicationLogs().first().isEmpty())
    }

    private class FakeMedicationRepository : TrackingRepository {
        private val logsFlow = MutableStateFlow<List<MedicationLog>>(emptyList())

        override fun observeMeasurements(): Flow<List<TrackingMeasurement>> =
            MutableStateFlow(emptyList())

        override suspend fun saveMeasurement(measurement: TrackingMeasurement) = Unit

        override fun observeMedicationLogs(): Flow<List<MedicationLog>> = logsFlow

        override suspend fun saveMedicationLog(log: MedicationLog) {
            logsFlow.value = listOf(log) + logsFlow.value
        }
    }
}
