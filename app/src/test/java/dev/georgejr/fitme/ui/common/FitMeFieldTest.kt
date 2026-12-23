package dev.georgejr.fitme.ui.common

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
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
class FitMeFieldTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should give the field a 48 dp target and expose its label when a label is provided`() {
        composeRule.setContent {
            FitMeTheme {
                FitMeField(
                    value = "",
                    onValueChange = {},
                    placeholder = "Digite",
                    label = "Calorias",
                )
            }
        }

        val bounds = composeRule.onNodeWithContentDescription("Calorias").fetchSemanticsNode().boundsInRoot
        val target = with(composeRule.density) { 48.dp.toPx() }

        assertThat(bounds.height).isAtLeast(target)
        assertThat(bounds.width).isAtLeast(target)
        composeRule.onNodeWithText("Digite").assertExists()
    }

    @Test
    fun `should accept text input through the merged field semantics when the user types`() {
        var value by mutableStateOf("")
        composeRule.setContent {
            FitMeTheme {
                FitMeField(
                    value = value,
                    onValueChange = { value = it },
                    placeholder = "Nome",
                )
            }
        }

        composeRule.onNodeWithContentDescription("Nome").performTextInput("Arroz")
        composeRule.waitForIdle()

        assertThat(value).isEqualTo("Arroz")
    }
}
