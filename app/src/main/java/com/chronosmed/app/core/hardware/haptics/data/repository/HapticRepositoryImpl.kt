package com.chronosmed.app.core.hardware.haptics.data.repository

import com.chronosmed.app.core.hardware.haptics.data.datasource.VibratorDataSource
import com.chronosmed.app.core.hardware.haptics.domain.repository.HapticRepository
import javax.inject.Inject

class HapticRepositoryImpl @Inject constructor(
    private val dataSource: VibratorDataSource
) : HapticRepository {
    override suspend fun pulseConfirmation(durationMs: Long) {
        dataSource.vibrate(durationMs)
    }
}
