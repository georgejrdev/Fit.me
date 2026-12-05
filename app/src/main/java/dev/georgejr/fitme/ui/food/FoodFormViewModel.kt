package dev.georgejr.fitme.ui.food

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.georgejr.fitme.data.FoodRepository
import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.domain.model.ReferenceUnit
import dev.georgejr.fitme.domain.validation.FoodViolation
import dev.georgejr.fitme.ui.format.formatDecimalInput
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant

data class FoodFormUiState(
    val foodId: Long? = null,
    val name: String = "",
    val brand: String = "",
    val referenceQuantity: String = "",
    val unit: ReferenceUnit = ReferenceUnit.GRAM,
    val nutrientTexts: Map<Nutrient, String> = Nutrient.entries.associateWith { "" },
    val loading: Boolean = true,
    val notFound: Boolean = false,
    val isDirty: Boolean = false,
    val violations: List<FoodViolation> = emptyList(),
    val missingKcal: Boolean = false,
    val saveFailed: Boolean = false,
    val duplicateDialog: Boolean = false,
    val refreshDialog: Boolean = false,
    val archiveDialog: Boolean = false,
    val archiveUsage: Int = 0,
) {
    val isEditing: Boolean
        get() = foodId != null
}

/**
 * Creates or edits a food (R13, R23, R25).
 *
 * [foodId] null means a new food. Duplicates are a non-blocking warning (D47): the save waits for
 * confirmation. Saving a food that meals already use asks whether to refresh their snapshots (R19).
 */
class FoodFormViewModel(
    private val foodId: Long?,
    private val foodRepository: FoodRepository,
    private val now: () -> Instant = { Instant.now() },
) : ViewModel() {
    private val _state = MutableStateFlow(FoodFormUiState(foodId = foodId))
    val state: StateFlow<FoodFormUiState> = _state.asStateFlow()

    private val _saved = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val saved: SharedFlow<Unit> = _saved.asSharedFlow()

    private var loaded: Food? = null
    private var pendingInput: FoodInput? = null
    private var savedFood: Food? = null

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            if (foodId == null) {
                _state.update { it.copy(loading = false) }
                return@launch
            }

            val food = foodRepository.findById(foodId)
            if (food == null) {
                _state.update { it.copy(loading = false, notFound = true) }
                return@launch
            }

            loaded = food
            _state.update {
                it.copy(
                    loading = false,
                    name = food.name,
                    brand = food.brand.orEmpty(),
                    referenceQuantity = formatDecimalInput(food.referenceQuantity),
                    unit = food.unit,
                    nutrientTexts = Nutrient.entries.associateWith { nutrient ->
                        formatDecimalInput(food.nutrients.amountOf(nutrient))
                    },
                )
            }
        }
    }

    fun onNameChange(text: String) = edit { it.copy(name = text) }

    fun onBrandChange(text: String) = edit { it.copy(brand = text) }

    fun onReferenceQuantityChange(text: String) = edit { it.copy(referenceQuantity = text.filterDecimal()) }

    fun onUnitChange(unit: ReferenceUnit) = edit { it.copy(unit = unit) }

    fun onNutrientChange(nutrient: Nutrient, text: String) = edit {
        it.copy(nutrientTexts = it.nutrientTexts + (nutrient to text.filterDecimal()))
    }

    private fun edit(transform: (FoodFormUiState) -> FoodFormUiState) {
        _state.update {
            transform(it).copy(
                isDirty = true,
                violations = emptyList(),
                missingKcal = false,
                saveFailed = false,
            )
        }
    }

    /** Validates the form, then checks for duplicates before persisting (R23, R25). */
    fun save() {
        val state = _state.value
        when (
            val result = parseFoodInput(
                name = state.name,
                brand = state.brand,
                referenceQuantity = state.referenceQuantity,
                unit = state.unit,
                nutrientTexts = state.nutrientTexts,
            )
        ) {
            is FoodInputResult.Invalid -> _state.update {
                it.copy(violations = result.violations, missingKcal = result.missingKcal)
            }

            is FoodInputResult.Valid -> checkDuplicates(result.input)
        }
    }

    private fun checkDuplicates(input: FoodInput) {
        viewModelScope.launch {
            val duplicates = foodRepository.findDuplicates(input.name, input.brand)
                .filter { it.id != foodId }
            if (duplicates.isNotEmpty()) {
                pendingInput = input
                _state.update { it.copy(duplicateDialog = true) }
                return@launch
            }

            persist(input)
        }
    }

    /** AC-14: the warning does not block; the food is saved once confirmed. */
    fun onConfirmDuplicate() {
        val input = pendingInput ?: return
        pendingInput = null
        _state.update { it.copy(duplicateDialog = false) }
        persist(input)
    }

    fun onDismissDuplicate() {
        pendingInput = null
        _state.update { it.copy(duplicateDialog = false) }
    }

    private fun persist(input: FoodInput) {
        viewModelScope.launch {
            val timestamp = now()
            val existing = loaded
            val food = Food(
                id = existing?.id ?: 0L,
                name = input.name,
                brand = input.brand,
                referenceQuantity = input.referenceQuantity,
                unit = input.unit,
                nutrients = input.nutrients,
                archived = existing?.archived ?: false,
                lastUsedAt = existing?.lastUsedAt,
                createdAt = existing?.createdAt ?: timestamp,
                updatedAt = timestamp,
            )

            runCatching { foodRepository.save(food) }
                .onSuccess { id ->
                    val stored = food.copy(id = id)
                    loaded = stored
                    _state.update {
                        it.copy(
                            foodId = stored.id,
                            isDirty = false,
                            violations = emptyList(),
                            missingKcal = false,
                            saveFailed = false,
                        )
                    }
                    askRefresh(stored)
                }
                .onFailure {
                    _state.update { it.copy(saveFailed = true) }
                }
        }
    }

    /** R19/D38: an edited food that meals already use can refresh their snapshots on consent. */
    private suspend fun askRefresh(food: Food) {
        // A new food cannot be used by any meal yet.
        if (foodId == null) {
            _saved.emit(Unit)
            return
        }

        val usage = foodRepository.usageCount(food.id)
        if (usage > 0) {
            savedFood = food
            _state.update { it.copy(refreshDialog = true, archiveUsage = usage) }
        } else {
            _saved.emit(Unit)
        }
    }

    fun onConfirmRefresh() {
        val food = savedFood ?: return
        viewModelScope.launch {
            runCatching { foodRepository.refreshSnapshots(food) }
            savedFood = null
            _state.update { it.copy(refreshDialog = false) }
            _saved.emit(Unit)
        }
    }

    fun onDeclineRefresh() {
        savedFood = null
        _state.update { it.copy(refreshDialog = false) }
        viewModelScope.launch { _saved.emit(Unit) }
    }

    /** R28: archiving asks for confirmation, and the catalog hides archived foods (D30). */
    fun onArchiveClick() {
        val id = _state.value.foodId ?: return
        viewModelScope.launch {
            val usage = foodRepository.usageCount(id)
            _state.update { it.copy(archiveUsage = usage, archiveDialog = true) }
        }
    }

    fun onConfirmArchive() {
        val id = _state.value.foodId ?: return
        viewModelScope.launch {
            runCatching { foodRepository.archive(id, now()) }
                .onSuccess {
                    _state.update { it.copy(archiveDialog = false) }
                    _saved.emit(Unit)
                }
                .onFailure {
                    _state.update { it.copy(archiveDialog = false, saveFailed = true) }
                }
        }
    }

    fun onDismissArchive() {
        _state.update { it.copy(archiveDialog = false) }
    }
}

/** Keeps only what a decimal field accepts; comma and dot are both decimal marks. */
internal fun String.filterDecimal(): String = filter { it.isDigit() || it == ',' || it == '.' }
