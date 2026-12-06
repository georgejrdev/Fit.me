package dev.georgejr.fitme

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.georgejr.fitme.core.AppContainer
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * AC-24: a forced database failure shows the error screen instead of crashing or wiping data.
 *
 * [FailingApplication] replaces the real graph with a container factory that throws, so the test
 * never depends on a corrupt file or a specific migration.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = FailingApplication::class)
class MainActivityErrorTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `should show the error screen when the database cannot open`() {
        composeRule.onNodeWithText("Não foi possível abrir seus dados").assertIsDisplayed()
    }
}

class FailingApplication : FitMeApplication() {
    override fun createContainer(): AppContainer = throw IllegalStateException("forced database failure")
}
