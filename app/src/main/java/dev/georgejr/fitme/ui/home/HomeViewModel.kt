package dev.georgejr.fitme.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.georgejr.fitme.data.GoalRepository
import dev.georgejr.fitme.data.MealRepository
import dev.georgejr.fitme.data.PreferenceRepository
import dev.georgejr.fitme.domain.model.DailyGoal
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.Preferences
import dev.georgejr.fitme.domain.nutrition.NutritionCalculator
import dev.georgejr.fitme.domain.nutrition.ProgressCalculator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** The whole Home screen reads from one immutable snapshot of today. */
data class HomeUiState(
    val date: LocalDate,
    val meals: List<MealWithItems> = emptyList(),
    val consumed: Nutrients = Nutrients.ZERO,
    val goal: Nutrients? = null,
    val pinned: List<Nutrient> = emptyList(),
) {
    val hasGoals: Boolean
        get() = ProgressCalculator.hasAnyGoal(goal)

    val allGoalsUnset: Boolean
        get() = ProgressCalculator.allGoalsUnset(goal)
}

/**
 * Home reads the current day from the repositories.
 *
 * [today] is a parameter so tests can pin the clock (SPEC D36).
 */
class HomeViewModel(
    private val mealRepository: MealRepository,
    goalRepository: GoalRepository,
    private val preferenceRepository: PreferenceRepository,
    today: () -> LocalDate = { LocalDate.now() },
) : ViewModel() {
    private val date: LocalDate = today()

    private val _pinLimit = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** Emits when a third nutrient is attempted (AC-3); the screen turns it into a snackbar. */
    val pinLimit: SharedFlow<Unit> = _pinLimit.asSharedFlow()

    val state: StateFlow<HomeUiState> = combine(
        mealRepository.observeDay(date),
        goalRepository.observeGoals(),
        preferenceRepository.observe(),
    ) { meals, goals, preferences ->
        HomeUiState(
            date = date,
            meals = meals,
            consumed = NutritionCalculator.dayTotal(meals),
            goal = goals.applicableOn(date)?.nutrients,
            pinned = preferences.pinned,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(date = date),
    )

    /** Deletes a meal after the confirmation dialog (R28); the day flow updates the totals (AC-5). */
    fun deleteMeal(mealId: Long) {
        viewModelScope.launch {
            mealRepository.deleteMeal(mealId)
        }
    }

    /** Pins or unpins a nutrient (R7). Calories live in the ring and are never pinnable. */
    fun togglePin(nutrient: Nutrient) {
        if (nutrient == Nutrient.KCAL) {
            return
        }

        viewModelScope.launch {
            when (val change = togglePinIn(state.value.pinned, nutrient)) {
                is PinChange.Updated -> {
                    preferenceRepository.save(Preferences(pinned = change.pinned))
                }

                PinChange.LimitReached -> {
                    _pinLimit.tryEmit(Unit)
                }
            }
        }
    }
}

private fun List<DailyGoal>.applicableOn(date: LocalDate): DailyGoal? = filter { !it.effectiveFrom.isAfter(date) }.maxByOrNull { it.effectiveFrom }
