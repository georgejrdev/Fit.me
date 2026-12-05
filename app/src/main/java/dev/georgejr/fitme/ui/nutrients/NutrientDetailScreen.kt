package dev.georgejr.fitme.ui.nutrients

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.nutrition.NutrientProgress
import dev.georgejr.fitme.domain.nutrition.ProgressCalculator
import dev.georgejr.fitme.ui.home.DayCounters
import dev.georgejr.fitme.ui.home.HomeUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * The eight nutrient bars (frame `4:14`).
 *
 * The header repeats Home's day summary, and each bar except calories carries a star that pins
 * or unpins the nutrient; a third pin shows the frame `16:456` snackbar (R7, AC-3).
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
    val snackbarHostState = remember { SnackbarHostState() }
    val limitMessage = stringResource(R.string.nutrient_pin_limit)

    LaunchedEffect(pinLimitEvents, limitMessage) {
        pinLimitEvents.collect { snackbarHostState.showSnackbar(limitMessage) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                DayCounters(
                    consumed = state.consumed,
                    goal = state.goal,
                    pinned = state.pinned,
                )
            }
            item {
                TextButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                    )
                    Text(
                        text = stringResource(R.string.back),
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
            item { HorizontalDivider() }
            items(items = progress, key = { it.nutrient.name }) { item ->
                NutrientBar(
                    progress = item,
                    pinned = item.nutrient in state.pinned,
                    onTogglePin = onTogglePin,
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
        )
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
    val stateDescription = stringResource(
        if (progress.isExceeded) R.string.nutrient_over_goal else R.string.nutrient_within_goal,
    )
    val barColor = if (progress.isExceeded) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = text,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (!progress.hasGoal) {
                    Text(
                        text = stringResource(R.string.nutrient_no_goal),
                        modifier = Modifier.padding(end = 8.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                // Calories live in the ring, so they are not pinnable (frame `4:14`).
                if (progress.nutrient != Nutrient.KCAL) {
                    IconButton(onClick = { onTogglePin(progress.nutrient) }) {
                        Icon(
                            imageVector = if (pinned) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = stringResource(
                                if (pinned) R.string.nutrient_unpin else R.string.nutrient_pin,
                            ),
                            tint = if (pinned) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
            if (progress.hasGoal) {
                LinearProgressIndicator(
                    progress = { (progress.ratio ?: 0.0).coerceIn(0.0, 1.0).toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .height(6.dp)
                        .semantics { contentDescription = stateDescription },
                    color = barColor,
                )
            }
        }
    }
}
