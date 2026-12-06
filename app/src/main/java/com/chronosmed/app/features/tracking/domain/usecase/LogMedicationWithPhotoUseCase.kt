package com.chronosmed.app.features.tracking.domain.usecase

import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.features.tracking.domain.model.MedicationLog
import com.chronosmed.app.features.tracking.domain.repository.TrackingRepository
import java.util.UUID
import javax.inject.Inject

class LogMedicationWithPhotoUseCase(
    private val repository: TrackingRepository,
    private val clock: () -> Long
) {
    @Inject
    constructor(repository: TrackingRepository) : this(
        repository = repository,
        clock = { System.currentTimeMillis() }
    )

    suspend operator fun invoke(
        medicationName: String,
        dosage: String,
        photoUri: String,
        note: String = ""
    ): Result<MedicationLog> {
        val cleanName = medicationName.trim()
        val cleanUri = photoUri.trim()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("El nombre del medicamento es obligatorio."))
        }
        if (cleanUri.isBlank()) {
            return Result.failure(IllegalArgumentException("Debes capturar una fotografía como evidencia."))
        }

        val log = MedicationLog(
            id = UUID.randomUUID().toString(),
            medicationName = cleanName,
            dosage = dosage.trim(),
            photoUri = cleanUri,
            note = note.trim(),
            takenAtEpochMs = clock(),
            syncStatus = SyncStatus.PENDING_UPLOAD
        )
        repository.saveMedicationLog(log)
        return Result.success(log)
    }
}
