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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.nutrition.NutrientProgress
import dev.georgejr.fitme.domain.nutrition.ProgressCalculator
import dev.georgejr.fitme.ui.common.FitMeBottomRounded
import dev.georgejr.fitme.ui.common.FitMeDialog
import dev.georgejr.fitme.ui.common.FitMeDialogAction
import dev.georgejr.fitme.ui.common.FitMeTopRounded
import dev.georgejr.fitme.ui.common.VisoresHeader
import dev.georgejr.fitme.ui.common.fitMeTextHeight
import dev.georgejr.fitme.ui.home.HomeUiState
import dev.georgejr.fitme.ui.theme.ErrorRed
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.NutrientBar
import dev.georgejr.fitme.ui.theme.Paper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * The eight nutrient rows (frame `4:14`).
 *
 * The header is the shared `cabeçalho - visores` with a `voltar` link. Bars are `NutrientBar`; a
 * goal that is exceeded turns the bar red (`ErrorRed`, R6/R29). Calories are not pinnable because
 * they already live in the ring. A third pin shows the frame `16:456` error dialog.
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
    var showPinLimitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(pinLimitEvents) {
        pinLimitEvents.collect {
            showPinLimitDialog = true
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 32.dp, end = 32.dp, top = 25.dp, bottom = 24.dp),
        ) {
            item {
                VisoresHeader(
                    consumed = state.consumed,
                    goal = state.goal,
                    pinned = state.pinned,
                    linkLabel = stringResource(R.string.back),
                    onLinkClick = onBack,
                )
            }
            item { Spacer(modifier = Modifier.height(32.dp)) }
            items(items = progress, key = { it.nutrient.name }) { item ->
                NutrientBar(
                    progress = item,
                    pinned = item.nutrient in state.pinned,
                    onTogglePin = onTogglePin,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
        }

        if (showPinLimitDialog) {
            FitMeDialog(
                onDismissRequest = { showPinLimitDialog = false },
                message = stringResource(R.string.nutrient_pin_limit),
                actions = {
                    FitMeDialogAction(
                        text = stringResource(R.string.ok),
                        onClick = { showPinLimitDialog = false },
                    )
                },
            )
        }
    }
}

@Composable
private fun NutrientBar(
    progress: NutrientProgress,
    pinned: Boolean,
    onTogglePin: (Nutrient) -> Unit,
    modifier: Modifier = Modifier,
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
    val barColor = if (progress.hasGoal && progress.isExceeded) ErrorRed else NutrientBar

    Layout(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = stateDescription },
        content = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy((-1).dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fitMeTextHeight(32.dp)
                        .background(Paper, FitMeTopRounded)
                        .border(BorderStroke(1.dp, Ink), FitMeTopRounded)
                        .padding(start = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = text,
                        style = FitMeType.label12,
                        color = Ink,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .background(barColor, FitMeBottomRounded)
                        .border(BorderStroke(1.dp, Ink), FitMeBottomRounded),
                )
            }
            // Calories live in the ring, so they are not pinnable (frame `4:14`).
            if (progress.nutrient != Nutrient.KCAL) {
                Box(
                    modifier = Modifier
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
                        modifier = Modifier.size(18.dp).offset(x = 7.dp),
                    )
                }
            }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val column = measurables.first().measure(
            constraints.copy(
                minWidth = width,
                maxWidth = width,
                minHeight = 0,
                maxHeight = Constraints.Infinity,
            ),
        )
        val star = measurables.getOrNull(1)?.measure(
            Constraints.fixed(48.dp.roundToPx(), 48.dp.roundToPx()),
        )
        val height = column.height.coerceAtLeast(47.dp.roundToPx())
        layout(width, height) {
            column.placeRelative(0, 0)
            star?.placeRelative(width - star.width, -9.dp.roundToPx())
        }
    }
}
