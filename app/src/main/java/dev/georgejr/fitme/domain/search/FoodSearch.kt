package dev.georgejr.fitme.domain.search

import dev.georgejr.fitme.domain.model.Food
import java.text.Normalizer
import java.util.Locale

/** Accent- and case-insensitive search over the user's own food catalog. */
object FoodSearch {
    private val COMBINING_MARKS = Regex("\\p{M}+")
    private val WHITESPACE_RUN = Regex("\\s+")

    private val FOOD_ORDER: Comparator<Food> =
        compareBy<Food> { it.lastUsedAt == null }
            .thenByDescending { it.lastUsedAt }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }
            .thenBy { it.id }

    /** Normalizes [text] to lowercase ASCII with single spaces. */
    fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text, Normalizer.Form.NFD)
        val withoutMarks = decomposed.replace(COMBINING_MARKS, "")

        return withoutMarks
            .lowercase(Locale.ROOT)
            .trim()
            .replace(WHITESPACE_RUN, " ")
    }

    /** True when [name] contains [query], ignoring accents, case and extra whitespace. */
    fun matches(
        name: String,
        query: String,
    ): Boolean {
        if (query.isBlank()) {
            return true
        }

        return normalize(name).contains(normalize(query))
    }

    /**
     * Filters by archived state and [query], then orders by recent use, name and id.
     *
     * Archived foods are excluded unless [includeArchived] is true.
     */
    fun filterAndSort(
        foods: List<Food>,
        query: String,
        includeArchived: Boolean = false,
    ): List<Food> = foods
        .asSequence()
        .filter { includeArchived || !it.archived }
        .filter { matches(it.name, query) }
        .sortedWith(FOOD_ORDER)
        .toList()
}
