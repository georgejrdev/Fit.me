package dev.georgejr.fitme.ui.food

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.validation.FoodViolation
import dev.georgejr.fitme.ui.theme.FitMeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FoodFormScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should render the create form with all eight nutrients`() {
        setContent(FoodFormUiState(loading = false))

        composeRule.onNodeWithText("Nome do alimento").assertIsDisplayed()
        composeRule.onNodeWithText("Marca do alimento").assertIsDisplayed()
        composeRule.onNodeWithText("Quantidade de referência").assertIsDisplayed()
        composeRule.onNodeWithText("Calorias").assertIsDisplayed()
        composeRule.onNodeWithText("Gordura total").assertExists()
        composeRule.onNodeWithText("Sódio").assertExists()
        composeRule.onNodeWithText("criar alimento").assertExists()
        composeRule.onNodeWithText("arquivar alimento").assertDoesNotExist()
    }

    @Test
    fun `should render an existing food with save and archive`() {
        setContent(
            FoodFormUiState(
                foodId = 1,
                loading = false,
                name = "Arroz",
                brand = "Camil",
                referenceQuantity = "100",
                nutrientTexts = Nutrient.entries.associateWith { "1" },
            ),
        )

        composeRule.onNodeWithText("Arroz").assertIsDisplayed()
        composeRule.onNodeWithText("Camil").assertIsDisplayed()
        composeRule.onNodeWithText("salvar").assertExists()
        composeRule.onNodeWithText("arquivar alimento").assertExists()
    }

    @Test
    fun `should show the validation messages`() {
        setContent(
            FoodFormUiState(
                loading = false,
                violations = listOf(
                    FoodViolation.BLANK_NAME,
                    FoodViolation.INVALID_REFERENCE_QUANTITY,
                ),
                missingKcal = true,
            ),
        )

        composeRule.onNodeWithText("Informe o nome do alimento.").assertExists()
        composeRule.onNodeWithText("Informe uma quantidade de referência maior que zero.").assertExists()
        composeRule.onNodeWithText("Informe as calorias.").assertExists()
    }

    @Test
    fun `should ask before archiving an existing food`() {
        var archiveClicked = false
        setContent(
            FoodFormUiState(foodId = 1, loading = false, name = "Arroz"),
            onArchive = { archiveClicked = true },
        )

        composeRule.onNodeWithText("arquivar alimento").performScrollTo().performClick()

        assertThat(archiveClicked).isTrue()
    }

    @Test
    fun `should show the duplicate warning and save on confirmation`() {
        var confirmed = false
        setContent(
            FoodFormUiState(loading = false, name = "Arroz", duplicateDialog = true),
            onConfirmDuplicate = { confirmed = true },
        )

        composeRule.onNodeWithText("Alimento já cadastrado").assertIsDisplayed()
        composeRule.onNodeWithText("salvar mesmo assim").performClick()

        assertThat(confirmed).isTrue()
    }

    @Test
    fun `should keep the archive dialog closed by default`() {
        setContent(FoodFormUiState(foodId = 1, loading = false, name = "Arroz"))

        composeRule.onNodeWithText("Arquivar alimento?").assertDoesNotExist()
    }

    private fun setContent(
        state: FoodFormUiState,
        onArchive: () -> Unit = {},
        onConfirmDuplicate: () -> Unit = {},
    ) {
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
                    onArchive = onArchive,
                    onBack = {},
                    onConfirmDuplicate = onConfirmDuplicate,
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
