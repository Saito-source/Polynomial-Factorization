package com.example.factorization.factorization

import com.example.factorization.models.Polynomial
import org.junit.Assert.*
import org.junit.Test
import java.math.BigInteger

class IntegerFactorizationTest {

    private fun bi(v: Long) = BigInteger.valueOf(v)
    private fun poly(vararg coeffs: Long) = Polynomial(coeffs.map { bi(it) })

    /** Verifies that the product of the factors equals f.primitivePart(). */
    private fun verifyFactors(f: Polynomial, factors: List<Polynomial>) {
        val product = factors.fold(Polynomial.ONE) { acc, p -> acc.mult(p) }.primitivePart()
        assertEquals(
            "Product of factors should equal f.primitivePart()",
            f.primitivePart().coefficients,
            product.coefficients
        )
    }

    @Test
    fun factorizeOverZ_x2minus1() {
        // x^2 - 1 = (x-1)(x+1)
        val f = poly(-1, 0, 1)
        val factors = factorizeOverZ(f)
        assertEquals("Expected 2 factors", 2, factors.size)
        verifyFactors(f, factors)
    }

    @Test
    fun factorizeOverZ_x2minus5xPlus6() {
        // x^2 - 5x + 6 = (x-2)(x-3)
        val f = poly(6, -5, 1)
        val factors = factorizeOverZ(f)
        assertEquals("Expected 2 factors", 2, factors.size)
        verifyFactors(f, factors)
    }

    @Test
    fun factorizeOverZ_irreducible() {
        // x^2 + x + 1 is irreducible over Z
        val f = poly(1, 1, 1)
        val factors = factorizeOverZ(f)
        assertEquals("Expected 1 factor (irreducible)", 1, factors.size)
        verifyFactors(f, factors)
    }

    @Test
    fun factorizeOverZ_x4minus1() {
        // x^4 - 1 = (x-1)(x+1)(x^2+1)
        val f = poly(-1, 0, 0, 0, 1)
        val factors = factorizeOverZ(f)
        assertEquals("Expected 3 factors", 3, factors.size)
        verifyFactors(f, factors)
    }

    @Test
    fun factorizeOverZ_withContent() {
        // 2x^2 - 2 = 2(x-1)(x+1): after content extraction → (x-1)(x+1)
        val f = poly(-2, 0, 2)
        val factors = factorizeOverZ(f)
        assertEquals("Expected 2 factors after content extraction", 2, factors.size)
        verifyFactors(f, factors)
    }

    @Test
    fun factorizeOverZ_x4minus5x2Plus6() {
        // x^4 - 5x^2 + 6 = (x^2-2)(x^2-3)
        val f = poly(6, 0, -5, 0, 1)
        val factors = factorizeOverZ(f)
        assertEquals("Expected 2 factors", 2, factors.size)
        verifyFactors(f, factors)
    }

    @Test
    fun factorizeOverZ_linear() {
        // x - 3 is irreducible
        val f = poly(-3, 1)
        val factors = factorizeOverZ(f)
        assertEquals(1, factors.size)
        verifyFactors(f, factors)
    }

    @Test
    fun factorizeOverZ_constant() {
        // Constant polynomial: no polynomial factors
        val f = poly(5)
        val factors = factorizeOverZ(f)
        assertEquals(0, factors.size)
    }

    @Test
    fun findGoodPrime_basic() {
        // x^2 - 1: lc=1, should easily find a prime
        val f = poly(-1, 0, 1)
        val prime = findGoodPrime(f)
        assertTrue("Prime should be > 2", prime > BigInteger.TWO)
    }

    @Test
    fun factorizeModP_x2minus1mod5() {
        // x^2 - 1 mod 5 = (x-1)(x+1) → 2 factors
        val f = poly(-1, 0, 1)
        val factors = factorizeModP(f, bi(5))
        assertEquals(2, factors.size)
    }
}
