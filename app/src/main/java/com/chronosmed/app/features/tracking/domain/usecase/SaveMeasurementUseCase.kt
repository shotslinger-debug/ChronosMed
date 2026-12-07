package com.chronosmed.app.features.tracking.domain.usecase

import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.features.tracking.domain.model.MeasurementReading
import com.chronosmed.app.features.tracking.domain.model.TrackingMeasurement
import com.chronosmed.app.features.tracking.domain.repository.TrackingRepository
import java.util.UUID
import javax.inject.Inject

class SaveMeasurementUseCase(
    private val repository: TrackingRepository,
    private val clock: () -> Long
) {
    @Inject
    constructor(repository: TrackingRepository) : this(
        repository = repository,
        clock = { System.currentTimeMillis() }
    )
    suspend operator fun invoke(
        reading: MeasurementReading,
        note: String = ""
    ): Result<TrackingMeasurement> {
        val validationError = validate(reading)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }

        val measurement = TrackingMeasurement(
            id = UUID.randomUUID().toString(),
            reading = reading,
            note = note.trim(),
            recordedAtEpochMs = clock(),
            syncStatus = SyncStatus.PENDING_UPLOAD
        )
        repository.saveMeasurement(measurement)
        return Result.success(measurement)
    }

    private fun validate(reading: MeasurementReading): String? = when (reading) {
        is MeasurementReading.Glucose -> {
            if (!reading.mgDl.isFinite() || reading.mgDl <= 0.0 || reading.mgDl > 1000.0) {
                "Ingresa un valor de glucosa válido entre 1 y 1000 mg/dL."
            } else {
                null
            }
        }
        is MeasurementReading.BloodPressure -> {
            when {
                reading.systolicMmHg !in 40..300 ->
                    "La presión sistólica debe estar entre 40 y 300 mmHg."
                reading.diastolicMmHg !in 20..200 ->
                    "La presión diastólica debe estar entre 20 y 200 mmHg."
                reading.systolicMmHg <= reading.diastolicMmHg ->
                    "La presión sistólica debe ser mayor que la diastólica."
                else -> null
            }
        }
        is MeasurementReading.HeartRate -> {
            if (reading.bpm !in 30..240) {
                "La frecuencia cardíaca debe estar entre 30 y 240 lpm."
            } else {
                null
            }
        }
        is MeasurementReading.Spo2 -> {
            if (reading.percentage !in 50..100) {
                "La saturación de oxígeno (SpO₂) debe estar entre 50 y 100%."
            } else {
                null
            }
        }
        is MeasurementReading.Weight -> {
            if (!reading.kg.isFinite() || reading.kg < 15.0 || reading.kg > 400.0) {
                "Ingresa un peso válido entre 15 y 400 kg."
            } else {
                null
            }
        }
    }
}
