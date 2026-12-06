package dev.georgejr.fitme.domain.model

/**
 * The fixed set of nutrients tracked by the app.
 *
 * The declaration order is the display order and must not change.
 */
enum class Nutrient {
    KCAL,
    PROTEIN,
    CARBS,
    FAT_TOTAL,
    FAT_SATURATED,
    FAT_POLY,
    FAT_MONO,
    SODIUM,
}
