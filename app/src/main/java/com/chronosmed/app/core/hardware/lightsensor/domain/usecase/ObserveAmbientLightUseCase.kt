package com.chronosmed.app.core.hardware.lightsensor.domain.usecase

import com.chronosmed.app.core.hardware.lightsensor.domain.repository.LightSensorRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAmbientLightUseCase @Inject constructor(
    private val repository: LightSensorRepository
) {
    operator fun invoke(): Flow<Float> = repository.observeLux()
}
