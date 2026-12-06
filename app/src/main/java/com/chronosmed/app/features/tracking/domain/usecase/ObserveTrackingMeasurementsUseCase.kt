package com.chronosmed.app.features.tracking.domain.usecase

import com.chronosmed.app.features.tracking.domain.model.TrackingMeasurement
import com.chronosmed.app.features.tracking.domain.repository.TrackingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveTrackingMeasurementsUseCase @Inject constructor(
    private val repository: TrackingRepository
) {
    operator fun invoke(): Flow<List<TrackingMeasurement>> = repository.observeMeasurements()
}
