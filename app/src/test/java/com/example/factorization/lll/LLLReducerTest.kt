package com.example.factorization.lll

import com.example.factorization.utils.Rational
import org.junit.Assert.*
import org.junit.Test
import java.math.BigInteger

class LLLReducerTest {

    private fun bi(v: Long) = BigInteger.valueOf(v)
    private fun rat(n: Long, d: Long = 1) = Rational(bi(n), bi(d))
    private fun vector(vararg v: Long): RationalVector = v.map { rat(it) }

    @Test
    fun dotProduct_basic() {
        val a = vector(1, 2, 3)
        val b = vector(4, 5, 6)
        assertEquals(rat(32), dotProduct(a, b))
    }

    @Test
    fun normSquared_basic() {
        val v = vector(3, 4)
        assertEquals(rat(25), normSquared(v))
    }

    @Test
    fun gramSchmidt_orthogonal() {
        val basis: IntBasis = listOf(listOf(bi(1), bi(0)), listOf(bi(0), bi(1)))
        val (bStar, mu) = gramSchmidt(basis)
        assertEquals(vector(1, 0), bStar[0])
        assertEquals(vector(0, 1), bStar[1])
        assertEquals(Rational.ZERO, mu[1][0])
    }

    @Test
    fun gramSchmidt_nonOrthogonal() {
        val basis: IntBasis = listOf(listOf(bi(1), bi(1)), listOf(bi(1), bi(0)))
        val (bStar, mu) = gramSchmidt(basis)
        assertEquals(rat(1, 2), mu[1][0])
        assertEquals(vector(1, 1), bStar[0])
        assertEquals(rat(1, 2), bStar[1][0])
        assertEquals(rat(-1, 2), bStar[1][1])
    }

    @Test
    fun lllReduce_identityBasis() {
        val basis: IntBasis = listOf(listOf(bi(1), bi(0)), listOf(bi(0), bi(1)))
        val reduced = lllReduce(basis)
        assertEquals(2, reduced.size)
    }

    @Test
    fun lllReduce_classicExample() {
        val basis: IntBasis = listOf(
            listOf(bi(1), bi(1), bi(1)),
            listOf(bi(-1), bi(0), bi(2)),
            listOf(bi(3), bi(5), bi(6))
        )
        val reduced = lllReduce(basis)
        assertEquals(3, reduced.size)
        // The exact reduced basis can vary. We just check if it produces short vectors.
        val firstNorm = reduced[0].sumOf { it.toLong() * it.toLong() }
        assertTrue("First vector should have bounded norm, but was $firstNorm", firstNorm <= 2) // e.g., [0, 1, -1] has norm^2 = 2
    }

    @Test
    fun lllReduce_2d_nonTrivial() {
        val basis: IntBasis = listOf(listOf(bi(2), bi(0)), listOf(bi(1), bi(2)))
        val reduced = lllReduce(basis)
        assertEquals(2, reduced.size)
        assertTrue(reduced.all { row -> row.any { it != BigInteger.ZERO } })
    }

    @Test
    fun lllReduce_preservesDimension() {
        val basis: IntBasis = listOf(listOf(bi(3), bi(1)), listOf(bi(2), bi(1)))
        val reduced = lllReduce(basis)
        assertEquals(2, reduced.size)
        assertEquals(2, reduced[0].size)
    }
}
