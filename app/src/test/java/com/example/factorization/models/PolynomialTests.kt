package com.example.factorization.models

import org.junit.Assert.*
import org.junit.Test
import java.math.BigInteger

/**
 * Unit tests for the Polynomial class.
 */
class PolynomialTests {

    private fun bi(v: Long) = BigInteger.valueOf(v)
    private fun poly(vararg coeffs: Long) = Polynomial(coeffs.map { bi(it) })

    @Test
    fun polynomial_degreesCorrect() {
        val p1 = poly(-4, 0, 1)   // x^2 - 4
        assertEquals(2, p1.deg())

        val p2 = poly(1, 5, 0, 2)  // 2x^3 + 5x + 1
        assertEquals(3, p2.deg())

        val p3 = poly(10)  // constant
        assertEquals(0, p3.deg())

        val p4 = poly(0)  // zero polynomial
        assertEquals(-1, p4.deg())
    }

    @Test
    fun polynomial_coefficientsStored() {
        val p = poly(-4, 0, 1)
        assertEquals(bi(-4), p.coefficients[0])
        assertEquals(bi(0), p.coefficients[1])
        assertEquals(bi(1), p.coefficients[2])
    }

    @Test
    fun polynomial_trailingZerosStripped() {
        val p = Polynomial(listOf(bi(1), bi(2), bi(0)))
        assertEquals(1, p.deg())
    }

    @Test
    fun polynomial_isZero() {
        assertTrue(Polynomial.ZERO.isZero())
        assertFalse(poly(1).isZero())
    }
}
