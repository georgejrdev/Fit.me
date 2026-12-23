package dev.georgejr.fitme.ui.meal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.ui.common.FitMeShape
import dev.georgejr.fitme.ui.common.fitMeTextHeight
import dev.georgejr.fitme.ui.nutrients.formatAmount
import dev.georgejr.fitme.ui.nutrients.nutrientLabel
import dev.georgejr.fitme.ui.nutrients.nutrientUnit
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink

/** The eight 32 dp reduced nutrient rows from frames `4:200`, `13:208` and `4:302` (R35). */
@Composable
internal fun NutrientSummary(totals: Nutrients) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Nutrient.entries.forEach { nutrient ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fitMeTextHeight(32.dp)
                    .border(BorderStroke(1.dp, Ink), FitMeShape)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = "${nutrientLabel(nutrient)}: " +
                        "${formatAmount(nutrient, totals.amountOf(nutrient))} ${nutrientUnit(nutrient)}",
                    style = FitMeType.label12,
                    color = Ink,
                )
            }
        }
    }
}
