package dev.georgejr.fitme.ui.nutrients

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import dev.georgejr.fitme.ui.format.formatKcal
import dev.georgejr.fitme.ui.format.formatNumber
import dev.georgejr.fitme.ui.home.HomeUiState

@Composable
fun NutrientDetailScreen(
    state: HomeUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = ProgressCalculator.progress(state.consumed, state.goal ?: Nutrients.ZERO)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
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
        items(items = progress, key = { it.nutrient.name }) { item ->
            NutrientBar(progress = item, pinned = item.nutrient in state.pinned)
        }
    }
}

@Composable
private fun NutrientBar(
    progress: NutrientProgress,
    pinned: Boolean,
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
                if (pinned) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = stringResource(R.string.nutrient_pinned),
                        modifier = Modifier.size(18.dp),
                    )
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

@Composable
private fun nutrientLabel(nutrient: Nutrient): String = when (nutrient) {
    Nutrient.KCAL -> stringResource(R.string.nutrient_kcal)
    Nutrient.PROTEIN -> stringResource(R.string.nutrient_protein)
    Nutrient.CARBS -> stringResource(R.string.nutrient_carbs)
    Nutrient.FAT_TOTAL -> stringResource(R.string.nutrient_fat_total)
    Nutrient.FAT_SATURATED -> stringResource(R.string.nutrient_fat_saturated)
    Nutrient.FAT_POLY -> stringResource(R.string.nutrient_fat_poly)
    Nutrient.FAT_MONO -> stringResource(R.string.nutrient_fat_mono)
    Nutrient.SODIUM -> stringResource(R.string.nutrient_sodium)
}

private fun nutrientUnit(nutrient: Nutrient): String = when (nutrient) {
    Nutrient.KCAL -> "kcal"
    Nutrient.SODIUM -> "mg"
    else -> "g"
}

private fun formatAmount(
    nutrient: Nutrient,
    value: Double,
): String = when (nutrient) {
    Nutrient.KCAL -> formatKcal(value)
    Nutrient.SODIUM -> formatNumber(value, maxFractionDigits = 0)
    else -> formatNumber(value, maxFractionDigits = 1)
}
