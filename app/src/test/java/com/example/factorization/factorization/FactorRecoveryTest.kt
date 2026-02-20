package com.example.factorization.factorization

import com.example.factorization.models.Polynomial
import org.junit.Assert.*
import org.junit.Test
import java.math.BigInteger

class FactorRecoveryTest {

    private fun bi(v: Long) = BigInteger.valueOf(v)
    private fun poly(vararg coeffs: Long) = Polynomial(coeffs.map { bi(it) })

    @Test
    fun symmetricLift_noChange() {
        // All coefficients < M/2 → unchanged
        val f = poly(1, 2, 3)
        val lifted = symmetricLift(f, bi(100))
        assertEquals(f.coefficients, lifted.coefficients)
    }

    @Test
    fun symmetricLift_wrapsNegative() {
        // Coefficient 7 with modulus 10: 7 > 5 → 7 - 10 = -3
        val f = poly(7, 2)
        val lifted = symmetricLift(f, bi(10))
        assertEquals(bi(-3), lifted.coefficients[0])
        assertEquals(bi(2), lifted.coefficients[1])
    }

    @Test
    fun symmetricLift_boundary() {
        // Coefficient exactly M/2 → stays positive (floor division: 10/2=5, 5 is NOT > 5)
        val f = poly(5, 1)
        val lifted = symmetricLift(f, bi(10))
        assertEquals(bi(5), lifted.coefficients[0])
    }

    @Test
    fun exactDividesZ_true() {
        // (x^2-1) is divisible by (x-1)
        assertTrue(exactDividesZ(poly(-1, 0, 1), poly(-1, 1)))
    }

    @Test
    fun exactDividesZ_false() {
        // (x^2+1) is NOT divisible by (x-1)
        assertFalse(exactDividesZ(poly(1, 0, 1), poly(-1, 1)))
    }

    @Test
    fun recoverByTrialCombination_x2minus1() {
        // f = x^2 - 1, factors mod 5 lifted to 25: (x-1) and (x+1)
        // After symmetric lift these should be exact factors
        val f = poly(-1, 0, 1)
        val prime = bi(5)
        val liftedFactors = listOf(poly(-1, 1), poly(1, 1))  // x-1, x+1 as exact factors
        val modulus = bi(25)
        val factors = recoverByTrialCombination(f, liftedFactors, modulus)
        assertEquals(2, factors.size)
        val reconstructed = factors.fold(Polynomial.ONE) { acc, p -> acc.mult(p) }.primitivePart()
        assertEquals(f.primitivePart().coefficients, reconstructed.coefficients)
    }
}
