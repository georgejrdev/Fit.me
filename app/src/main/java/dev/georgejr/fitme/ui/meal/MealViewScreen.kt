package dev.georgejr.fitme.ui.meal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.nutrition.NutritionCalculator
import dev.georgejr.fitme.ui.common.BackHeader
import dev.georgejr.fitme.ui.common.FitMeShape
import dev.georgejr.fitme.ui.theme.FitMeType
import dev.georgejr.fitme.ui.theme.Ink
import dev.georgejr.fitme.ui.theme.PanelLight

/** Read-only meal (frame `4:302`): the description card, then the eight reduced nutrient rows. */
@Composable
fun MealViewScreen(
    state: MealViewUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val meal = state.meal

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 32.dp, end = 32.dp, top = 32.dp, bottom = 24.dp),
    ) {
        BackHeader(onBack = onBack)
        Spacer(modifier = Modifier.height(15.dp))

        when {
            state.loading -> Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = Ink)
            }

            meal == null -> Text(
                text = stringResource(R.string.meal_not_found),
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                style = FitMeType.description14,
                color = Ink,
            )

            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 96.dp)
                        .background(PanelLight, FitMeShape)
                        .border(BorderStroke(1.dp, Ink), FitMeShape)
                        .padding(16.dp),
                ) {
                    Text(
                        text = meal.items.joinToString(separator = "; ") { it.snapshot.foodName } + ";",
                        style = FitMeType.counter12,
                        color = Ink,
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
                NutrientSummary(totals = NutritionCalculator.mealTotal(meal.items))
            }
        }
    }
}
