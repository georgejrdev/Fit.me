package dev.georgejr.fitme.ui.meal

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.MealType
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
class MealEditScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should show the items and the meal nutrient totals`() {
        setContent(
            MealEditUiState(
                loading = false,
                type = MealType.LUNCH,
                items = listOf(DRAFT),
            ),
        )

        composeRule.onNodeWithText("Arroz").assertIsDisplayed()
        composeRule.onNodeWithText("100 g").assertIsDisplayed()
        composeRule.onNodeWithText("Calorias: 130 kcal").assertExists()
        composeRule.onNodeWithText("Proteína: 2,8 g").assertExists()
        composeRule.onNodeWithText("salvar").assertIsEnabled()
    }

    @Test
    fun `should not save a meal without items`() {
        setContent(MealEditUiState(loading = false))

        composeRule.onNodeWithText("Nenhum alimento adicionado.").assertIsDisplayed()
        composeRule.onNodeWithText("salvar").assertIsNotEnabled()
    }

    @Test
    fun `should reveal the quantity below the selected food`() {
        setContent(
            MealEditUiState(
                loading = false,
                picker = FoodPickerState(expandedFoodId = FOOD.id),
                catalog = listOf(FOOD),
            ),
        )

        composeRule.onNodeWithText("Arroz").assertIsDisplayed()
        composeRule.onNodeWithText("Inserir quantidade").assertExists()
        composeRule.onNodeWithText("adicionar à refeição").assertIsNotEnabled()
    }

    @Test
    fun `should enable adding only with a valid quantity`() {
        var added = false
        setContent(
            MealEditUiState(
                loading = false,
                picker = FoodPickerState(expandedFoodId = FOOD.id, quantityText = "100"),
                catalog = listOf(FOOD),
            ),
            onAddSelected = { added = true },
        )

        composeRule.onNodeWithText("adicionar à refeição").assertIsEnabled().performClick()

        assertThat(added).isTrue()
    }

    @Test
    fun `should expand the meal type options inline and collapse on selection`() {
        var changed: MealType? = null
        setContent(
            MealEditUiState(loading = false, type = MealType.BREAKFAST),
            onTypeChange = { changed = it },
        )

        composeRule.onNodeWithText("Café da manhã", substring = true).performClick()

        composeRule.onAllNodesWithText("Café da manhã", substring = true).assertCountEquals(2)
        composeRule.onNodeWithText("Almoço").assertExists()
        composeRule.onNodeWithText("Janta").assertExists()
        composeRule.onNodeWithText("Outros").assertExists()

        composeRule.onNodeWithText("Almoço").performClick()

        assertThat(changed).isEqualTo(MealType.LUNCH)
        composeRule.onAllNodesWithText("Janta").assertCountEquals(0)
        composeRule.onAllNodesWithText("Outros").assertCountEquals(0)
        composeRule.onNodeWithText("Café da manhã", substring = true).assertExists()
    }

    private fun setContent(
        state: MealEditUiState,
        onAddSelected: () -> Unit = {},
        onTypeChange: (MealType) -> Unit = {},
    ) {
        composeRule.setContent {
            FitMeTheme {
                MealEditScreen(
                    state = state,
                    onBack = {},
                    onTypeChange = onTypeChange,
                    onAddFood = {},
                    onRemoveItem = {},
                    onSave = {},
                    onClosePicker = {},
                    onQueryChange = {},
                    onFoodClick = {},
                    onQuantityChange = {},
                    onAddSelected = onAddSelected,
                    onCreateFood = {},
                    onEditFood = {},
                )
            }
        }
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

        val DRAFT: MealItemDraft = draftOf(FOOD, key = 1, text = "100", createdAt = CREATED_AT)!!
    }
}
