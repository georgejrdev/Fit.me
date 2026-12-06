package dev.georgejr.fitme.domain.model

/**
 * The unit a food's reference quantity is expressed in.
 *
 * Named [ReferenceUnit] to avoid clashing with [kotlin.Unit].
 */
enum class ReferenceUnit {
    GRAM,
    MILLILITRE,
    UNIT,
    ;

    /** UI-neutral symbol for this unit. */
    fun symbol(): String = when (this) {
        GRAM -> "g"
        MILLILITRE -> "ml"
        UNIT -> "un"
    }
}
