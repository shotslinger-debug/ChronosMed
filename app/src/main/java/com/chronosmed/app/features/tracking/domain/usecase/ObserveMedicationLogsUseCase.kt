package com.chronosmed.app.features.tracking.domain.usecase

import com.chronosmed.app.features.tracking.domain.model.MedicationLog
import com.chronosmed.app.features.tracking.domain.repository.TrackingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveMedicationLogsUseCase @Inject constructor(
    private val repository: TrackingRepository
) {
    operator fun invoke(): Flow<List<MedicationLog>> = repository.observeMedicationLogs()
}
