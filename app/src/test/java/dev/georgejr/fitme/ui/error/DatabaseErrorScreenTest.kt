package dev.georgejr.fitme.ui.error

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.georgejr.fitme.ui.theme.FitMeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DatabaseErrorScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should explain the failure and offer a retry`() {
        composeRule.setContent {
            FitMeTheme {
                DatabaseErrorScreen(onRetry = {})
            }
        }

        composeRule.onNodeWithText("Não foi possível abrir seus dados").assertIsDisplayed()
        composeRule
            .onNodeWithText(
                "O banco de dados não pôde ser aberto e nenhum dado foi apagado. " +
                    "Se o problema continuar, restaure um backup do Android e abra o aplicativo novamente.",
            )
            .assertIsDisplayed()
        composeRule.onNodeWithText("tentar novamente").assertIsDisplayed()
    }
}
