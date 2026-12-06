package dev.georgejr.fitme.ui.nutrients

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.nutrition.NutrientProgress
import dev.georgejr.fitme.domain.nutrition.ProgressCalculator
import dev.georgejr.fitme.ui.common.BackHeader
import dev.georgejr.fitme.ui.common.FitMeShape
import dev.georgejr.fitme.ui.home.DayCounters
import dev.georgejr.fitme.ui.home.HomeUiState
import dev.georgejr.fitme.ui.theme.CarbsBar
import dev.georgejr.fitme.ui.theme.ErrorRed
import dev.georgejr.fitme.ui.theme.FatBar
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.KcalBar
import dev.georgejr.fitme.ui.theme.MonoBar
import dev.georgejr.fitme.ui.theme.Paper
import dev.georgejr.fitme.ui.theme.PolyBar
import dev.georgejr.fitme.ui.theme.ProteinBar
import dev.georgejr.fitme.ui.theme.SaturatedBar
import dev.georgejr.fitme.ui.theme.SodiumBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * The eight nutrient bars (frame `4:14`).
 *
 * The header repeats Home's day summary. Each bar is the nutrient's own colour; a goal that is
 * exceeded turns the bar red (`#FF0000`, as the frame's layer note states). Calories are not
 * pinnable because they already live in the ring. A third pin shows the frame `16:456` black banner
 * with red text at the top, not a bottom snackbar.
 */
@Composable
fun NutrientDetailScreen(
    state: HomeUiState,
    onTogglePin: (Nutrient) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    pinLimitEvents: Flow<Unit> = emptyFlow(),
) {
    val progress = ProgressCalculator.progress(state.consumed, state.goal ?: Nutrients.ZERO)
    var showLimitBanner by remember { mutableStateOf(false) }

    LaunchedEffect(pinLimitEvents) {
        pinLimitEvents.collect {
            showLimitBanner = true
            delay(4_000)
            showLimitBanner = false
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 32.dp, end = 32.dp, top = 25.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                DayCounters(
                    consumed = state.consumed,
                    goal = state.goal,
                    pinned = state.pinned,
                )
            }
            item {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    BackHeader(onBack = onBack)
                }
            }
            items(items = progress, key = { it.nutrient.name }) { item ->
                NutrientBar(
                    progress = item,
                    pinned = item.nutrient in state.pinned,
                    onTogglePin = onTogglePin,
                )
            }
        }

        if (showLimitBanner) {
            Text(
                text = stringResource(R.string.nutrient_pin_limit),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(start = 32.dp, end = 32.dp, top = 25.dp)
                    .fillMaxWidth()
                    .background(Ink, FitMeShape)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                style = FitMeType.caption10,
                color = ErrorRed,
            )
        }
    }
}

@Composable
private fun NutrientBar(
    progress: NutrientProgress,
    pinned: Boolean,
    onTogglePin: (Nutrient) -> Unit,
) {
    val label = nutrientLabel(progress.nutrient)
    val unit = nutrientUnit(progress.nutrient)
    val text = if (progress.hasGoal) {
        stringResource(
            R.string.nutrient_with_goal_format,
            label,
            formatAmount(progress.nutrient, progress.consumed),
            formatAmount(progress.nutrient, progress.goal ?: 0.0),
            unit,
        )
    } else {
        stringResource(
            R.string.nutrient_without_goal_format,
            label,
            formatAmount(progress.nutrient, progress.consumed),
            unit,
        )
    }
    val stateDescription = if (!progress.hasGoal) {
        stringResource(R.string.nutrient_no_goal)
    } else if (progress.isExceeded) {
        stringResource(R.string.nutrient_over_goal)
    } else {
        stringResource(R.string.nutrient_within_goal)
    }
    val barColor = when {
        progress.hasGoal && progress.isExceeded -> ErrorRed
        else -> barColor(progress.nutrient)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(FitMeShape)
            .background(Paper)
            .border(BorderStroke(1.dp, Ink), FitMeShape)
            .semantics { contentDescription = stateDescription },
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .padding(start = 8.dp, end = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = text,
                    style = FitMeType.label12,
                    color = Ink,
                    textAlign = TextAlign.Start,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .background(barColor),
            )
        }

        // Calories live in the ring, so they are not pinnable (frame `4:14`).
        if (progress.nutrient != Nutrient.KCAL) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(48.dp)
                    .clickable(role = Role.Button) { onTogglePin(progress.nutrient) },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(
                        if (pinned) R.drawable.ic_star_filled else R.drawable.ic_star_outline,
                    ),
                    contentDescription = stringResource(
                        if (pinned) R.string.nutrient_unpin else R.string.nutrient_pin,
                    ),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

private fun barColor(nutrient: Nutrient): androidx.compose.ui.graphics.Color = when (nutrient) {
    Nutrient.KCAL -> KcalBar
    Nutrient.PROTEIN -> ProteinBar
    Nutrient.CARBS -> CarbsBar
    Nutrient.FAT_TOTAL -> FatBar
    Nutrient.FAT_SATURATED -> SaturatedBar
    Nutrient.FAT_POLY -> PolyBar
    Nutrient.FAT_MONO -> MonoBar
    Nutrient.SODIUM -> SodiumBar
}
