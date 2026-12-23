package dev.georgejr.fitme.ui.meal

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.ui.theme.FitMeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MealEditSelectorArrowTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should show the arrow in the closed selector only`() {
        setContent(type = MealType.BREAKFAST)

        composeRule.onNodeWithText("café da manhã", substring = true).assertExists()
        composeRule.onAllNodesWithTag(MEAL_TYPE_SELECTOR_ARROW_TAG, useUnmergedTree = true)
            .assertCountEquals(1)
        composeRule.onAllNodesWithText("café da manhã", substring = true, useUnmergedTree = true)
            .assertCountEquals(1)
        composeRule.onAllNodesWithTag(MEAL_TYPE_SELECTOR_ARROW_TAG, useUnmergedTree = true)[0]
            .fetchSemanticsNode()
    }

    @Test
    fun `should keep the arrow on the expanded current row and omit it from the options`() {
        setContent(type = MealType.BREAKFAST)

        composeRule.onNodeWithText("café da manhã", substring = true).performClick()

        composeRule.onAllNodesWithTag(MEAL_TYPE_SELECTOR_ARROW_TAG, useUnmergedTree = true)
            .assertCountEquals(1)
        val arrow = composeRule
            .onAllNodesWithTag(MEAL_TYPE_SELECTOR_ARROW_TAG, useUnmergedTree = true)[0]
            .fetchSemanticsNode()
            .boundsInRoot
        val labels = composeRule
            .onAllNodesWithText("café da manhã", substring = true, useUnmergedTree = true)
            .fetchSemanticsNodes()
            .map { it.boundsInRoot }
            .sortedBy { it.top }
        assertThat(labels).hasSize(2)
        val header = labels.first()
        val option = labels.last()

        assertThat(arrow.center.y).isWithin(1f).of(header.center.y)
        assertThat(arrow.top).isLessThan(option.top)
        assertThat(arrow.center.y).isNotWithin(1f).of(option.center.y)
        composeRule.onNodeWithText("almoço").assertExists()
        composeRule.onNodeWithText("janta").assertExists()
        composeRule.onNodeWithText("outros").assertExists()
    }

    private fun setContent(type: MealType) {
        composeRule.setContent {
            FitMeTheme {
                MealEditScreen(
                    state = MealEditUiState(loading = false, type = type),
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
    }
}
