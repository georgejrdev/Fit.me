package dev.georgejr.fitme.domain.model

import java.time.Instant

/** A user-created food. Validation lives in the domain validation layer, not here. */
data class Food(
    val id: Long = 0,
    val name: String,
    val brand: String? = null,
    val referenceQuantity: Double,
    val unit: ReferenceUnit,
    val nutrients: Nutrients,
    val archived: Boolean = false,
    val lastUsedAt: Instant? = null,
    val createdAt: Instant,
    val updatedAt: Instant,
)
