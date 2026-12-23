package dev.georgejr.fitme.ui.common

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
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
class FitMeTopBarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should keep the bar 32 dp tall when the status bar inset is zero`() {
        composeRule.setContent {
            FitMeTheme {
                FitMeTopBar(modifier = Modifier.testTag("topBar"))
            }
        }

        val bounds = composeRule.onNodeWithTag("topBar").fetchSemanticsNode().boundsInRoot

        assertThat(bounds.height).isEqualTo(with(composeRule.density) { 32.dp.toPx() })
    }
}
