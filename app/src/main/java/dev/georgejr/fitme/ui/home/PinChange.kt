package dev.georgejr.fitme.ui.home

import dev.georgejr.fitme.domain.model.Nutrient

/** The outcome of a pin toggle, before it is persisted. */
internal sealed interface PinChange {
    data class Updated(val pinned: List<Nutrient>) : PinChange

    /** A third nutrient was attempted while two are already pinned (R7, AC-3). */
    data object LimitReached : PinChange
}

/** Adds [nutrient], removes it when already pinned, or reports the two-pin limit. */
internal fun togglePinIn(
    current: List<Nutrient>,
    nutrient: Nutrient,
): PinChange = when {
    nutrient in current -> PinChange.Updated(current - nutrient)
    current.size >= 2 -> PinChange.LimitReached
    else -> PinChange.Updated(current + nutrient)
}
