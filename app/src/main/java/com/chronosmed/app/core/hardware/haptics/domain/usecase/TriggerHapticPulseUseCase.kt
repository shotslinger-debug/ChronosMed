package com.chronosmed.app.core.hardware.haptics.domain.usecase

import com.chronosmed.app.core.hardware.haptics.domain.repository.HapticRepository
import javax.inject.Inject

class TriggerHapticPulseUseCase @Inject constructor(
    private val repository: HapticRepository
) {
    suspend operator fun invoke(durationMs: Long = 45L) = repository.pulseConfirmation(durationMs)
}
