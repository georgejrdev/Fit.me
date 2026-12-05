package dev.georgejr.fitme.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.ui.format.formatKcal
import dev.georgejr.fitme.ui.format.formatNumber
import dev.georgejr.fitme.ui.nutrients.nutrientShortLabel

/**
 * The kcal ring with the two pinned nutrient counters (frames `1:3` and `4:14`).
 *
 * Shared by Home and Nutrient detail so both show the same day summary.
 */
@Composable
fun DayCounters(
    consumed: Nutrients,
    goal: Nutrients?,
    pinned: List<Nutrient>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PinnedCounter(nutrient = pinned.getOrNull(0), consumed = consumed)
        KcalRing(consumed = consumed.kcal, goal = goal?.kcal)
        PinnedCounter(nutrient = pinned.getOrNull(1), consumed = consumed)
    }
}

@Composable
private fun KcalRing(
    consumed: Double,
    goal: Double?,
) {
    val target = goal?.takeIf { it > 0.0 }
    val ratio = target?.let { (consumed / it).coerceIn(0.0, 1.0).toFloat() } ?: 0f
    val exceeded = target != null && consumed > target
    val arcColor = if (exceeded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val ringColor = MaterialTheme.colorScheme.outline

    Box(modifier = Modifier.size(128.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 4.dp.toPx()
            val radius = size.minDimension / 2 - stroke / 2
            drawCircle(color = ringColor, radius = radius, style = Stroke(width = stroke))
            drawCircle(
                color = ringColor,
                radius = radius - 6.dp.toPx(),
                style = Stroke(width = 1.dp.toPx()),
            )
            if (ratio > 0f) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = 360f * ratio,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = Stroke(width = stroke),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (target != null) {
                    stringResource(R.string.home_kcal_format, formatKcal(consumed), formatKcal(target))
                } else {
                    formatKcal(consumed)
                },
                style = MaterialTheme.typography.titleMedium,
            )
            Text(text = stringResource(R.string.home_kcal), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun PinnedCounter(
    nutrient: Nutrient?,
    consumed: Nutrients,
) {
    Surface(
        modifier = Modifier.size(64.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (nutrient != null) {
                Text(
                    text = formatNumber(consumed.amountOf(nutrient), maxFractionDigits = 0),
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = nutrientShortLabel(nutrient),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}
