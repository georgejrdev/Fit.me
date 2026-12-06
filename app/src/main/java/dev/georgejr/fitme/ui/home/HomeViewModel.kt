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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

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
 * [today] is a parameter so tests can pin the clock. [midnightTicker] lets a test replace the
 * production "wait until local midnight" flow, which would otherwise loop for a whole day.
 *
 * SPEC D36: the day is re-read on resume (see the navigation host) and at local midnight, so a
 * process left open overnight never shows yesterday's totals.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val mealRepository: MealRepository,
    goalRepository: GoalRepository,
    private val preferenceRepository: PreferenceRepository,
    private val today: () -> LocalDate = { LocalDate.now() },
    midnightTicker: Flow<Unit> = midnightTickerFlow(),
) : ViewModel() {
    private val date = MutableStateFlow(today())

    /** The local date Home is currently showing; exposed for the refresh test. */
    val shownDate: StateFlow<LocalDate> = date.asStateFlow()

    private val _pinLimit = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** Emits when a third nutrient is attempted (AC-3); the screen turns it into a snackbar. */
    val pinLimit: SharedFlow<Unit> = _pinLimit.asSharedFlow()

    val state: StateFlow<HomeUiState> = date
        .flatMapLatest { day ->
            combine(
                mealRepository.observeDay(day),
                goalRepository.observeGoals(),
                preferenceRepository.observe(),
            ) { meals, goals, preferences ->
                HomeUiState(
                    date = day,
                    meals = meals,
                    consumed = NutritionCalculator.dayTotal(meals),
                    goal = goals.applicableOn(day)?.nutrients,
                    pinned = preferences.pinned,
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(date = date.value),
        )

    init {
        viewModelScope.launch {
            midnightTicker.collect { refreshDate() }
        }
    }

    /** Re-reads the local date; called on resume and when the midnight ticker fires (SPEC D36). */
    fun refreshDate() {
        val current = today()
        if (current != date.value) {
            date.value = current
        }
    }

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

/** Emits once just after each local midnight for as long as the process lives. */
private fun midnightTickerFlow(): Flow<Unit> = flow {
    while (true) {
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(zone)
        delay(Duration.between(now, nextMidnight).toMillis().coerceAtLeast(1_000L))
        emit(Unit)
    }
}

private fun List<DailyGoal>.applicableOn(date: LocalDate): DailyGoal? = filter { !it.effectiveFrom.isAfter(date) }.maxByOrNull { it.effectiveFrom }
