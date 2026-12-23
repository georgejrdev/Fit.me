package dev.georgejr.fitme.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.Meal
import dev.georgejr.fitme.domain.model.MealItem
import dev.georgejr.fitme.domain.model.MealItemSnapshot
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.ReferenceUnit
import dev.georgejr.fitme.ui.food.FoodFormScreen
import dev.georgejr.fitme.ui.food.FoodFormUiState
import dev.georgejr.fitme.ui.goals.GoalsScreen
import dev.georgejr.fitme.ui.goals.GoalsUiState
import dev.georgejr.fitme.ui.home.HomeScreen
import dev.georgejr.fitme.ui.home.HomeUiState
import dev.georgejr.fitme.ui.meal.MealEditScreen
import dev.georgejr.fitme.ui.meal.MealEditUiState
import dev.georgejr.fitme.ui.meal.MealItemDraft
import dev.georgejr.fitme.ui.meal.draftOf
import dev.georgejr.fitme.ui.nutrients.NutrientDetailScreen
import dev.georgejr.fitme.ui.theme.FitMeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Instant
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w390dp-h1000dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FontScaleTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should grow the home meal card without overlapping when the font scale is 2_0`() {
        var fontScale by mutableFloatStateOf(1f)
        val description = "Arroz; Feijão; Macarrão; Frango; Batata; Ovo"
        composeRule.setContent {
            WithFontScale(fontScale) {
                HomeScreen(
                    state = HomeUiState(
                        date = DATE,
                        meals = listOf(mealWithManyFoods()),
                        consumed = Nutrients(kcal = 260.0),
                        goal = Nutrients(kcal = 2000.0),
                        pinned = listOf(Nutrient.PROTEIN, Nutrient.CARBS),
                    ),
                    onOpenNutrients = {},
                    onNewMeal = {},
                    onViewMeal = {},
                    onEditMeal = {},
                    onDeleteMeal = {},
                )
            }
        }

        val baseOffset = cardActionOffset(description)
        composeRule.runOnIdle { fontScale = 2f }
        composeRule.waitForIdle()
        val scaledOffset = cardActionOffset(description)

        assertThat(scaledOffset).isGreaterThan(baseOffset)
        composeRule.onNodeWithText("Calorias: 600 kcal").assertExists()
        composeRule.onNodeWithContentDescription("Ver informações nutricionais").assertExists()
    }

    @Test
    fun `should grow the meal edit form without clipping when the font scale is 2_0`() {
        var fontScale by mutableFloatStateOf(1f)
        composeRule.setContent {
            WithFontScale(fontScale) {
                MealEditScreen(
                    state = MealEditUiState(
                        loading = false,
                        type = MealType.LUNCH,
                        items = listOf(DRAFT),
                    ),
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

        val baseTop = saveTop()
        composeRule.runOnIdle { fontScale = 2f }
        composeRule.waitForIdle()
        val scaledTop = saveTop()

        assertThat(scaledTop).isGreaterThan(baseTop)
        composeRule.onNodeWithText("Arroz").assertExists()
        composeRule.onNodeWithText("Calorias: 130 KCAL").assertExists()
    }

    @Test
    fun `should grow the food form reference field when the font scale is 2_0`() {
        var fontScale by mutableFloatStateOf(1f)
        composeRule.setContent {
            WithFontScale(fontScale) {
                FoodFormScreen(
                    state = FoodFormUiState(loading = false),
                    onNameChange = {},
                    onBrandChange = {},
                    onReferenceQuantityChange = {},
                    onUnitChange = {},
                    onNutrientChange = { _, _ -> },
                    onSave = {},
                    onArchive = {},
                    onBack = {},
                    onConfirmDuplicate = {},
                    onDismissDuplicate = {},
                    onConfirmRefresh = {},
                    onDeclineRefresh = {},
                    onConfirmArchive = {},
                    onDismissArchive = {},
                )
            }
        }

        val baseHeight = fieldHeight("Quantidade de referência")
        composeRule.runOnIdle { fontScale = 2f }
        composeRule.waitForIdle()
        val scaledHeight = fieldHeight("Quantidade de referência")

        assertThat(baseHeight).isAtLeast(with(composeRule.density) { 48.dp.toPx() })
        assertThat(scaledHeight).isGreaterThan(baseHeight)
        composeRule.onNodeWithText("salvar").assertExists()
    }

    @Test
    fun `should grow the goals field pitch when the font scale is 2_0`() {
        var fontScale by mutableFloatStateOf(1f)
        composeRule.setContent {
            WithFontScale(fontScale) {
                GoalsScreen(
                    state = GoalsUiState(loading = false),
                    onValueChange = { _, _ -> },
                    onSave = {},
                    onBack = {},
                )
            }
        }

        val basePitch = fieldPitch("Proteína", "Carboidrato")
        composeRule.runOnIdle { fontScale = 2f }
        composeRule.waitForIdle()
        val scaledPitch = fieldPitch("Proteína", "Carboidrato")

        assertThat(basePitch).isWithin(1f).of(with(composeRule.density) { 40.dp.toPx() })
        assertThat(scaledPitch).isGreaterThan(basePitch)
        composeRule.onNodeWithText("salvar").assertExists()
    }

    @Test
    fun `should grow the nutrient detail row when the font scale is 2_0`() {
        var fontScale by mutableFloatStateOf(1f)
        composeRule.setContent {
            WithFontScale(fontScale) {
                NutrientDetailScreen(
                    state = HomeUiState(
                        date = DATE,
                        consumed = Nutrients(kcal = 2124.0, carbsG = 1700.0),
                        goal = Nutrients(kcal = 2300.0, carbsG = 1600.0),
                        pinned = listOf(Nutrient.PROTEIN, Nutrient.CARBS),
                    ),
                    onTogglePin = {},
                    onBack = {},
                )
            }
        }

        val baseHeight = overGoalHeight()
        composeRule.runOnIdle { fontScale = 2f }
        composeRule.waitForIdle()
        val scaledHeight = overGoalHeight()

        assertThat(baseHeight).isWithin(1f).of(with(composeRule.density) { 47.dp.toPx() })
        assertThat(scaledHeight).isGreaterThan(baseHeight)
    }

    private fun cardActionOffset(description: String): Float {
        val textTop = composeRule.onNodeWithText(description).fetchSemanticsNode().boundsInRoot.top
        val actionTop = composeRule.onNodeWithContentDescription("Ver informações nutricionais")
            .fetchSemanticsNode()
            .boundsInRoot
            .top
        return actionTop - textTop
    }

    private fun saveTop(): Float = composeRule.onNodeWithText("salvar").fetchSemanticsNode().boundsInRoot.top

    private fun fieldHeight(label: String): Float = composeRule.onNodeWithContentDescription(label).fetchSemanticsNode().boundsInRoot.height

    private fun fieldPitch(
        first: String,
        second: String,
    ): Float {
        val firstTop = composeRule.onNodeWithContentDescription(first)
            .fetchSemanticsNode()
            .boundsInRoot
            .top
        val secondTop = composeRule.onNodeWithContentDescription(second)
            .fetchSemanticsNode()
            .boundsInRoot
            .top
        return secondTop - firstTop
    }

    private fun overGoalHeight(): Float = composeRule.onNodeWithContentDescription("acima da meta")
        .fetchSemanticsNode()
        .boundsInRoot
        .height

    @Composable
    private fun WithFontScale(
        fontScale: Float,
        content: @Composable () -> Unit,
    ) {
        val current = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(current.density, fontScale)) {
            FitMeTheme { content() }
        }
    }

    private fun mealWithManyFoods(): MealWithItems = MealWithItems(
        meal = Meal(
            id = 1,
            localDate = DATE,
            type = MealType.BREAKFAST,
            createdAt = CREATED_AT,
            updatedAt = CREATED_AT,
        ),
        items = listOf(
            mealItem("Arroz"),
            mealItem("Feijão"),
            mealItem("Macarrão"),
            mealItem("Frango"),
            mealItem("Batata"),
            mealItem("Ovo"),
        ),
    )

    private fun mealItem(foodName: String): MealItem = MealItem(
        mealId = 1,
        foodId = foodName.hashCode().toLong(),
        snapshot = MealItemSnapshot(
            foodName = foodName,
            unit = ReferenceUnit.GRAM,
            referenceQuantity = 100.0,
            nutrients = Nutrients(kcal = 100.0),
        ),
        quantity = 100.0,
        createdAt = CREATED_AT,
    )

    private companion object {
        val DATE: LocalDate = LocalDate.parse("2026-12-04")
        val CREATED_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")

        val FOOD: Food = Food(
            id = 1,
            name = "Arroz",
            brand = "Camil",
            referenceQuantity = 100.0,
            unit = ReferenceUnit.GRAM,
            nutrients = Nutrients(kcal = 130.0, proteinG = 2.8),
            createdAt = CREATED_AT,
            updatedAt = CREATED_AT,
        )

        val DRAFT: MealItemDraft = draftOf(FOOD, key = 1, text = "100", createdAt = CREATED_AT)!!
    }
}
