package dev.georgejr.fitme.ui.format

import java.text.NumberFormat
import java.util.Locale

private val ptBr: Locale = Locale.forLanguageTag("pt-BR")

/** Formats a value with the pt-BR group separator and at most [maxFractionDigits] decimals. */
fun formatNumber(
    value: Double,
    maxFractionDigits: Int = 1,
): String = NumberFormat.getNumberInstance(ptBr).apply {
    maximumFractionDigits = maxFractionDigits
    minimumFractionDigits = 0
}.format(value)

/** Calories are never shown with decimals. */
fun formatKcal(value: Double): String = formatNumber(value, maxFractionDigits = 0)
