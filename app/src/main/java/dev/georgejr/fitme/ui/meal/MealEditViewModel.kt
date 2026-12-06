package dev.georgejr.fitme.ui.meal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.georgejr.fitme.data.FoodRepository
import dev.georgejr.fitme.data.MealRepository
import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.Meal
import dev.georgejr.fitme.domain.model.MealType
import dev.georgejr.fitme.domain.model.MealWithItems
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.search.FoodSearch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate

enum class MealSaveError {
    NO_ITEMS,
    FAILED,
}

/** The add-food step, shown as a full screen over the meal form. */
data class FoodPickerState(
    val query: String = "",
    val expandedFoodId: Long? = null,
    val quantityText: String = "",
    val quantityError: Boolean = false,
)

data class MealEditUiState(
    val mealId: Long? = null,
    val type: MealType = MealType.BREAKFAST,
    val items: List<MealItemDraft> = emptyList(),
    val loading: Boolean = true,
    val picker: FoodPickerState? = null,
    val catalog: List<Food> = emptyList(),
    val notFound: Boolean = false,
    val isDirty: Boolean = false,
    val saveError: MealSaveError? = null,
) {
    val totals: Nutrients
        get() = totalsOf(items)

    /** Foods the picker shows for the current query, ordered by recent use then name. */
    val visibleFoods: List<Food>
        get() = FoodSearch.filterAndSort(catalog, picker?.query.orEmpty())

    val canAddSelected: Boolean
        get() = picker?.expandedFoodId != null && parseQuantity(picker.quantityText)?.let { it > 0.0 } == true
}

/**
 * Adds or edits a meal (R9, R11, R21).
 *
 * [mealId] null means a new meal for [today]. The draft lives in memory until [save] succeeds;
 * the picker is a state of this screen, not a separate destination, so the draft survives it.
 */
class MealEditViewModel(
    private val mealId: Long?,
    private val mealRepository: MealRepository,
    private val foodRepository: FoodRepository,
    private val today: () -> LocalDate = { LocalDate.now() },
    private val now: () -> Instant = { Instant.now() },
) : ViewModel() {
    private val _state = MutableStateFlow(MealEditUiState(mealId = mealId))
    val state: StateFlow<MealEditUiState> = _state.asStateFlow()

    private val _saved = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val saved: SharedFlow<Unit> = _saved.asSharedFlow()

    private var nextKey = 1L
    private var loadedMeal: MealWithItems? = null

    init {
        load()
        viewModelScope.launch {
            foodRepository.observeCatalog().collect { catalog ->
                _state.update { it.copy(catalog = catalog) }
            }
        }
    }

    private fun load() {
        viewModelScope.launch {
            val meal = mealId?.let { mealRepository.mealWithItems(it) }
            if (mealId != null && meal == null) {
                _state.update { it.copy(loading = false, notFound = true) }
                return@launch
            }

            loadedMeal = meal
            _state.update {
                it.copy(
                    loading = false,
                    type = meal?.meal?.type ?: MealType.BREAKFAST,
                    items = meal?.items?.map { item ->
                        MealItemDraft(
                            key = nextKey++,
                            foodId = item.foodId,
                            snapshot = item.snapshot,
                            quantity = item.quantity,
                            createdAt = item.createdAt,
                        )
                    }.orEmpty(),
                )
            }
        }
    }

    fun onTypeChange(type: MealType) {
        _state.update { it.copy(type = type, isDirty = true, saveError = null) }
    }

    fun openPicker() {
        _state.update { it.copy(picker = FoodPickerState(), saveError = null) }
    }

    fun closePicker() {
        _state.update { it.copy(picker = null) }
    }

    fun onQueryChange(text: String) {
        _state.update { state ->
            val picker = state.picker ?: return@update state
            state.copy(picker = picker.copy(query = text))
        }
    }

    /** Expands [foodId] below itself, or collapses it when it is already expanded (D7). */
    fun onFoodClick(foodId: Long) {
        _state.update { state ->
            val picker = state.picker ?: return@update state
            val expanded = if (picker.expandedFoodId == foodId) null else foodId
            state.copy(
                picker = picker.copy(
                    expandedFoodId = expanded,
                    quantityText = "",
                    quantityError = false,
                ),
            )
        }
    }

    fun onQuantityChange(text: String) {
        val cleaned = text.filter { it.isDigit() || it == ',' || it == '.' }
        _state.update { state ->
            val picker = state.picker ?: return@update state
            state.copy(picker = picker.copy(quantityText = cleaned, quantityError = false))
        }
    }

    /** Adds the expanded food with the typed quantity, then returns to the meal form. */
    fun addSelectedFood() {
        val state = _state.value
        val picker = state.picker ?: return
        val food = state.catalog.firstOrNull { it.id == picker.expandedFoodId } ?: return
        val draft = draftOf(food, key = nextKey, text = picker.quantityText, createdAt = now())
        if (draft == null) {
            _state.update { it.copy(picker = it.picker?.copy(quantityError = true)) }
            return
        }

        nextKey += 1
        _state.update {
            it.copy(items = it.items + draft, picker = null, isDirty = true, saveError = null)
        }
    }

    /**
     * Reloads the stored meal when the draft is clean, so a food snapshot refresh made from the
     * picker (R19) shows up here too. Unsaved drafts are left untouched.
     */
    fun reloadIfClean() {
        val id = mealId ?: return
        if (_state.value.isDirty || _state.value.loading) {
            return
        }

        viewModelScope.launch {
            val meal = mealRepository.mealWithItems(id) ?: return@launch
            if (_state.value.isDirty) {
                return@launch
            }

            loadedMeal = meal
            _state.update { state ->
                state.copy(
                    type = meal.meal.type,
                    items = meal.items.map { item ->
                        MealItemDraft(
                            key = nextKey++,
                            foodId = item.foodId,
                            snapshot = item.snapshot,
                            quantity = item.quantity,
                            createdAt = item.createdAt,
                        )
                    },
                )
            }
        }
    }

    fun removeItem(key: Long) {
        _state.update {
            it.copy(items = it.items.filterNot { item -> item.key == key }, isDirty = true)
        }
    }

    /** Persists the meal. An empty meal is rejected here and by `saveMeal` (R21, AC-12). */
    fun save() {
        val state = _state.value
        if (state.items.isEmpty()) {
            _state.update { it.copy(saveError = MealSaveError.NO_ITEMS) }
            return
        }

        val timestamp = now()
        val meal = Meal(
            id = state.mealId ?: 0L,
            localDate = loadedMeal?.meal?.localDate ?: today(),
            type = state.type,
            createdAt = loadedMeal?.meal?.createdAt ?: timestamp,
            updatedAt = timestamp,
        )

        viewModelScope.launch {
            runCatching {
                mealRepository.saveMeal(meal, state.items.toItems(meal.id))
                state.items.map { it.foodId }.distinct().forEach { foodId ->
                    foodRepository.markUsed(foodId, timestamp)
                }
            }.onSuccess {
                _state.update { it.copy(isDirty = false, saveError = null) }
                _saved.tryEmit(Unit)
            }.onFailure {
                _state.update { it.copy(saveError = MealSaveError.FAILED) }
            }
        }
    }
}
