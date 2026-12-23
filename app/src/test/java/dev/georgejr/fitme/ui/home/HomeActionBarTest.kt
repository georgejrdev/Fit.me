package dev.georgejr.fitme.ui.home

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Meal
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.ui.theme.FitMeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w390dp-h1000dp")
class HomeActionBarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `should trigger the right action when each meal card icon edge is tapped`() {
        var viewed: Long? = null
        var edited: Long? = null
        var deleted: Long? = null
        composeRule.setContent {
            FitMeTheme {
                HomeScreen(
                    state = HomeUiState(
                        date = DATE,
                        meals = listOf(MEAL),
                        consumed = Nutrients(kcal = 260.0),
                        goal = Nutrients(kcal = 2000.0),
                        pinned = listOf(Nutrient.PROTEIN, Nutrient.CARBS),
                    ),
                    onOpenNutrients = {},
                    onNewMeal = {},
                    onViewMeal = { viewed = it },
                    onEditMeal = { edited = it },
                    onDeleteMeal = { deleted = it },
                )
            }
        }

        val eye = boundsOf("Ver informações nutricionais")
        val edit = boundsOf("Editar refeição")
        val delete = boundsOf("Excluir refeição")
        val eyeGlyph = glyphBoundsOf("Ver informações nutricionais")
        val editGlyph = glyphBoundsOf("Editar refeição")
        val deleteGlyph = glyphBoundsOf("Excluir refeição")
        val target = with(composeRule.density) { 48.dp.toPx() }
        val glyphSize = with(composeRule.density) { 24.dp.toPx() }
        val inset = with(composeRule.density) { 1.dp.toPx() }

        assertThat(eye.width).isWithin(1f).of(target)
        assertThat(edit.width).isWithin(1f).of(target)
        assertThat(delete.width).isWithin(1f).of(target)
        assertThat(eye.right.toInt()).isEqualTo(edit.left.toInt())
        assertThat(edit.right.toInt()).isEqualTo(delete.left.toInt())

        listOf(eye to eyeGlyph, edit to editGlyph, delete to deleteGlyph).forEach { (box, glyph) ->
            assertThat(glyph.width).isWithin(1f).of(glyphSize)
            assertThat(glyph.height).isWithin(1f).of(glyphSize)
            assertThat(glyph.center.x).isWithin(1f).of(box.center.x)
            assertThat(glyph.center.y).isWithin(1f).of(box.center.y)
        }

        tapPoints(eyeGlyph, inset).forEach { point ->
            viewed = null
            edited = null
            deleted = null
            tapAt(point.x, point.y)
            assertThat(viewed).isEqualTo(1L)
            assertThat(edited).isNull()
            assertThat(deleted).isNull()
        }

        tapPoints(editGlyph, inset).forEach { point ->
            viewed = null
            edited = null
            deleted = null
            tapAt(point.x, point.y)
            assertThat(edited).isEqualTo(1L)
            assertThat(viewed).isNull()
            assertThat(deleted).isNull()
        }

        tapPoints(deleteGlyph, inset).forEach { point ->
            viewed = null
            edited = null
            deleted = null
            tapAt(point.x, point.y)
            composeRule.onNodeWithText("Excluir refeição?").assertExists()
            assertThat(viewed).isNull()
            assertThat(edited).isNull()
            assertThat(deleted).isNull()
            composeRule.onNodeWithText("cancelar").performClick()
            composeRule.onNodeWithText("Excluir refeição?").assertDoesNotExist()
        }

        viewed = null
        edited = null
        deleted = null
        tapAt(deleteGlyph.center.x, deleteGlyph.center.y)
        composeRule.onNodeWithText("excluir").performClick()
        assertThat(deleted).isEqualTo(1L)
        assertThat(viewed).isNull()
        assertThat(edited).isNull()
    }

    private fun tapPoints(glyph: Rect, inset: Float): List<Offset> = listOf(
        glyph.center,
        Offset(glyph.left + inset, glyph.center.y),
        Offset(glyph.right - inset, glyph.center.y),
        Offset(glyph.center.x, glyph.top + inset),
        Offset(glyph.center.x, glyph.bottom - inset),
    )

    private fun boundsOf(description: String) = composeRule.onNodeWithContentDescription(description).fetchSemanticsNode().boundsInRoot

    private fun glyphBoundsOf(description: String) = composeRule
        .onNodeWithContentDescription(description, useUnmergedTree = true)
        .fetchSemanticsNode()
        .boundsInRoot

    private fun tapAt(
        x: Float,
        y: Float,
    ) {
        composeRule.onRoot().performTouchInput { click(Offset(x, y)) }
        composeRule.waitForIdle()
    }

    private companion object {
        val DATE: LocalDate = LocalDate.parse("2026-12-04")
        val CREATED_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")

        val MEAL: MealWithItems = MealWithItems(
            meal = Meal(
                id = 1,
                localDate = DATE,
                type = MealType.BREAKFAST,
                createdAt = CREATED_AT,
                updatedAt = CREATED_AT,
            ),
            items = emptyList(),
        )
    }
}
