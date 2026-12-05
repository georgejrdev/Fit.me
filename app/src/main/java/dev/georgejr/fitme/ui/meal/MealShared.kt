package dev.georgejr.fitme.ui.meal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.ui.nutrients.formatAmount
import dev.georgejr.fitme.ui.nutrients.nutrientLabel
import dev.georgejr.fitme.ui.nutrients.nutrientUnit

/** The "voltar" link every meal screen shows at the top. */
@Composable
internal fun MealBackRow(onBack: () -> Unit) {
    TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
        Text(text = stringResource(R.string.back))
    }
}

/** The eight nutrient boxes from frames `4:200`, `13:208` and `4:302`. */
@Composable
internal fun NutrientSummary(totals: Nutrients) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Nutrient.entries.forEach { nutrient ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Text(
                    text = "${nutrientLabel(nutrient)}: " +
                        "${formatAmount(nutrient, totals.amountOf(nutrient))} ${nutrientUnit(nutrient)}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
