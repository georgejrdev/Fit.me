package dev.georgejr.fitme.ui.home

import android.os.Looper
import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.data.GoalRepository
import dev.georgejr.fitme.data.MealRepository
import dev.georgejr.fitme.data.PreferenceRepository
import dev.georgejr.fitme.domain.model.DailyGoal
import dev.georgejr.fitme.domain.model.Meal
import dev.georgejr.fitme.domain.model.MealItem
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.Preferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDate

/** SPEC D36: Home re-reads the local date on resume and at midnight. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HomeViewModelRefreshTest {
    @Test
    fun `refreshDate follows the local date when the clock crosses midnight`() {
        var now = LocalDate.parse("2026-12-04")
        val viewModel = viewModel(today = { now })

        assertThat(viewModel.shownDate.value).isEqualTo(LocalDate.parse("2026-12-04"))

        now = now.plusDays(1)
        viewModel.refreshDate()

        assertThat(viewModel.shownDate.value).isEqualTo(LocalDate.parse("2026-12-05"))
    }

    @Test
    fun `refreshDate keeps the same day when midnight has not passed`() {
        val now = LocalDate.parse("2026-12-04")
        val viewModel = viewModel(today = { now })

        viewModel.refreshDate()

        assertThat(viewModel.shownDate.value).isEqualTo(now)
    }

    @Test
    fun `midnight ticker refreshes the shown date`() {
        val ticker = MutableSharedFlow<Unit>(replay = 1)
        var now = LocalDate.parse("2026-12-04")
        val viewModel = viewModel(today = { now }, midnightTicker = ticker)

        // The production ticker waits for local midnight; the fake emits on demand, so the test
        // does not depend on the wall clock.
        shadowOf(Looper.getMainLooper()).idle()
        assertThat(viewModel.shownDate.value).isEqualTo(LocalDate.parse("2026-12-04"))

        now = now.plusDays(1)
        ticker.tryEmit(Unit)
        shadowOf(Looper.getMainLooper()).idle()

        assertThat(viewModel.shownDate.value).isEqualTo(LocalDate.parse("2026-12-05"))
    }

    private fun viewModel(
        today: () -> LocalDate,
        midnightTicker: Flow<Unit> = emptyFlow(),
    ): HomeViewModel = HomeViewModel(
        mealRepository = FakeMealRepository(),
        goalRepository = FakeGoalRepository(),
        preferenceRepository = FakePreferenceRepository(),
        today = today,
        midnightTicker = midnightTicker,
    )

    private class FakeMealRepository : MealRepository {
        override fun observeDay(date: LocalDate): Flow<List<MealWithItems>> = flowOf(emptyList())

        override suspend fun mealWithItems(id: Long): MealWithItems? = null

        override suspend fun saveMeal(
            meal: Meal,
            items: List<MealItem>,
        ): Long = 0L

        override suspend fun deleteMeal(id: Long) = Unit
    }

    private class FakeGoalRepository : GoalRepository {
        override fun observeGoals(): Flow<List<DailyGoal>> = flowOf(emptyList())

        override suspend fun goalFor(date: LocalDate): DailyGoal? = null

        override suspend fun save(
            nutrients: Nutrients,
            effectiveFrom: LocalDate,
        ): Long = 0L
    }

    private class FakePreferenceRepository : PreferenceRepository {
        override fun observe(): Flow<Preferences> = flowOf(Preferences(pinned = listOf(Nutrient.PROTEIN, Nutrient.CARBS)))

        override suspend fun save(preferences: Preferences) = Unit
    }
}
