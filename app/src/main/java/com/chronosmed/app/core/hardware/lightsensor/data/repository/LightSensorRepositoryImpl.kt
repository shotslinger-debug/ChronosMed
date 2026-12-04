package com.chronosmed.app.core.hardware.lightsensor.data.repository

import com.chronosmed.app.core.hardware.lightsensor.data.datasource.LightSensorDataSource
import com.chronosmed.app.core.hardware.lightsensor.domain.repository.LightSensorRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LightSensorRepositoryImpl @Inject constructor(
    private val dataSource: LightSensorDataSource
) : LightSensorRepository {
    override fun observeLux(): Flow<Float> = dataSource.observeLux()
}
