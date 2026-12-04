package dev.georgejr.fitme.domain.search

import com.google.common.truth.Truth.assertThat
import dev.georgejr.fitme.domain.model.Food
import dev.georgejr.fitme.domain.model.Nutrients
import dev.georgejr.fitme.domain.model.ReferenceUnit
import org.junit.Test
import java.time.Instant

class FoodSearchTest {
    private val fixedInstant = Instant.parse("2026-12-04T10:00:00Z")
    private val yesterday = Instant.parse("2026-12-03T10:00:00Z")

    private fun food(
        id: Long,
        name: String,
        lastUsedAt: Instant? = null,
        archived: Boolean = false,
    ) = Food(
        id = id,
        name = name,
        referenceQuantity = 100.0,
        unit = ReferenceUnit.GRAM,
        nutrients = Nutrients(kcal = 100.0),
        archived = archived,
        lastUsedAt = lastUsedAt,
        createdAt = fixedInstant,
        updatedAt = fixedInstant,
    )

    @Test
    fun `should remove accents when the text has diacritics`() {
        assertThat(FoodSearch.normalize("Café")).isEqualTo("cafe")
    }

    @Test
    fun `should lowercase and collapse whitespace when the text has mixed formatting`() {
        assertThat(FoodSearch.normalize("  Café   com   Leite ")).isEqualTo("cafe com leite")
    }

    @Test
    fun `should match when the query has no accent`() {
        assertThat(FoodSearch.matches("Café", "cafe")).isTrue()
    }

    @Test
    fun `should match when the query uses a different case`() {
        assertThat(FoodSearch.matches("Café", "CAFE")).isTrue()
    }

    @Test
    fun `should match when the query has extra internal whitespace`() {
        assertThat(FoodSearch.matches("Café com leite", "cafe   com")).isTrue()
    }

    @Test
    fun `should match when the query is a substring in the middle of the name`() {
        assertThat(FoodSearch.matches("Arroz integral", "roz")).isTrue()
    }

    @Test
    fun `should match every food when the query is blank`() {
        assertThat(FoodSearch.matches("Café", "")).isTrue()
        assertThat(FoodSearch.matches("Café", "   ")).isTrue()
    }

    @Test
    fun `should exclude archived foods by default`() {
        val foods =
            listOf(
                food(id = 1, name = "Café", archived = true),
                food(id = 2, name = "Rice"),
            )

        val result = FoodSearch.filterAndSort(foods, query = "")

        assertThat(result.map { it.name }).containsExactly("Rice")
    }

    @Test
    fun `should include archived foods when requested`() {
        val foods =
            listOf(
                food(id = 1, name = "Café", archived = true),
                food(id = 2, name = "Rice"),
            )

        val result = FoodSearch.filterAndSort(foods, query = "", includeArchived = true)

        assertThat(result.map { it.name }).containsExactly("Café", "Rice")
    }

    @Test
    fun `should filter by query when sorting`() {
        val foods =
            listOf(
                food(id = 1, name = "Café"),
                food(id = 2, name = "Rice"),
            )

        val result = FoodSearch.filterAndSort(foods, query = "cafe")

        assertThat(result.map { it.name }).containsExactly("Café")
    }

    @Test
    fun `should order a used food before an unused food with an earlier name`() {
        val foods =
            listOf(
                food(id = 1, name = "Apple"),
                food(id = 2, name = "Zebra", lastUsedAt = yesterday),
            )

        val result = FoodSearch.filterAndSort(foods, query = "")

        assertThat(result.map { it.name }).containsExactly("Zebra", "Apple").inOrder()
    }

    @Test
    fun `should order the most recently used food first when both were used`() {
        val foods =
            listOf(
                food(id = 1, name = "Rice", lastUsedAt = yesterday),
                food(id = 2, name = "Beans", lastUsedAt = fixedInstant),
            )

        val result = FoodSearch.filterAndSort(foods, query = "")

        assertThat(result.map { it.name }).containsExactly("Beans", "Rice").inOrder()
    }

    @Test
    fun `should order by name case-insensitively when neither food was used`() {
        val foods =
            listOf(
                food(id = 1, name = "banana"),
                food(id = 2, name = "Apple"),
            )

        val result = FoodSearch.filterAndSort(foods, query = "")

        assertThat(result.map { it.name }).containsExactly("Apple", "banana").inOrder()
    }

    @Test
    fun `should order by id when names are equal`() {
        val foods =
            listOf(
                food(id = 2, name = "Rice"),
                food(id = 1, name = "Rice"),
            )

        val result = FoodSearch.filterAndSort(foods, query = "")

        assertThat(result.map { it.id }).containsExactly(1L, 2L).inOrder()
    }
}
