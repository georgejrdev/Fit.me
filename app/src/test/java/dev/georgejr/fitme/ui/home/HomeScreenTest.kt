package dev.georgejr.fitme.ui.home

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Meal
import dev.georgejr.fitme.domain.model.MealItem
import dev.georgejr.fitme.domain.model.MealItemSnapshot
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.model.Nutrient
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
class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should prompt for goals and show no meals when the day is empty`() {
        composeRule.setContent {
            FitMeTheme {
                HomeScreen(
                    state = HomeUiState(
                        date = DATE,
                        consumed = Nutrients.ZERO,
                        goal = null,
                        pinned = listOf(Nutrient.PROTEIN, Nutrient.CARBS),
                    ),
                    onOpenNutrients = {},
                    onNewMeal = {},
                    onSetGoals = {},
                    onViewMeal = {},
                    onEditMeal = {},
                    onDeleteMeal = {},
                )
            }
        }

        composeRule.onAllNodesWithText("0").assertCountEquals(3)
        composeRule.onNodeWithText("Defina suas metas para acompanhar seu dia.").assertIsDisplayed()
        composeRule.onNodeWithText("Nenhuma refeição registrada hoje.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `should list a meal with its foods and calories`() {
        composeRule.setContent {
            FitMeTheme {
                HomeScreen(
                    state = HomeUiState(
                        date = DATE,
                        meals = listOf(mealWithItems()),
                        consumed = Nutrients(kcal = 260.0, proteinG = 5.0, carbsG = 56.0),
                        goal = Nutrients(kcal = 2000.0),
                        pinned = listOf(Nutrient.PROTEIN, Nutrient.CARBS),
                    ),
                    onOpenNutrients = {},
                    onNewMeal = {},
                    onSetGoals = {},
                    onViewMeal = {},
                    onEditMeal = {},
                    onDeleteMeal = {},
                )
            }
        }

        composeRule.onNodeWithText("Café da manhã").assertIsDisplayed()
        composeRule.onNodeWithText("Arroz; Feijão").assertIsDisplayed()
        composeRule.onNodeWithText("Calorias: 260 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("260/2.000").assertIsDisplayed()
    }

    @Test
    fun `should keep the goals action reachable after goals are set`() {
        var goalsClicked = false
        composeRule.setContent {
            FitMeTheme {
                HomeScreen(
                    state = HomeUiState(
                        date = DATE,
                        consumed = Nutrients.ZERO,
                        goal = Nutrients(kcal = 2300.0),
                        pinned = listOf(Nutrient.PROTEIN, Nutrient.CARBS),
                    ),
                    onOpenNutrients = {},
                    onNewMeal = {},
                    onSetGoals = { goalsClicked = true },
                    onViewMeal = {},
                    onEditMeal = {},
                    onDeleteMeal = {},
                )
            }
        }

        composeRule.onNodeWithText("Defina suas metas para acompanhar seu dia.").assertDoesNotExist()
        composeRule.onNodeWithText("Definir metas").performClick().assertExists()
        assertThat(goalsClicked).isTrue()
    }

    @Test
    fun `should ask before deleting a meal`() {
        var deleted: Long? = null
        composeRule.setContent {
            FitMeTheme {
                HomeScreen(
                    state = HomeUiState(
                        date = DATE,
                        meals = listOf(mealWithItems()),
                        consumed = Nutrients(kcal = 260.0),
                        goal = Nutrients(kcal = 2000.0),
                        pinned = listOf(Nutrient.PROTEIN, Nutrient.CARBS),
                    ),
                    onOpenNutrients = {},
                    onNewMeal = {},
                    onSetGoals = {},
                    onViewMeal = {},
                    onEditMeal = {},
                    onDeleteMeal = { deleted = it },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Excluir refeição").performClick()
        composeRule.onNodeWithText("Excluir refeição?").assertIsDisplayed()
        composeRule.onNodeWithText("excluir").performClick()

        assertThat(deleted).isEqualTo(1L)
    }

    private fun mealWithItems(): MealWithItems = MealWithItems(
        meal = Meal(
            id = 1,
            localDate = DATE,
            type = MealType.BREAKFAST,
            createdAt = CREATED_AT,
            updatedAt = CREATED_AT,
        ),
        items = listOf(
            item(foodName = "Arroz", quantity = 100.0, kcal = 130.0),
            item(foodName = "Feijão", quantity = 100.0, kcal = 130.0),
        ),
    )

    private fun item(
        foodName: String,
        quantity: Double,
        kcal: Double,
    ): MealItem = MealItem(
        mealId = 1,
        foodId = 1,
        snapshot = MealItemSnapshot(
            foodName = foodName,
            unit = ReferenceUnit.GRAM,
            referenceQuantity = 100.0,
            nutrients = Nutrients(kcal = kcal),
        ),
        quantity = quantity,
        createdAt = CREATED_AT,
    )

    private companion object {
        val DATE: LocalDate = LocalDate.parse("2026-12-04")
        val CREATED_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")
    }
}
