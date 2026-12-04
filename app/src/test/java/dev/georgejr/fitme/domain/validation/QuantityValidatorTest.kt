package dev.georgejr.fitme.domain.validation

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class QuantityValidatorTest {
    @Test
    fun `should reject a quantity of zero`() {
        assertThat(QuantityValidator.isValid(0.0)).isFalse()
    }

    @Test
    fun `should reject a negative quantity`() {
        assertThat(QuantityValidator.isValid(-1.0)).isFalse()
    }

    @Test
    fun `should reject a NaN quantity`() {
        assertThat(QuantityValidator.isValid(Double.NaN)).isFalse()
    }

    @Test
    fun `should reject an infinite quantity`() {
        assertThat(QuantityValidator.isValid(Double.POSITIVE_INFINITY)).isFalse()
    }

    @Test
    fun `should accept a tiny positive quantity`() {
        assertThat(QuantityValidator.isValid(0.001)).isTrue()
    }

    @Test
    fun `should accept a normal positive quantity`() {
        assertThat(QuantityValidator.isValid(150.0)).isTrue()
    }
}
