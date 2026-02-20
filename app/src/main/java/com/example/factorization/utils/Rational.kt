package com.example.factorization.utils

import java.math.BigInteger

data class Rational(val num: BigInteger, val den: BigInteger = BigInteger.ONE) {
    init {
        require(den != BigInteger.ZERO) { "Denominator cannot be zero." }
    }

    private val commonDivisor by lazy { num.gcd(den) }
    val numerator by lazy {
        val sign = if (den < BigInteger.ZERO) BigInteger.ONE.negate() else BigInteger.ONE
        sign * num.divide(commonDivisor)
    }
    val denominator by lazy {
        val sign = if (den < BigInteger.ZERO) BigInteger.ONE.negate() else BigInteger.ONE
        sign * den.divide(commonDivisor)
    }

    operator fun plus(other: Rational): Rational {
        val newNum = this.numerator * other.denominator + other.numerator * this.denominator
        val newDen = this.denominator * other.denominator
        return Rational(newNum, newDen)
    }

    operator fun minus(other: Rational): Rational {
        val newNum = this.numerator * other.denominator - other.numerator * this.denominator
        val newDen = this.denominator * other.denominator
        return Rational(newNum, newDen)
    }

    operator fun times(other: Rational): Rational {
        return Rational(this.numerator * other.numerator, this.denominator * other.denominator)
    }

    operator fun div(other: Rational): Rational {
        if (other.numerator == BigInteger.ZERO) throw ArithmeticException("Division by zero.")
        return Rational(this.numerator * other.denominator, this.denominator * other.numerator)
    }

    operator fun compareTo(other: Rational): Int {
        return (this.numerator * other.denominator).compareTo(other.numerator * this.denominator)
    }

    fun abs(): Rational {
        return Rational(numerator.abs(), denominator)
    }
    
    fun toDouble(): Double {
        if (denominator == BigInteger.ZERO) return Double.NaN
        return numerator.toBigDecimal().divide(denominator.toBigDecimal(), 30, java.math.RoundingMode.HALF_UP).toDouble()
    }

    fun roundToLong(): Long {
        return (numerator.toBigDecimal().divide(denominator.toBigDecimal(), 0, java.math.RoundingMode.HALF_UP)).toLong()
    }

    companion object {
        val ZERO = Rational(BigInteger.ZERO)
        val ONE = Rational(BigInteger.ONE)
    }

    override fun toString(): String {
        if (denominator == BigInteger.ONE) return "$numerator"
        return "$numerator/$denominator"
    }
}
