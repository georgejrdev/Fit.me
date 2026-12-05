package dev.georgejr.fitme.ui.meal

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.georgejr.fitme.domain.model.Meal
import dev.georgejr.fitme.domain.model.MealItem
import dev.georgejr.fitme.domain.model.MealItemSnapshot
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.ReferenceUnit
import dev.georgejr.fitme.ui.theme.FitMeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MealViewScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should list the foods and the meal nutrients`() {
        composeRule.setContent {
            FitMeTheme {
                MealViewScreen(
                    state = MealViewUiState(loading = false, meal = MEAL),
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Arroz; Feijão;").assertIsDisplayed()
        composeRule.onNodeWithText("Calorias: 260 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("Proteína: 8,8 g").assertExists()
    }

    @Test
    fun `should tell the user when the meal no longer exists`() {
        composeRule.setContent {
            FitMeTheme {
                MealViewScreen(state = MealViewUiState(loading = false, meal = null), onBack = {})
            }
        }

        composeRule.onNodeWithText("Refeição não encontrada.").assertIsDisplayed()
    }

    private companion object {
        val CREATED_AT: Instant = Instant.parse("2026-12-05T12:00:00Z")

        val MEAL: MealWithItems = MealWithItems(
            meal = Meal(
                id = 1,
                localDate = LocalDate.parse("2026-12-05"),
                type = MealType.LUNCH,
                createdAt = CREATED_AT,
                updatedAt = CREATED_AT,
            ),
            items = listOf(
                item(foodName = "Arroz", kcal = 130.0, proteinG = 2.8),
                item(foodName = "Feijão", kcal = 130.0, proteinG = 6.0),
            ),
        )

        fun item(
            foodName: String,
            kcal: Double,
            proteinG: Double,
        ): MealItem = MealItem(
            mealId = 1,
            foodId = 1,
            snapshot = MealItemSnapshot(
                foodName = foodName,
                unit = ReferenceUnit.GRAM,
                referenceQuantity = 100.0,
                nutrients = Nutrients(kcal = kcal, proteinG = proteinG),
            ),
            quantity = 100.0,
            createdAt = CREATED_AT,
        )
    }
}
