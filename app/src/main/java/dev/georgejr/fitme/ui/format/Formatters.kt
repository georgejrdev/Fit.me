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

/**
 * Formats [value] for an editable decimal field: no grouping separator and a comma as the
 * decimal mark, so the text can be parsed back.
 */
fun formatDecimalInput(value: Double): String = if (value == value.toLong().toDouble()) {
    value.toLong().toString()
} else {
    value.toString().replace('.', ',')
}
