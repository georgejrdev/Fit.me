package dev.georgejr.fitme.ui.meal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.georgejr.fitme.data.MealRepository
import dev.georgejr.fitme.domain.model.MealWithItems
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MealViewUiState(
    val loading: Boolean = true,
    val meal: MealWithItems? = null,
)

/** Read-only meal (R12, frame `4:302`). */
class MealViewViewModel(
    mealId: Long,
    mealRepository: MealRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(MealViewUiState())
    val state: StateFlow<MealViewUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = MealViewUiState(
                loading = false,
                meal = mealRepository.mealWithItems(mealId),
            )
        }
    }
}
