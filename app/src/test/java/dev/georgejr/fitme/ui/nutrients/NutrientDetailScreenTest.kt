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
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.ui.home.HomeUiState
import dev.georgejr.fitme.ui.theme.FitMeTheme
import kotlinx.coroutines.flow.MutableSharedFlow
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
                    onTogglePin = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Carboidrato: 1.700/1.600 g").assertExists()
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
                    onTogglePin = {},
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
                    onTogglePin = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Calorias: 0 KCAL").assertIsDisplayed()
        composeRule.onAllNodesWithContentDescription("sem meta").onFirst().assertExists()
        composeRule.onAllNodesWithContentDescription("dentro da meta").assertCountEquals(0)
        composeRule.onAllNodesWithContentDescription("acima da meta").assertCountEquals(0)
    }

    @Test
    @Config(sdk = [35], qualifiers = "w390dp-h1000dp")
    fun `should star only the seven non-calorie nutrients`() {
        composeRule.setContent {
            FitMeTheme {
                NutrientDetailScreen(
                    state = HomeUiState(
                        date = DATE,
                        consumed = Nutrients(kcal = 2124.0),
                        goal = Nutrients(kcal = 2300.0),
                        pinned = listOf(Nutrient.PROTEIN, Nutrient.CARBS),
                    ),
                    onTogglePin = {},
                    onBack = {},
                )
            }
        }

        composeRule.onAllNodesWithContentDescription("remover dos contadores").assertCountEquals(2)
        composeRule.onAllNodesWithContentDescription("fixar nos contadores").assertCountEquals(5)
        composeRule.onAllNodesWithContentDescription("fixado").assertCountEquals(0)
    }

    @Test
    fun `should toggle the pinned nutrient when the star is tapped`() {
        var toggled: Nutrient? = null
        composeRule.setContent {
            FitMeTheme {
                NutrientDetailScreen(
                    state = HomeUiState(
                        date = DATE,
                        consumed = Nutrients(kcal = 2124.0),
                        goal = Nutrients(kcal = 2300.0),
                        pinned = listOf(Nutrient.PROTEIN, Nutrient.CARBS),
                    ),
                    onTogglePin = { toggled = it },
                    onBack = {},
                )
            }
        }

        composeRule.onAllNodesWithContentDescription("remover dos contadores").onFirst().performClick()

        assertThat(toggled).isEqualTo(Nutrient.PROTEIN)
    }

    @Test
    fun `should show the exact error dialog when a third nutrient is attempted`() {
        val events = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        composeRule.setContent {
            FitMeTheme {
                NutrientDetailScreen(
                    state = HomeUiState(
                        date = DATE,
                        consumed = Nutrients(kcal = 2124.0),
                        goal = Nutrients(kcal = 2300.0),
                        pinned = listOf(Nutrient.PROTEIN, Nutrient.CARBS),
                    ),
                    onTogglePin = {},
                    onBack = {},
                    pinLimitEvents = events,
                )
            }
        }

        composeRule.runOnIdle { events.tryEmit(Unit) }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText(
                "O máximo de nutrientes marcados com estrela são dois",
            ).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("ok").performClick()
        composeRule.onAllNodesWithText(
            "O máximo de nutrientes marcados com estrela são dois",
        ).assertCountEquals(0)
    }

    private companion object {
        val DATE: LocalDate = LocalDate.parse("2026-12-04")
    }
}
