package dev.georgejr.fitme.ui.goals

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.ui.theme.FitMeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GoalsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should render the eight editable goals with units`() {
        composeRule.setContent {
            FitMeTheme {
                GoalsScreen(
                    state = GoalsUiState(
                        values = Nutrient.values().associateWith { "" },
                        loading = false,
                    ),
                    onValueChange = { _, _ -> },
                    onSave = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("metas").assertIsDisplayed()
        composeRule.onNodeWithText("Proteínas").assertIsDisplayed()
        composeRule.onNodeWithText("KCAL").assertIsDisplayed()
        composeRule.onNodeWithText("mg").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("salvar").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `should show the error when a goal is negative`() {
        composeRule.setContent {
            FitMeTheme {
                GoalsScreen(
                    state = GoalsUiState(
                        values = Nutrient.values().associateWith { "" },
                        loading = false,
                        error = GoalError.NEGATIVE,
                    ),
                    onValueChange = { _, _ -> },
                    onSave = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("As metas não podem ser negativas.").performScrollTo().assertIsDisplayed()
    }
}
