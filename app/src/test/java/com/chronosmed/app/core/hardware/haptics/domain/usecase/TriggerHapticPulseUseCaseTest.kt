package com.chronosmed.app.core.hardware.haptics.domain.usecase

import com.chronosmed.app.core.hardware.haptics.domain.repository.HapticRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TriggerHapticPulseUseCaseTest {

    @Test
    fun `delegates default 45ms confirmation pulse to repository`() = runTest {
        val fakeRepository = FakeHapticRepository()
        val useCase = TriggerHapticPulseUseCase(fakeRepository)

        useCase()

        assertEquals(listOf(45L), fakeRepository.recordedDurations)
    }

    @Test
    fun `delegates custom pulse duration to repository`() = runTest {
        val fakeRepository = FakeHapticRepository()
        val useCase = TriggerHapticPulseUseCase(fakeRepository)

        useCase(durationMs = 90L)

        assertEquals(listOf(90L), fakeRepository.recordedDurations)
    }

    private class FakeHapticRepository : HapticRepository {
        val recordedDurations = mutableListOf<Long>()

        override suspend fun pulseConfirmation(durationMs: Long) {
            recordedDurations.add(durationMs)
        }
    }
}
