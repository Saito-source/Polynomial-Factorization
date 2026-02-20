package com.example.factorization.factorization

import com.example.factorization.models.Polynomial
import com.example.factorization.utils.exactDivideZ
import com.example.factorization.utils.pseudoGcdZ
import com.example.factorization.utils.pseudoRemainder
import org.junit.Assert.*
import org.junit.Test
import java.math.BigInteger

class SquarefreeDecompositionTest {

    private fun bi(v: Long) = BigInteger.valueOf(v)
    private fun poly(vararg coeffs: Long) = Polynomial(coeffs.map { bi(it) })

    @Test
    fun pseudoRemainder_basic() {
        // x^2 - 1 divided by x - 1 should give remainder 0
        val f = poly(-1, 0, 1)
        val g = poly(-1, 1)
        val rem = pseudoRemainder(f, g)
        assertTrue("Expected zero remainder", rem.isZero())
    }

    @Test
    fun pseudoGcdZ_coprime() {
        // gcd(x+1, x-1) should be 1 (coprime)
        val f = poly(1, 1)
        val g = poly(-1, 1)
        val gcd = pseudoGcdZ(f, g)
        assertTrue("Expected gcd=1 for coprime polynomials", gcd.isOne())
    }

    @Test
    fun pseudoGcdZ_commonFactor() {
        // gcd((x-1)(x+1), (x-1)) = x-1
        val f = poly(-1, 0, 1)  // x^2 - 1 = (x-1)(x+1)
        val g = poly(-1, 1)     // x - 1
        val gcd = pseudoGcdZ(f, g).primitivePart()
        assertEquals(g.coefficients, gcd.coefficients)
    }

    @Test
    fun exactDivideZ_clean() {
        // (x^2-1) / (x-1) = x+1
        val dividend = poly(-1, 0, 1)
        val divisor = poly(-1, 1)
        val quotient = exactDivideZ(dividend, divisor)
        assertEquals(poly(1, 1).coefficients, quotient.coefficients)
    }

    @Test(expected = ArithmeticException::class)
    fun exactDivideZ_notExact() {
        // (x^2 + 1) / (x - 1) is not exact
        exactDivideZ(poly(1, 0, 1), poly(-1, 1))
    }

    @Test
    fun squarefreeDecomposition_squarefree() {
        // x^2 - 1 is squarefree → one factor with multiplicity 1
        // Actually x^2-1 = (x-1)(x+1) → squarefree means Yun gives each as multiplicity-1 parts
        val f = poly(-1, 0, 1)
        val decomp = squarefreeDecomposition(f)
        // The product of all (factor^multiplicity) should equal f.primitivePart()
        val reconstructed = decomp.fold(Polynomial.ONE) { acc, (p, m) -> acc.mult(p.powers(m)) }
        assertEquals(f.primitivePart().coefficients, reconstructed.primitivePart().coefficients)
    }

    @Test
    fun squarefreeDecomposition_perfectSquare() {
        // (x-1)^2 = x^2 - 2x + 1 → one squarefree component (x-1) with multiplicity 2
        val f = poly(1, -2, 1)
        val decomp = squarefreeDecomposition(f)
        assertTrue("Expected at least one component", decomp.isNotEmpty())
        val reconstructed = decomp.fold(Polynomial.ONE) { acc, (p, m) -> acc.mult(p.powers(m)) }
        assertEquals(f.primitivePart().coefficients, reconstructed.primitivePart().coefficients)
        // The component with multiplicity 2 should be (x-1)
        val mult2 = decomp.find { it.second == 2 }
        assertNotNull("Expected a factor with multiplicity 2", mult2)
        assertEquals(poly(-1, 1).coefficients, mult2!!.first.coefficients)
    }

    @Test
    fun squarefreeDecomposition_linearFactor() {
        // 2x - 2 = 2(x-1): primitive part is x-1, which is squarefree
        val f = poly(-2, 2)
        val decomp = squarefreeDecomposition(f)
        val reconstructed = decomp.fold(Polynomial.ONE) { acc, (p, m) -> acc.mult(p.powers(m)) }
        assertEquals(f.primitivePart().coefficients, reconstructed.primitivePart().coefficients)
    }
}
