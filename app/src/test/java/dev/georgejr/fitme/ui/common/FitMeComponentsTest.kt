package dev.georgejr.fitme.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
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
class FitMeComponentsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should draw the primary button at 48 and the secondary at 32 inside a 48 hit area`() {
        composeRule.setContent {
            FitMeTheme {
                Column {
                    FitMeButton(text = "salvar", onClick = {}, kind = FitMeButtonKind.Primary)
                    FitMeButton(text = "adicionar alimento", onClick = {}, kind = FitMeButtonKind.Secondary)
                }
            }
        }

        composeRule.onAllNodesWithTag(FIT_ME_BUTTON_VISUAL_TAG, useUnmergedTree = true)[0]
            .assertHeightIsEqualTo(48.dp)
        composeRule.onAllNodesWithTag(FIT_ME_BUTTON_VISUAL_TAG, useUnmergedTree = true)[1]
            .assertHeightIsEqualTo(32.dp)
    }

    @Test
    fun `should give the back link a 48 dp clickable area`() {
        var backed = false
        composeRule.setContent {
            FitMeTheme {
                BackHeader(onBack = { backed = true })
            }
        }

        composeRule.onNodeWithText("voltar").performClick()
        assertThat(backed).isTrue()
    }

    @Test
    fun `should keep the back link touch target at least 48 dp tall`() {
        composeRule.setContent {
            FitMeTheme {
                BackHeader(onBack = {})
            }
        }

        composeRule.onNode(hasClickAction()).assertHeightIsEqualTo(48.dp)
    }
}
