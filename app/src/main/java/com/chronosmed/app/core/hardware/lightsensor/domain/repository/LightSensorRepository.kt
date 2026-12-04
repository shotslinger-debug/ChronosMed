package com.chronosmed.app.core.hardware.lightsensor.domain.repository

import kotlinx.coroutines.flow.Flow

interface LightSensorRepository {
    fun observeLux(): Flow<Float>
}
