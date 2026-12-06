package dev.georgejr.fitme

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MainActivityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    /**
     * The original assertion looked for the "Fit.me" placeholder title. The frame has no top bar
     * (D-17), so the placeholder is gone and the test now checks the home frame and the bottom bar.
     */
    @Test
    fun `should render the home frame and bottom bar`() {
        composeRule.onNodeWithText("registrar uma nova refeição").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Início").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Metas").assertIsDisplayed()
    }
}
