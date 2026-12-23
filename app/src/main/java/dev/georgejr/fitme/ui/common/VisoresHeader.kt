package dev.georgejr.fitme.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.ui.format.formatKcal
import dev.georgejr.fitme.ui.format.formatNumber
import dev.georgejr.fitme.ui.nutrients.nutrientShortLabel
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.Paper

/**
 * The 320×175 `cabeçalho - visores` shared by Home and the nutrient detail frame (`1:3`, `4:14`):
 * the 128 dp double kcal ring, two 64×64 pinned counters and the bottom link over a 248 dp rule.
 */
@Composable
fun VisoresHeader(
    consumed: Nutrients,
    goal: Nutrients?,
    pinned: List<Nutrient>,
    linkLabel: String,
    onLinkClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(modifier = Modifier.width(320.dp).height(175.dp)) {
            KcalRing(
                consumed = consumed.kcal,
                goal = goal?.kcal,
                modifier = Modifier.align(Alignment.TopCenter),
            )
            PinnedCounter(
                nutrient = pinned.getOrNull(0),
                consumed = consumed,
                modifier = Modifier.align(Alignment.TopStart).offset(y = 32.dp),
            )
            PinnedCounter(
                nutrient = pinned.getOrNull(1),
                consumed = consumed,
                modifier = Modifier.align(Alignment.TopEnd).offset(y = 32.dp),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 127.dp)
                    .width(248.dp)
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClick = onLinkClick),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = linkLabel,
                    style = FitMeType.caption10,
                    color = Ink,
                    textAlign = TextAlign.Center,
                )
            }
            ShortDivider(modifier = Modifier.align(Alignment.TopCenter).offset(y = 174.dp))
        }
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
            val outerRadius = (size.minDimension - 1.dp.toPx()) / 2f
            val innerRadius = (116.dp.toPx() - 1.dp.toPx()) / 2f
            drawCircle(color = Ink, radius = outerRadius, style = Stroke(width = 1.dp.toPx()))
            drawCircle(color = Ink, radius = innerRadius, style = Stroke(width = 1.dp.toPx()))
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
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
            .background(Paper, FitMeCounterShape)
            .border(BorderStroke(1.dp, Ink), FitMeCounterShape),
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 64.dp)
                .fitMeTextHeight(64.dp)
                .padding(4.dp)
                .border(BorderStroke(1.dp, Ink), RoundedCornerShape(14.dp)),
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
                        style = FitMeType.mini10,
                        color = Ink,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
