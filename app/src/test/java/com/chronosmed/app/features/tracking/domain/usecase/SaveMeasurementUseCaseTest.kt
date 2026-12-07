package com.chronosmed.app.features.tracking.domain.usecase

import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.features.tracking.domain.model.MeasurementReading
import com.chronosmed.app.features.tracking.domain.model.MedicationLog
import com.chronosmed.app.features.tracking.domain.model.TrackingMeasurement
import com.chronosmed.app.features.tracking.domain.repository.TrackingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveMeasurementUseCaseTest {

    private val fakeRepository = FakeTrackingRepository()
    private val fixedClock = 1_765_000_000_000L
    private val useCase = SaveMeasurementUseCase(fakeRepository) { fixedClock }

    @Test
    fun invoke_savesGlucoseMeasurementWithAutomaticTimestampAndPendingStatus() = runTest {
        val result = useCase(
            reading = MeasurementReading.Glucose(mgDl = 112.5),
            note = "  En ayunas  "
        )

        assertTrue(result.isSuccess)
        val saved = fakeRepository.saved.single()
        assertEquals(MeasurementReading.Glucose(112.5), saved.reading)
        assertEquals("En ayunas", saved.note)
        assertEquals(fixedClock, saved.recordedAtEpochMs)
        assertEquals(SyncStatus.PENDING_UPLOAD, saved.syncStatus)
    }

    @Test
    fun invoke_savesBloodPressureMeasurementWithPendingStatus() = runTest {
        val result = useCase(
            reading = MeasurementReading.BloodPressure(systolicMmHg = 120, diastolicMmHg = 80)
        )

        assertTrue(result.isSuccess)
        val saved = fakeRepository.saved.single()
        assertEquals(MeasurementReading.BloodPressure(120, 80), saved.reading)
        assertEquals(fixedClock, saved.recordedAtEpochMs)
        assertEquals(SyncStatus.PENDING_UPLOAD, saved.syncStatus)
    }

    @Test
    fun invoke_failsWhenGlucoseIsOutOfRange() = runTest {
        val result = useCase(MeasurementReading.Glucose(mgDl = 0.0))

        assertTrue(result.isFailure)
        assertTrue(fakeRepository.saved.isEmpty())
    }

    @Test
    fun invoke_failsWhenSystolicIsNotGreaterThanDiastolic() = runTest {
        val result = useCase(
            MeasurementReading.BloodPressure(systolicMmHg = 80, diastolicMmHg = 85)
        )

        assertTrue(result.isFailure)
        assertTrue(fakeRepository.saved.isEmpty())
    }

    @Test
    fun invoke_savesHeartRateSpo2AndWeightWithPendingStatus() = runTest {
        assertTrue(useCase(MeasurementReading.HeartRate(72)).isSuccess)
        assertTrue(useCase(MeasurementReading.Spo2(98)).isSuccess)
        assertTrue(useCase(MeasurementReading.Weight(71.5)).isSuccess)
        assertEquals(3, fakeRepository.saved.size)
        assertTrue(useCase(MeasurementReading.Spo2(40)).isFailure)
    }

    private class FakeTrackingRepository : TrackingRepository {
        val saved = mutableListOf<TrackingMeasurement>()
        private val flow = MutableStateFlow<List<TrackingMeasurement>>(emptyList())

        override fun observeMeasurements(): Flow<List<TrackingMeasurement>> = flow

        override suspend fun saveMeasurement(measurement: TrackingMeasurement) {
            saved.add(measurement)
            flow.value = saved.toList()
        }

        override fun observeMedicationLogs(): Flow<List<MedicationLog>> =
            MutableStateFlow(emptyList())

        override suspend fun saveMedicationLog(log: MedicationLog) = Unit
    }
}
