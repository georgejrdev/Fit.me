package dev.georgejr.fitme.domain.model

import java.time.Instant
import java.time.LocalDate

/** A meal on a given local date. */
data class Meal(
    val id: Long = 0,
    val localDate: LocalDate,
    val type: MealType,
    val createdAt: Instant,
    val updatedAt: Instant,
)
