package dev.georgejr.fitme.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.ui.common.FitMeCounterShape
import dev.georgejr.fitme.ui.format.formatKcal
import dev.georgejr.fitme.ui.format.formatNumber
import dev.georgejr.fitme.ui.nutrients.nutrientShortLabel
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.Paper

/**
 * The day summary shared by Home and the nutrient detail frame (`1:3`, `4:14`): the double black
 * kcal ring in the middle and the two pinned nutrient counters at the sides.
 *
 * The frame has no progress arc — the ring is a plain double black circle.
 */
@Composable
fun DayCounters(
    consumed: Nutrients,
    goal: Nutrients?,
    pinned: List<Nutrient>,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(128.dp)
            .padding(horizontal = 3.dp),
    ) {
        PinnedCounter(
            nutrient = pinned.getOrNull(0),
            consumed = consumed,
            modifier = Modifier.align(Alignment.CenterStart),
        )
        KcalRing(
            consumed = consumed.kcal,
            goal = goal?.kcal,
            modifier = Modifier.align(Alignment.Center),
        )
        PinnedCounter(
            nutrient = pinned.getOrNull(1),
            consumed = consumed,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}

@Composable
private fun KcalRing(
    consumed: Double,
    goal: Double?,
    modifier: Modifier = Modifier,
) {
    val target = goal?.takeIf { it > 0.0 }

    Box(modifier = modifier.size(128.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Ink,
                radius = size.minDimension / 2 - 1.dp.toPx(),
                style = Stroke(width = 2.dp.toPx()),
            )
            drawCircle(
                color = Ink,
                radius = size.minDimension / 2 - 10.dp.toPx(),
                style = Stroke(width = 1.dp.toPx()),
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = if (target != null) {
                    stringResource(R.string.home_kcal_format, formatKcal(consumed), formatKcal(target))
                } else {
                    formatKcal(consumed)
                },
                style = FitMeType.title16,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.home_kcal),
                style = FitMeType.label12,
                color = Ink,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PinnedCounter(
    nutrient: Nutrient?,
    consumed: Nutrients,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(64.dp)
            .background(Paper, FitMeCounterShape)
            .border(BorderStroke(1.dp, Ink), FitMeCounterShape),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
                .border(BorderStroke(1.dp, Ink), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (nutrient != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatNumber(consumed.amountOf(nutrient), maxFractionDigits = 0),
                        style = FitMeType.counter12,
                        color = Ink,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = nutrientShortLabel(nutrient),
                        style = FitMeType.caption10,
                        color = Ink,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
