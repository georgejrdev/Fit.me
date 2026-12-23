package dev.georgejr.fitme.ui.meal

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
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
class MealEditDeleteItemDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should ask confirmation and keep the item on cancel`() {
        var removed: Long? = null
        setContent(onRemoveItem = { removed = it })

        composeRule.onNodeWithContentDescription("Remover alimento").performClick()

        assertThat(removed).isNull()
        composeRule.onNodeWithText("Excluir alimento?").assertIsDisplayed()
        composeRule.onNodeWithText("O alimento será removido da refeição.").assertIsDisplayed()

        composeRule.onNodeWithText("cancelar").performClick()

        assertThat(removed).isNull()
        composeRule.onNodeWithText("Excluir alimento?").assertDoesNotExist()
        composeRule.onNodeWithText("Arroz").assertIsDisplayed()
    }

    @Test
    fun `should remove the item only when the dialog is confirmed`() {
        var removed: Long? = null
        setContent(onRemoveItem = { removed = it })

        composeRule.onNodeWithContentDescription("Remover alimento").performClick()

        assertThat(removed).isNull()
        composeRule.onNodeWithText("Excluir alimento?").assertIsDisplayed()
        composeRule.onNodeWithText("excluir").performClick()

        assertThat(removed).isEqualTo(DRAFT.key)
        composeRule.onNodeWithText("Excluir alimento?").assertDoesNotExist()
    }

    private fun setContent(onRemoveItem: (Long) -> Unit) {
        composeRule.setContent {
            FitMeTheme {
                MealEditScreen(
                    state = MealEditUiState(
                        loading = false,
                        type = MealType.LUNCH,
                        items = listOf(DRAFT),
                    ),
                    onBack = {},
                    onTypeChange = {},
                    onAddFood = {},
                    onRemoveItem = onRemoveItem,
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

        val DRAFT: MealItemDraft = draftOf(FOOD, key = 7, text = "100", createdAt = CREATED_AT)!!
    }
}
