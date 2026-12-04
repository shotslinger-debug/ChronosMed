package com.chronosmed.app.features.doctor.domain.usecase

import com.chronosmed.app.features.doctor.domain.model.ClinicalTrend
import com.chronosmed.app.features.doctor.domain.model.MeasurementEntry
import com.chronosmed.app.features.doctor.domain.model.TrendDirection
import javax.inject.Inject
import kotlin.math.abs

/**
 * Calcula la media de los registros actuales y los compara contra el periodo anterior
 * para validar si hubo mejoría, estabilidad o incremento.
 */
class CalculateClinicalTrendUseCase @Inject constructor() {

    operator fun invoke(
        currentEntries: List<MeasurementEntry>,
        previousEntries: List<MeasurementEntry>
    ): ClinicalTrend {
        if (currentEntries.isEmpty()) {
            return ClinicalTrend(
                currentMean = 0.0,
                previousMean = null,
                deltaValue = null,
                deltaPercent = null,
                direction = TrendDirection.NO_DATA
            )
        }

        val currentMean = currentEntries.map { it.value }.average()
        if (previousEntries.isEmpty()) {
            return ClinicalTrend(
                currentMean = currentMean,
                previousMean = null,
                deltaValue = null,
                deltaPercent = null,
                direction = TrendDirection.STABLE
            )
        }

        val previousMean = previousEntries.map { it.value }.average()
        val delta = currentMean - previousMean
        val percent = if (previousMean != 0.0) (delta / previousMean) * 100.0 else 0.0

        val direction = when {
            abs(percent) < 2.0 -> TrendDirection.STABLE
            delta < 0 -> TrendDirection.IMPROVED
            else -> TrendDirection.INCREASED
        }

        return ClinicalTrend(
            currentMean = currentMean,
            previousMean = previousMean,
            deltaValue = delta,
            deltaPercent = percent,
            direction = direction
        )
    }
}
