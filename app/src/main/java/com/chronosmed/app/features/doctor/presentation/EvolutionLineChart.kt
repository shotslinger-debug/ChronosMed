package com.chronosmed.app.features.doctor.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.chronosmed.app.features.doctor.domain.model.MeasurementEntry

@Composable
fun EvolutionLineChart(
    entries: List<MeasurementEntry>,
    meanValue: Double?,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.secondary
    val meanColor = MaterialTheme.colorScheme.tertiary
    val axisColor = MaterialTheme.colorScheme.outline

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
    ) {
        if (entries.isEmpty()) return@Canvas

        val padX = 24f
        val padY = 24f
        val w = size.width - padX * 2
        val h = size.height - padY * 2

        val values = entries.map { it.value.toFloat() }
        val minVal = ((values.minOrNull() ?: 0f) - 10f).coerceAtLeast(0f)
        val maxVal = (values.maxOrNull() ?: 100f) + 10f
        val span = (maxVal - minVal).coerceAtLeast(1f)

        // Axes
        drawLine(
            color = axisColor,
            start = Offset(padX, padY),
            end = Offset(padX, size.height - padY),
            strokeWidth = 3f
        )
        drawLine(
            color = axisColor,
            start = Offset(padX, size.height - padY),
            end = Offset(size.width - padX, size.height - padY),
            strokeWidth = 3f
        )

        // Mean reference dashed line
        if (meanValue != null) {
            val normMean = ((meanValue.toFloat() - minVal) / span).coerceIn(0f, 1f)
            val meanY = (size.height - padY) - (normMean * h)
            drawLine(
                color = meanColor,
                start = Offset(padX, meanY),
                end = Offset(size.width - padX, meanY),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            )
        }

        // Polyline
        val stepX = if (entries.size > 1) w / (entries.size - 1) else 0f
        val path = Path()
        val offsets = entries.mapIndexed { idx, entry ->
            val x = padX + (idx * stepX)
            val norm = ((entry.value.toFloat() - minVal) / span).coerceIn(0f, 1f)
            val y = (size.height - padY) - (norm * h)
            Offset(x, y)
        }

        offsets.forEachIndexed { idx, pt ->
            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )

        offsets.forEach { pt ->
            drawCircle(
                color = pointColor,
                radius = 9f,
                center = pt
            )
        }
    }
}
