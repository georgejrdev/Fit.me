package dev.georgejr.fitme.ui.common

import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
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
@Config(sdk = [35], qualifiers = "w390dp-h800dp")
class FitMeDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should clamp the dialog width to 320 dp when the screen is wider`() {
        var dismissed = false
        composeRule.setContent {
            FitMeTheme {
                FitMeDialog(
                    onDismissRequest = { dismissed = true },
                    title = "Título",
                    message = "Mensagem",
                    actions = {
                        FitMeDialogAction(text = "ok", onClick = {})
                    },
                )
            }
        }

        val width = composeRule.onNodeWithTag(FIT_ME_DIALOG_TAG).fetchSemanticsNode().boundsInRoot.width
        val expected = with(composeRule.density) { 320.dp.toPx() }

        assertThat(width).isWithin(1f).of(expected)
        assertThat(dismissed).isFalse()
    }

    @Test
    fun `should give each dialog action a 48 dp target when rendered`() {
        var clicked = false
        composeRule.setContent {
            FitMeTheme {
                FitMeDialog(
                    onDismissRequest = {},
                    title = "Título",
                    message = "Mensagem",
                    actions = {
                        FitMeDialogAction(text = "ok", onClick = { clicked = true })
                    },
                )
            }
        }

        composeRule.onNodeWithText("ok")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
            .performClick()

        assertThat(clicked).isTrue()
    }
}
