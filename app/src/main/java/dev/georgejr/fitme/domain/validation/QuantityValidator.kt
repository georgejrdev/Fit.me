package dev.georgejr.fitme.domain.validation

/** Validates a meal item quantity. */
object QuantityValidator {
    /** True when [quantity] is finite and strictly greater than zero. */
    fun isValid(quantity: Double): Boolean = quantity.isFinite() && quantity > 0.0
}
