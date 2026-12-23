package dev.georgejr.fitme.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.georgejr.fitme.R

/**
 * Frame typography: Source Serif 4 at 10/12/14/16 px, always with 0.08em tracking.
 *
 * The Google Fonts family is a variable font, so the weights are the same resource with a
 * different `wght` axis value (200, 300 and 400).
 */
private val SourceSerif =
    FontFamily(
        Font(
            resId = R.font.source_serif_4,
            weight = FontWeight.ExtraLight,
            variationSettings = FontVariation.Settings(FontVariation.weight(200)),
        ),
        Font(
            resId = R.font.source_serif_4,
            weight = FontWeight.Light,
            variationSettings = FontVariation.Settings(FontVariation.weight(300)),
        ),
        Font(
            resId = R.font.source_serif_4,
            weight = FontWeight.Normal,
            variationSettings = FontVariation.Settings(FontVariation.weight(400)),
        ),
    )

private val Base =
    TextStyle(
        fontFamily = SourceSerif,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.08.em,
    )

/**
 * The exact text styles used by the frames. The Material scale maps every slot to one of these
 * sizes so material components (dialogs) stay in the same family.
 */
object FitMeType {
    /** Section and screen titles: Source Serif 4 Regular, 16 px. */
    val title16 = Base.copy(fontSize = 16.sp, fontWeight = FontWeight.Normal)

    /** Buttons and primary labels: Source Serif 4 Light, 16 px. */
    val button16 = Base.copy(fontSize = 16.sp, fontWeight = FontWeight.Light)

    /** Descriptions and list rows: Source Serif 4 Regular, 14 px. */
    val description14 = Base.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal)

    /** Dialog messages: Source Serif 4 Light, 14 px. */
    val message14 = Base.copy(fontSize = 14.sp, fontWeight = FontWeight.Light)

    /** Form labels and values: Source Serif 4 Regular, 12 px. */
    val label12 = Base.copy(fontSize = 12.sp, fontWeight = FontWeight.Normal)

    /** Counter values and view-meal description: Source Serif 4 Light, 12 px. */
    val counter12 = Base.copy(fontSize = 12.sp, fontWeight = FontWeight.Light)

    /** Links, placeholders and brand text: Source Serif 4 Regular, 10 px. */
    val caption10 = Base.copy(fontSize = 10.sp, fontWeight = FontWeight.Normal)

    /** Counter captions: Source Serif 4 ExtraLight, 10 px. */
    val mini10 = Base.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraLight)
}

val FitMeTypography =
    Typography(
        displayLarge = FitMeType.title16,
        displayMedium = FitMeType.title16,
        displaySmall = FitMeType.title16,
        headlineLarge = FitMeType.title16,
        headlineMedium = FitMeType.title16,
        headlineSmall = FitMeType.title16,
        titleLarge = FitMeType.title16,
        titleMedium = FitMeType.title16,
        titleSmall = FitMeType.label12,
        bodyLarge = FitMeType.button16,
        bodyMedium = FitMeType.description14,
        bodySmall = FitMeType.caption10,
        labelLarge = FitMeType.button16,
        labelMedium = FitMeType.label12,
        labelSmall = FitMeType.caption10,
    )
