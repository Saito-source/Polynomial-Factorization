package com.example.factorization.models

import com.example.factorization.models.ModContext

import java.math.BigInteger
import kotlin.math.max
import kotlin.random.Random
import kotlin.random.asJavaRandom

/**
 * Applies the modulus operation to each coefficient of a polynomial.
 * This is a safer implementation that avoids index errors with zero polynomials.
 */
fun Polynomial.mod(ctx: ModContext): Polynomial {
    val newCoefficients = this.coefficients.map { ctx.mod(it) }
    return Polynomial(coeffs = newCoefficients)
}

fun addMod(a: Polynomial, b: Polynomial, ctx: ModContext): Polynomial {
    return a.add(b).mod(ctx)
}

/**
 * Implements modular exponentiation for polynomials using exponentiation by squaring.
 * Calculates `(base ^ exponent) mod modPoly`.
 */
fun Polynomial.powMod(exponent: BigInteger, modPoly: Polynomial, ctx: ModContext): Polynomial {
    var res = Polynomial.ONE
    var b = this
    var e = exponent

    while (e > BigInteger.ZERO) {
        if (e.testBit(0)) { // if exponent is odd
            res = res.mult(b).divideMod(modPoly, ctx).second
        }
        e = e.shiftRight(1)
        b = b.mult(b).divideMod(modPoly, ctx).second
    }
    return res
}

fun getMultiplicityMod(f: Polynomial, g:Polynomial, ctx: ModContext): Int {
    var multiplicity = 0
    var temp_f = f
    while(!temp_f.isZero() && temp_f.divideMod(g,ctx).second.isZero()) {
        multiplicity++
        temp_f = temp_f.divideMod(g,ctx).first
    }
    return multiplicity
}


private val  random = Random.Default.asJavaRandom()

fun randomPolynomial(maxDegree: Int, ctx: ModContext): Polynomial {
    val coeffs = MutableList(maxDegree + 1) {
        BigInteger(ctx.p.bitLength(), random).mod(ctx.p)
    }
    return Polynomial(coeffs)
}

/**
 * Extended GCD for polynomials over Z/pZ.
 * Returns (r, s, t) such that r*g + s*h = t (= gcd).
 */
fun extendedGCDMod(g: Polynomial, h: Polynomial, ctx: ModContext): Triple<Polynomial, Polynomial, Polynomial> {
    // Invariant: old_r * g + old_s * h = old_t
    var old_r = Polynomial.ONE
    var old_s = Polynomial.ZERO
    var old_t = g.mod(ctx)

    var r = Polynomial.ZERO
    var s = Polynomial.ONE
    var t = h.mod(ctx)

    while (!t.isZero()) {
        val (q, rem) = old_t.divideMod(t, ctx)

        old_t = t
        t = rem

        val new_r = old_r.sub(q.mult(r)).mod(ctx)
        old_r = r
        r = new_r


        val new_s = old_s.sub(q.mult(s)).mod(ctx)
        old_s = s
        s = new_s
    }

    // Make the GCD monic
    if (!old_t.isZero() && !old_t.isOne()) {
        val leadInv = ctx.inv(old_t.coefficients.last())
        old_r = old_r.scalarTimes(leadInv).mod(ctx)
        old_s = old_s.scalarTimes(leadInv).mod(ctx)
        old_t = old_t.scalarTimes(leadInv).mod(ctx)
    }

    return Triple(old_r, old_s, old_t)
}

fun mulMod(a: Polynomial, b: Polynomial, ctx: ModContext): Polynomial {
    return a.mult(b).mod(ctx)
}




fun Polynomial.divideMod(divisor: Polynomial, ctx: ModContext): Pair<Polynomial, Polynomial> {
    if (divisor.isZero()) {
        throw ArithmeticException("Division by zero polynomial")
    }

    var quotient = Polynomial.ZERO
    var remainder = this.mod(ctx)
    val monicDivisor = divisor.mod(ctx)

    while (!remainder.isZero() && remainder.deg() >= monicDivisor.deg()) {
        val remainderLdngCoeff = remainder.coefficients.last()
        val divisorLdngCoeff = monicDivisor.coefficients.last()

        val invDivisorLdngCoeff = ctx.inv(divisorLdngCoeff)
        val scale = ctx.mod(remainderLdngCoeff * invDivisorLdngCoeff)
        val degreeDiff = remainder.deg() - monicDivisor.deg()

        val term = Polynomial.monomial(degreeDiff).scalarTimes(scale)
        quotient = quotient.add(term)
        remainder = remainder.sub(monicDivisor.mult(term)).mod(ctx)
    }

    return Pair(quotient.mod(ctx), remainder)
}

fun makeMonicMod(a: Polynomial, ctx: ModContext): Polynomial {
    val leadingCoeff = a.coefficients.last()
    return a.scalarTimes(ctx.inv(leadingCoeff)).mod(ctx)
}

fun gcdMod(a: Polynomial, b: Polynomial, ctx: ModContext): Polynomial {
    if (b.isZero()) {
        return a
    }
    val remainder = a.divideMod(b, ctx).second
    return gcdMod(b, remainder, ctx)
}

fun isSquareFree(f: Polynomial, ctx: ModContext): Boolean {
    val derivative = f.derivative()
    val g = gcdMod(f, derivative, ctx)
    return g.isOne() || g.isZero()
}

data class Polynomial(
    val coeffs: List<BigInteger>,
) {

    val coefficients: List<BigInteger>

    init {
        require (coeffs.isNotEmpty()){"Coefficients cannot be empty"}
        coefficients =  removeTrailingZeros(coeffs)
    }

    private fun removeTrailingZeros(coeffs: List<BigInteger>): List<BigInteger> {
        var lastIndex = coeffs.size - 1
        while (lastIndex > 0 && coeffs[lastIndex] == BigInteger.ZERO) {
            lastIndex--
        }
        return coeffs.subList(0, lastIndex + 1)
    }

    fun isZero(): Boolean = (coefficients.size == 1) && (coefficients.first() == BigInteger.ZERO)

    fun isOne(): Boolean = (coefficients.size == 1) && (coefficients.first() == BigInteger.ONE)

    fun deg(): Int {
        if (this.isZero()) return -1
        return this.coefficients.size - 1
    }


    fun mult(other: Polynomial): Polynomial {
        if (this.isZero() || other.isZero()) return ZERO

        val deg = this.deg()
        val otherDeg = other.deg()
        val resCoefficients = MutableList(deg + otherDeg + 1) {BigInteger.ZERO}

        for (i in this.coefficients.indices) {
            for (j in other.coefficients.indices) {
                resCoefficients[i + j] = resCoefficients[i+j] + (this.coefficients[i] * other.coefficients[j])
            }
        }

        return Polynomial(coeffs = resCoefficients)
    }

    fun add(other: Polynomial): Polynomial {
        // max(deg, deg, 0)+1 ensures at least size 1 when both are zero (deg=-1)
        val resSize = maxOf(this.deg(), other.deg(), 0) + 1
        val resCoefficients = MutableList(resSize) {BigInteger.ZERO}

        for (i in 0 until resSize) {
            val selfCoeff = this.coefficients.getOrNull(i) ?: BigInteger.ZERO
            val otherCoeff = other.coefficients.getOrNull(i) ?: BigInteger.ZERO
            resCoefficients[i] = selfCoeff + otherCoeff
        }

        return Polynomial(coeffs = resCoefficients)
    }

    fun sub(other: Polynomial): Polynomial {
        val resSize = maxOf(this.deg(), other.deg(), 0) + 1
        val resCoefficients = MutableList(resSize) {BigInteger.ZERO}
        for (i in 0 until resSize) {
            val selfCoeff = this.coefficients.getOrNull(i) ?: BigInteger.ZERO
            val otherCoeff = other.coefficients.getOrNull(i) ?: BigInteger.ZERO
            resCoefficients[i] = selfCoeff - otherCoeff
        }
        return Polynomial(coeffs = resCoefficients)
    }

    fun scalarTimes(num: BigInteger): Polynomial {
        if (num == BigInteger.ZERO) return ZERO
        val resCoefficients = this.coefficients.map { it * num }
        return Polynomial(coeffs = resCoefficients)
    }

    fun powers(n: Int) : Polynomial {
        if (n == 0) return ONE
        if (n == 1) return this

        var res = this
        for (i in 1 until n) {
            res = res.mult(this)
        }
        return res
    }

    fun derivative(): Polynomial {
        if (deg() < 1) return ZERO
        val resCoefficients = MutableList(this.deg()){BigInteger.ZERO}
        for (i in 0 until this.deg()) {
            resCoefficients[i] = coefficients[i + 1] * BigInteger.valueOf(i + 1L)
        }
        return Polynomial(coeffs = resCoefficients)
    }

    fun evaluateAt(at: BigInteger): BigInteger {
        var res =  this.coefficients.last()
        for (i in this.deg() - 1 downTo 0) {
            res = res * at + this.coefficients[i]
        }
        return res
    }

    fun content(): BigInteger {
        var gcd = coefficients[0].abs()
        for (i in 1 until coefficients.size) {
            gcd = gcd.gcd(this.coefficients[i].abs())
        }
        return gcd
    }

    fun primitivePart(): Polynomial {
        val c = content()
        if (c == BigInteger.ONE) return this
        return Polynomial(coefficients.map{it.divide(c)})
    }

    companion object {
        fun monomial(deg: Int): Polynomial {
            if (deg < 0) return ZERO
            val resCoefficients = MutableList(deg + 1) {if (it == deg) BigInteger.ONE else BigInteger.ZERO}
            return Polynomial(coeffs = resCoefficients)
        }

        val ZERO = Polynomial(listOf(BigInteger.ZERO))
        val ONE = Polynomial(listOf(BigInteger.ONE))
    }
}