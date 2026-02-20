package com.example.factorization.utils

import com.example.factorization.models.Polynomial
import java.math.BigInteger

/**
 * Computes the pseudo-remainder of f divided by g over Z[x].
 * pseudo-remainder = lc(g)^(deg(f)-deg(g)+1) * f mod g
 * This avoids fractions when working over Z.
 */
fun pseudoRemainder(f: Polynomial, g: Polynomial): Polynomial {
    if (g.isZero()) throw ArithmeticException("Division by zero polynomial")
    if (f.deg() < g.deg()) return f

    val delta = f.deg() - g.deg() + 1
    val lc = g.coefficients.last()
    val multiplier = lc.pow(delta)
    var rem = f.scalarTimes(multiplier)

    val gLc = g.coefficients.last()
    while (!rem.isZero() && rem.deg() >= g.deg()) {
        val scale = rem.coefficients.last()
        val degreeDiff = rem.deg() - g.deg()
        val term = g.scalarTimes(scale).let {
            // shift it by degreeDiff positions
            val shifted = MutableList(degreeDiff + it.coefficients.size) { i ->
                if (i < degreeDiff) BigInteger.ZERO else it.coefficients[i - degreeDiff]
            }
            Polynomial(shifted)
        }
        rem = rem.scalarTimes(gLc).sub(term)
    }
    return rem
}

/**
 * GCD in Z[x] via pseudo-remainder PRS; returns the primitive part of the result.
 */
fun pseudoGcdZ(f: Polynomial, g: Polynomial): Polynomial {
    if (f.isZero()) return if (g.isZero()) Polynomial.ONE else g.primitivePart()
    if (g.isZero()) return f.primitivePart()

    var a = if (f.deg() >= g.deg()) f else g
    var b = if (f.deg() >= g.deg()) g else f

    while (!b.isZero()) {
        val prem = pseudoRemainder(a, b)
        val r = if (prem.isZero()) Polynomial.ZERO else prem.primitivePart()
        a = b
        b = r
    }
    // Normalize to positive leading coefficient
    val result = a.primitivePart()
    return if (result.coefficients.last() < BigInteger.ZERO) result.scalarTimes(BigInteger.ONE.negate()) else result
}

/**
 * Exact integer polynomial division: dividend / divisor assuming divisor divides dividend exactly.
 * Performs polynomial long division over Z; throws if not exact.
 */
fun exactDivideZ(dividend: Polynomial, divisor: Polynomial): Polynomial {
    if (divisor.isZero()) throw ArithmeticException("Division by zero polynomial")
    if (dividend.isZero()) return Polynomial.ZERO
    if (dividend.deg() < divisor.deg()) throw ArithmeticException("Divisor degree exceeds dividend degree")

    val divisorLc = divisor.coefficients.last()
    var rem = dividend
    val quotientCoeffs = MutableList(dividend.deg() - divisor.deg() + 1) { BigInteger.ZERO }

    while (!rem.isZero() && rem.deg() >= divisor.deg()) {
        val remLc = rem.coefficients.last()
        val (q, r) = remLc.divideAndRemainder(divisorLc)
        if (r != BigInteger.ZERO) throw ArithmeticException("Not an exact division: $remLc / $divisorLc has remainder $r")
        val degreeDiff = rem.deg() - divisor.deg()
        quotientCoeffs[degreeDiff] = q
        val subtracted = divisor.scalarTimes(q).let {
            val shifted = MutableList(degreeDiff + it.coefficients.size) { i ->
                if (i < degreeDiff) BigInteger.ZERO else it.coefficients[i - degreeDiff]
            }
            Polynomial(shifted)
        }
        rem = rem.sub(subtracted)
    }

    if (!rem.isZero()) throw ArithmeticException("Polynomial is not exactly divisible")
    return Polynomial(quotientCoeffs)
}
