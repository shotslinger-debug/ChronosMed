package com.chronosmed.app.core.hardware.lightsensor.domain.usecase

import com.chronosmed.app.core.hardware.lightsensor.domain.repository.LightSensorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveAmbientLightUseCaseTest {

    @Test
    fun `emits ambient light readings from repository stream`() = runTest {
        val fakeRepository = FakeLightSensorRepository(listOf(8.5f, 45.0f, 240.0f))
        val useCase = ObserveAmbientLightUseCase(fakeRepository)

        val readings = useCase().toList()

        assertEquals(listOf(8.5f, 45.0f, 240.0f), readings)
    }

    private class FakeLightSensorRepository(
        private val values: List<Float>
    ) : LightSensorRepository {
        override fun observeLux(): Flow<Float> = flowOf(*values.toTypedArray())
    }
}
