package com.chronosmed.app.core.hardware.haptics.domain.repository

interface HapticRepository {
    suspend fun pulseConfirmation(durationMs: Long = 45L)
}
