package dev.georgejr.fitme.ui.nutrients

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.georgejr.fitme.R
import dev.georgejr.fitme.domain.model.Nutrient
import dev.georgejr.fitme.ui.format.formatKcal
import dev.georgejr.fitme.ui.format.formatNumber

/** The full pt-BR name of [nutrient], as used in lists and forms. */
@Composable
fun nutrientLabel(nutrient: Nutrient): String = when (nutrient) {
    Nutrient.KCAL -> stringResource(R.string.nutrient_kcal)
    Nutrient.PROTEIN -> stringResource(R.string.nutrient_protein)
    Nutrient.CARBS -> stringResource(R.string.nutrient_carbs)
    Nutrient.FAT_TOTAL -> stringResource(R.string.nutrient_fat_total)
    Nutrient.FAT_SATURATED -> stringResource(R.string.nutrient_fat_saturated)
    Nutrient.FAT_POLY -> stringResource(R.string.nutrient_fat_poly)
    Nutrient.FAT_MONO -> stringResource(R.string.nutrient_fat_mono)
    Nutrient.SODIUM -> stringResource(R.string.nutrient_sodium)
}

/** The short pt-BR label used inside the 64 dp Home counters. */
@Composable
fun nutrientShortLabel(nutrient: Nutrient): String = when (nutrient) {
    Nutrient.KCAL -> stringResource(R.string.nutrient_short_kcal)
    Nutrient.PROTEIN -> stringResource(R.string.nutrient_short_protein)
    Nutrient.CARBS -> stringResource(R.string.nutrient_short_carbs)
    Nutrient.FAT_TOTAL -> stringResource(R.string.nutrient_short_fat_total)
    Nutrient.FAT_SATURATED -> stringResource(R.string.nutrient_short_fat_saturated)
    Nutrient.FAT_POLY -> stringResource(R.string.nutrient_short_fat_poly)
    Nutrient.FAT_MONO -> stringResource(R.string.nutrient_short_fat_mono)
    Nutrient.SODIUM -> stringResource(R.string.nutrient_short_sodium)
}

/** Canonical unit of [nutrient]: kcal, g or mg. */
fun nutrientUnit(nutrient: Nutrient): String = when (nutrient) {
    Nutrient.KCAL -> "kcal"
    Nutrient.SODIUM -> "mg"
    else -> "g"
}

/** Formats [value] for [nutrient]: kcal and mg without decimals, grams with one. */
fun formatAmount(
    nutrient: Nutrient,
    value: Double,
): String = when (nutrient) {
    Nutrient.KCAL -> formatKcal(value)
    Nutrient.SODIUM -> formatNumber(value, maxFractionDigits = 0)
    else -> formatNumber(value, maxFractionDigits = 1)
}
