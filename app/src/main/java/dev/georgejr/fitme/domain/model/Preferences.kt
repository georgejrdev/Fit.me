package dev.georgejr.fitme.domain.model

/** The user's pinned nutrients, in display order. At most two are allowed. */
data class Preferences(
    val pinned: List<Nutrient> = listOf(Nutrient.PROTEIN, Nutrient.CARBS),
) {
    init {
        require(pinned.size <= 2) { "At most two nutrients can be pinned, got ${pinned.size}" }
        require(pinned.distinct().size == pinned.size) { "Pinned nutrients must be distinct, got $pinned" }
    }

    /** True when a third nutrient can still be pinned. */
    val canPinAnother: Boolean
        get() = pinned.size < 2
}
