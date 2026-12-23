package dev.georgejr.fitme.ui.common

import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.ui.theme.FitMeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FitMeBottomBarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should expose the selected home tab and no click on the mode buttons`() {
        composeRule.setContent {
            FitMeTheme {
                FitMeBottomBar(
                    current = FitMeTab.Home,
                    onHome = {},
                    onGoals = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("Início")
            .assertIsSelected()
            .assertHeightIsEqualTo(48.dp)
        composeRule.onNodeWithContentDescription("Metas")
            .assertIsNotSelected()
            .assertHeightIsEqualTo(48.dp)
        composeRule.onNodeWithContentDescription("calorias")
            .assertHasNoClickAction()
            .assertHeightIsEqualTo(48.dp)
        composeRule.onNodeWithContentDescription("exercícios")
            .assertHasNoClickAction()
            .assertHeightIsEqualTo(48.dp)
    }

    @Test
    fun `should expose the selected goals tab and navigate on click`() {
        var homeClicked = false
        var goalsClicked = false
        composeRule.setContent {
            FitMeTheme {
                FitMeBottomBar(
                    current = FitMeTab.Goals,
                    onHome = { homeClicked = true },
                    onGoals = { goalsClicked = true },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Metas").assertIsSelected()
        composeRule.onNodeWithContentDescription("Início")
            .assertIsNotSelected()
            .performClick()
        composeRule.onNodeWithContentDescription("Metas").performClick()

        assertThat(homeClicked).isTrue()
        assertThat(goalsClicked).isTrue()
    }
}
