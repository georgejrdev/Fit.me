package dev.georgejr.fitme.ui.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.georgejr.fitme.data.GoalRepository
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.Nutrients
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class GoalError {
    INVALID_NUMBER,
    NEGATIVE,
}

data class GoalsUiState(
    val values: Map<Nutrient, String> = Nutrient.values().associateWith { "" },
    val isDirty: Boolean = false,
    val loading: Boolean = true,
    val error: GoalError? = null,
)

/**
 * Edits the goals effective from today (D29).
 *
 * Blank fields mean "no goal" for that nutrient, which is stored as zero (D78).
 */
class GoalsViewModel(
    private val goalRepository: GoalRepository,
    private val today: () -> LocalDate = { LocalDate.now() },
) : ViewModel() {
    private val _state = MutableStateFlow(GoalsUiState())
    val state: StateFlow<GoalsUiState> = _state.asStateFlow()

    private val _saved = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val saved: SharedFlow<Unit> = _saved.asSharedFlow()

    init {
        viewModelScope.launch {
            val goal = goalRepository.goalFor(today())
            val values = Nutrient.values().associateWith { nutrient ->
                formatForInput(goal?.nutrients?.amountOf(nutrient) ?: 0.0)
            }
            _state.value = GoalsUiState(values = values, loading = false)
        }
    }

    fun onValueChange(
        nutrient: Nutrient,
        text: String,
    ) {
        val cleaned = text.filter { it.isDigit() || it == ',' || it == '.' }
        _state.update {
            it.copy(values = it.values + (nutrient to cleaned), isDirty = true, error = null)
        }
    }

    fun save() {
        when (val parsed = parseGoals(_state.value.values)) {
            is GoalsParseResult.Invalid -> _state.update { it.copy(error = parsed.error) }

            is GoalsParseResult.Valid -> viewModelScope.launch {
                goalRepository.save(parsed.nutrients, today())
                _state.update { it.copy(isDirty = false) }
                _saved.tryEmit(Unit)
            }
        }
    }
}

internal sealed interface GoalsParseResult {
    data class Valid(val nutrients: Nutrients) : GoalsParseResult

    data class Invalid(val error: GoalError) : GoalsParseResult
}

/**
 * Parses the eight text fields. Blank means zero (no goal); comma and dot are both accepted.
 */
internal fun parseGoals(values: Map<Nutrient, String>): GoalsParseResult {
    val parsed = mutableMapOf<Nutrient, Double>()
    for (nutrient in Nutrient.values()) {
        val raw = values[nutrient].orEmpty().trim()
        if (raw.isEmpty()) {
            parsed[nutrient] = 0.0
            continue
        }
        val number = raw.replace(',', '.').toDoubleOrNull()
        if (number == null || !number.isFinite()) {
            return GoalsParseResult.Invalid(GoalError.INVALID_NUMBER)
        }
        if (number < 0.0) {
            return GoalsParseResult.Invalid(GoalError.NEGATIVE)
        }
        parsed[nutrient] = number
    }
    return GoalsParseResult.Valid(parsed.toNutrients())
}

/**
 * No grouping separator and comma as decimal mark, so the value can be parsed back.
 * A zero goal means "no goal" (D78), so the field starts empty as in the frame.
 */
private fun formatForInput(value: Double): String = if (value <= 0.0) {
    ""
} else if (value == value.toLong().toDouble()) {
    value.toLong().toString()
} else {
    value.toString().replace('.', ',')
}

private fun Map<Nutrient, Double>.toNutrients(): Nutrients = Nutrients(
    kcal = getValue(Nutrient.KCAL),
    proteinG = getValue(Nutrient.PROTEIN),
    carbsG = getValue(Nutrient.CARBS),
    fatTotalG = getValue(Nutrient.FAT_TOTAL),
    fatSaturatedG = getValue(Nutrient.FAT_SATURATED),
    fatPolyG = getValue(Nutrient.FAT_POLY),
    fatMonoG = getValue(Nutrient.FAT_MONO),
    sodiumMg = getValue(Nutrient.SODIUM),
)
