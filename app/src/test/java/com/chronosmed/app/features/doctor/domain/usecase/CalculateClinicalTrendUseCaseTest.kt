package com.chronosmed.app.features.doctor.domain.usecase

import com.chronosmed.app.features.doctor.domain.model.MeasurementEntry
import com.chronosmed.app.features.doctor.domain.model.TrendDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculateClinicalTrendUseCaseTest {

    private val useCase = CalculateClinicalTrendUseCase()

    private fun entry(value: Double) = MeasurementEntry(
        id = value.toString(),
        value = value,
        unit = "mg/dL",
        timestampLabel = "02 Dic",
        note = ""
    )

    @Test
    fun `returns NO_DATA when current entries are empty`() {
        val result = useCase(emptyList(), listOf(entry(120.0)))
        assertEquals(TrendDirection.NO_DATA, result.direction)
        assertNull(result.previousMean)
    }

    @Test
    fun `detects INCREASED when current mean rises over 2 percent`() {
        val current = listOf(entry(140.0), entry(144.0)) // mean 142
        val previous = listOf(entry(120.0), entry(120.0)) // mean 120 (+18.33%)

        val result = useCase(current, previous)

        assertEquals(142.0, result.currentMean, 0.01)
        assertEquals(120.0, result.previousMean ?: 0.0, 0.01)
        assertEquals(22.0, result.deltaValue ?: 0.0, 0.01)
        assertEquals(TrendDirection.INCREASED, result.direction)
    }

    @Test
    fun `detects IMPROVED when current mean drops over 2 percent`() {
        val current = listOf(entry(110.0), entry(114.0)) // mean 112
        val previous = listOf(entry(130.0), entry(130.0)) // mean 130

        val result = useCase(current, previous)

        assertEquals(TrendDirection.IMPROVED, result.direction)
        assertEquals(-18.0, result.deltaValue ?: 0.0, 0.01)
    }

    @Test
    fun `detects STABLE when variation is under 2 percent`() {
        val current = listOf(entry(121.0), entry(120.0)) // mean 120.5
        val previous = listOf(entry(120.0), entry(120.0)) // mean 120.0

        val result = useCase(current, previous)

        assertEquals(TrendDirection.STABLE, result.direction)
    }
}
