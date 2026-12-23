package dev.georgejr.fitme.ui.theme

import androidx.compose.ui.graphics.Color
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class ColorContrastTest {
    @Test
    fun `should keep the error text at WCAG AA contrast when drawn on paper and panel light`() {
        val paperContrast = contrast(ErrorText, Paper)
        val panelLightContrast = contrast(ErrorText, PanelLight)

        assertThat(paperContrast).isAtLeast(4.5)
        assertThat(panelLightContrast).isAtLeast(4.5)
    }

    @Test
    fun `should keep the over goal bar token pure red while error text uses the accessible red`() {
        assertThat(ErrorRed).isEqualTo(Color(0xFFFF0000))
        assertThat(ErrorText).isEqualTo(Color(0xFFB3261E))
        assertThat(ErrorText).isNotEqualTo(ErrorRed)
    }

    private fun contrast(
        foreground: Color,
        background: Color,
    ): Double {
        val first = relativeLuminance(foreground)
        val second = relativeLuminance(background)
        return (max(first, second) + 0.05) / (min(first, second) + 0.05)
    }

    private fun relativeLuminance(color: Color): Double = 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)

    private fun channel(value: Float): Double {
        val linear = value.toDouble()
        return if (linear <= 0.03928) {
            linear / 12.92
        } else {
            ((linear + 0.055) / 1.055).pow(2.4)
        }
    }
}
