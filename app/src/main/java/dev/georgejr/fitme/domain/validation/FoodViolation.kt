package dev.georgejr.fitme.domain.validation

/** Every reason a food input can be rejected. The declaration order is the report order. */
enum class FoodViolation {
    BLANK_NAME,
    NAME_TOO_LONG,
    BRAND_TOO_LONG,
    INVALID_REFERENCE_QUANTITY,
    INVALID_NUTRIENT,
}
