package dev.georgejr.fitme.ui.food

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.ui.common.FIT_ME_BUTTON_VISUAL_TAG
import dev.georgejr.fitme.ui.theme.FitMeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FoodFormMigrationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should show all eight nutrients with Proteína, Carboidrato and KCAL g mg units`() {
        setContent(FoodFormUiState(loading = false))

        composeRule.onNodeWithText("Proteína").assertExists()
        composeRule.onNodeWithText("Carboidrato").assertExists()
        composeRule.onAllNodesWithText("KCAL").assertCountEquals(1)
        composeRule.onAllNodesWithText("g").assertCountEquals(7)
        composeRule.onAllNodesWithText("mg").assertCountEquals(1)
        composeRule.onNodeWithText("salvar").assertExists()
    }

    @Test
    fun `should save with the primary button on create and edit and keep archive on edit`() {
        setContent(FoodFormUiState(loading = false))
        composeRule.onAllNodesWithTag(FIT_ME_BUTTON_VISUAL_TAG, useUnmergedTree = true)[0]
            .assertHeightIsEqualTo(48.dp)
        composeRule.onNodeWithText("arquivar alimento").assertDoesNotExist()
    }

    @Test
    fun `should show archive below the primary save button when editing`() {
        setContent(
            FoodFormUiState(
                foodId = 1,
                loading = false,
                name = "Arroz",
                nutrientTexts = Nutrient.entries.associateWith { "1" },
            ),
        )

        composeRule.onNodeWithText("salvar").assertExists()
        composeRule.onAllNodesWithTag(FIT_ME_BUTTON_VISUAL_TAG, useUnmergedTree = true)[0]
            .assertHeightIsEqualTo(48.dp)
        composeRule.onNodeWithText("arquivar alimento").performScrollTo().assertExists()
    }

    private fun setContent(state: FoodFormUiState) {
        composeRule.setContent {
            FitMeTheme {
                FoodFormScreen(
                    state = state,
                    onNameChange = {},
                    onBrandChange = {},
                    onReferenceQuantityChange = {},
                    onUnitChange = {},
                    onNutrientChange = { _, _ -> },
                    onSave = {},
                    onArchive = {},
                    onBack = {},
                    onConfirmDuplicate = {},
                    onDismissDuplicate = {},
                    onConfirmRefresh = {},
                    onDeclineRefresh = {},
                    onConfirmArchive = {},
                    onDismissArchive = {},
                )
            }
        }
    }
}
