package dev.georgejr.fitme.domain.model

import java.time.LocalDate

/**
 * Daily nutrient goals effective from [effectiveFrom].
 *
 * A nutrient goal of 0.0 means "no goal" for that nutrient (D78).
 */
data class DailyGoal(
    val id: Long = 0,
    val effectiveFrom: LocalDate,
    val nutrients: Nutrients,
)
