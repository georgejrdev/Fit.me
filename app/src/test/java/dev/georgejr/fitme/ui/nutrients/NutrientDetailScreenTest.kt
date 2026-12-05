package dev.georgejr.fitme.ui.nutrients

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.ui.home.HomeUiState
import dev.georgejr.fitme.ui.theme.FitMeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class NutrientDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should mark a nutrient above its goal and leave the others within`() {
        composeRule.setContent {
            FitMeTheme {
                NutrientDetailScreen(
                    state = HomeUiState(
                        date = DATE,
                        consumed = Nutrients(kcal = 2124.0, proteinG = 91.0, carbsG = 1700.0),
                        goal = Nutrients(kcal = 2300.0, proteinG = 100.0, carbsG = 1600.0),
                        pinned = listOf(Nutrient.PROTEIN, Nutrient.CARBS),
                    ),
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Carboidratos: 1.700/1.600 g").assertExists()
        composeRule.onNodeWithText("Proteína: 91/100 g").assertExists()
        composeRule.onNodeWithContentDescription("acima da meta").assertExists()
    }

    @Test
    fun `should show a nutrient without goal without dividing by zero`() {
        composeRule.setContent {
            FitMeTheme {
                NutrientDetailScreen(
                    state = HomeUiState(
                        date = DATE,
                        consumed = Nutrients(sodiumMg = 55.0),
                        goal = null,
                        pinned = emptyList(),
                    ),
                    onBack = {},
                )
            }
        }

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Sódio: 55 mg"))
        composeRule.onNodeWithText("Sódio: 55 mg").assertExists()
        composeRule.onAllNodesWithContentDescription("acima da meta").assertCountEquals(0)
    }

    @Test
    fun `should show sem meta and no bar when every goal is zero`() {
        composeRule.setContent {
            FitMeTheme {
                NutrientDetailScreen(
                    state = HomeUiState(
                        date = DATE,
                        consumed = Nutrients(sodiumMg = 55.0),
                        goal = Nutrients.ZERO,
                        pinned = emptyList(),
                    ),
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Calorias: 0 kcal").assertIsDisplayed()
        composeRule.onAllNodesWithText("sem meta").onFirst().assertIsDisplayed()
        composeRule.onAllNodesWithContentDescription("dentro da meta").assertCountEquals(0)
        composeRule.onAllNodesWithContentDescription("acima da meta").assertCountEquals(0)
    }

    private companion object {
        val DATE: LocalDate = LocalDate.parse("2026-12-04")
    }
}
