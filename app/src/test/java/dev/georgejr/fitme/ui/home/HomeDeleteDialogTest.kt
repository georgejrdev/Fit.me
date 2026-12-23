package dev.georgejr.fitme.ui.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Meal
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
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
class HomeDeleteDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should show the delete message and keep the meal on cancel`() {
        var deleted: Long? = null
        setContent(onDelete = { deleted = it })

        composeRule.onNodeWithContentDescription("Excluir refeição").performScrollTo().performClick()
        composeRule.onNodeWithText("Excluir refeição?").assertIsDisplayed()
        composeRule.onNodeWithText("A refeição e seus alimentos serão removidos.")
            .assertIsDisplayed()
        composeRule.onNodeWithText("cancelar").performClick()

        assertThat(deleted).isNull()
        composeRule.onNodeWithText("Excluir refeição?").assertDoesNotExist()
    }

    @Test
    fun `should delete the meal when the dialog is confirmed`() {
        var deleted: Long? = null
        setContent(onDelete = { deleted = it })

        composeRule.onNodeWithContentDescription("Excluir refeição").performScrollTo().performClick()
        composeRule.onNodeWithText("excluir").performClick()

        assertThat(deleted).isEqualTo(1L)
    }

    private fun setContent(onDelete: (Long) -> Unit) {
        composeRule.setContent {
            FitMeTheme {
                HomeScreen(
                    state = HomeUiState(
                        date = DATE,
                        meals = listOf(MEAL),
                        consumed = Nutrients(kcal = 260.0),
                        goal = Nutrients(kcal = 2000.0),
                        pinned = listOf(Nutrient.PROTEIN, Nutrient.CARBS),
                    ),
                    onOpenNutrients = {},
                    onNewMeal = {},
                    onViewMeal = {},
                    onEditMeal = {},
                    onDeleteMeal = onDelete,
                )
            }
        }
    }

    private companion object {
        val DATE: LocalDate = LocalDate.parse("2026-12-04")
        val CREATED_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")

        val MEAL: MealWithItems = MealWithItems(
            meal = Meal(
                id = 1,
                localDate = DATE,
                type = MealType.BREAKFAST,
                createdAt = CREATED_AT,
                updatedAt = CREATED_AT,
            ),
            items = emptyList(),
        )
    }
}
