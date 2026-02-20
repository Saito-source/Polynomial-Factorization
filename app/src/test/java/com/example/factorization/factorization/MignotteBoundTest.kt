package com.example.factorization.factorization

import com.example.factorization.models.Polynomial
import org.junit.Assert.*
import org.junit.Test
import java.math.BigInteger

class MignotteBoundTest {

    private fun bi(v: Long) = BigInteger.valueOf(v)
    private fun poly(vararg coeffs: Long) = Polynomial(coeffs.map { bi(it) })

    @Test
    fun l2NormCeil_simpleExample() {
        // x^2 - 1: coefficients [-1, 0, 1], sum of squares = 1 + 0 + 1 = 2, ceil(sqrt(2)) = 2
        val f = poly(-1, 0, 1)
        val norm = l2NormCeil(f)
        assertEquals(bi(2), norm)
    }

    @Test
    fun l2NormCeil_perfectSquare() {
        // Polynomial [3, 4]: norm = sqrt(9+16) = sqrt(25) = 5 exactly
        val f = poly(3, 4)
        assertEquals(bi(5), l2NormCeil(f))
    }

    @Test
    fun mignotteBound_positiveDegree() {
        val f = poly(-1, 0, 1)  // deg 2
        val bound = mignotteBound(f)
        // 2^2 * ceil(sqrt(2)) = 4 * 2 = 8
        assertEquals(bi(8), bound)
    }

    @Test
    fun liftThreshold_basic() {
        val f = poly(-1, 0, 1)  // lc = 1, mignotteBound = 8
        val threshold = liftThreshold(f)
        // 2 * 1 * 8 = 16
        assertEquals(bi(16), threshold)
    }

    @Test
    fun requiredLiftingSteps_basic() {
        val f = poly(-1, 0, 1)  // threshold = 16
        val prime = bi(5)
        val steps = requiredLiftingSteps(f, prime)
        // 5^1=5 <= 16, 5^2=25 > 16 → need k=2
        assertEquals(2, steps)
    }
}
