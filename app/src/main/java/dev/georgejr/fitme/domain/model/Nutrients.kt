package dev.georgejr.fitme.domain.model

/** The eight nutrient values in canonical units (kcal, g, mg). */
data class Nutrients(
    val kcal: Double = 0.0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatTotalG: Double = 0.0,
    val fatSaturatedG: Double = 0.0,
    val fatPolyG: Double = 0.0,
    val fatMonoG: Double = 0.0,
    val sodiumMg: Double = 0.0,
) {
    operator fun plus(other: Nutrients): Nutrients = Nutrients(
        kcal = kcal + other.kcal,
        proteinG = proteinG + other.proteinG,
        carbsG = carbsG + other.carbsG,
        fatTotalG = fatTotalG + other.fatTotalG,
        fatSaturatedG = fatSaturatedG + other.fatSaturatedG,
        fatPolyG = fatPolyG + other.fatPolyG,
        fatMonoG = fatMonoG + other.fatMonoG,
        sodiumMg = sodiumMg + other.sodiumMg,
    )

    operator fun times(factor: Double): Nutrients = Nutrients(
        kcal = kcal * factor,
        proteinG = proteinG * factor,
        carbsG = carbsG * factor,
        fatTotalG = fatTotalG * factor,
        fatSaturatedG = fatSaturatedG * factor,
        fatPolyG = fatPolyG * factor,
        fatMonoG = fatMonoG * factor,
        sodiumMg = sodiumMg * factor,
    )

    /** Returns the value of [nutrient]. */
    fun amountOf(nutrient: Nutrient): Double = when (nutrient) {
        Nutrient.KCAL -> kcal
        Nutrient.PROTEIN -> proteinG
        Nutrient.CARBS -> carbsG
        Nutrient.FAT_TOTAL -> fatTotalG
        Nutrient.FAT_SATURATED -> fatSaturatedG
        Nutrient.FAT_POLY -> fatPolyG
        Nutrient.FAT_MONO -> fatMonoG
        Nutrient.SODIUM -> sodiumMg
    }

    /** True when every value is finite and greater than or equal to zero. */
    val isNonNegativeFinite: Boolean
        get() =
            listOf(kcal, proteinG, carbsG, fatTotalG, fatSaturatedG, fatPolyG, fatMonoG, sodiumMg)
                .all { it.isFinite() && it >= 0.0 }

    companion object {
        val ZERO = Nutrients()
    }
}
