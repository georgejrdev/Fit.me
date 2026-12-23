package dev.georgejr.fitme.ui.meal

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.ReferenceUnit
import dev.georgejr.fitme.ui.theme.FitMeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MealEditAccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should give the selected food quantity a 48 dp target with a label`() {
        composeRule.setContent {
            FitMeTheme {
                MealEditScreen(
                    state = MealEditUiState(
                        loading = false,
                        picker = FoodPickerState(expandedFoodId = FOOD.id),
                        catalog = listOf(FOOD),
                    ),
                    onBack = {},
                    onTypeChange = {},
                    onAddFood = {},
                    onRemoveItem = {},
                    onSave = {},
                    onClosePicker = {},
                    onQueryChange = {},
                    onFoodClick = {},
                    onQuantityChange = {},
                    onAddSelected = {},
                    onCreateFood = {},
                    onEditFood = {},
                )
            }
        }

        val bounds = composeRule.onNodeWithContentDescription("Inserir quantidade")
            .fetchSemanticsNode()
            .boundsInRoot
        val target = with(composeRule.density) { 48.dp.toPx() }

        assertThat(bounds.height).isAtLeast(target)
        assertThat(bounds.width).isAtLeast(target)
    }

    private companion object {
        val CREATED_AT: Instant = Instant.parse("2026-12-05T12:00:00Z")

        val FOOD: Food = Food(
            id = 1,
            name = "Arroz",
            brand = "Camil",
            referenceQuantity = 100.0,
            unit = ReferenceUnit.GRAM,
            nutrients = Nutrients(kcal = 130.0, proteinG = 2.8),
            createdAt = CREATED_AT,
            updatedAt = CREATED_AT,
        )
    }
}
