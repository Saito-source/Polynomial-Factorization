package com.example.factorization.utils

import com.example.factorization.models.Polynomial
import java.math.BigInteger
import kotlin.random.Random
import kotlin.random.asJavaRandom

object MathUtils {

    fun gcd(a: BigInteger, b: BigInteger): BigInteger = a.gcd(b)

    fun extendedGcd(a: BigInteger, b: BigInteger): Triple<BigInteger, BigInteger, BigInteger> {
        if (b == BigInteger.ZERO) {
            return Triple(a, BigInteger.ONE, BigInteger.ZERO)
        }
        val (gcd, x1, y1) = extendedGcd(b, a.mod(b))
        val x = y1
        val y = x1 - (a / b) * y1
        return Triple(gcd, x, y)
    }

    fun modInverse(a: BigInteger, m: BigInteger): BigInteger = a.modInverse(m)

    fun isPrime(n: BigInteger, iterations: Int = 10): Boolean {
        if (n < BigInteger.valueOf(2)) return false
        if (n == BigInteger.valueOf(2) || n == BigInteger.valueOf(3)) return true
        if (n % BigInteger.valueOf(2) == BigInteger.ZERO) return false
        var d = n - BigInteger.ONE
        var r = 0
        while (d % BigInteger.valueOf(2) == BigInteger.ZERO) {
            d /= BigInteger.valueOf(2)
            r++
        }
        repeat(iterations) {
            var a: BigInteger
            do {
                a = BigInteger(n.bitLength(), Random.Default.asJavaRandom())
            } while (a < BigInteger.valueOf(2) || a >= n - BigInteger.valueOf(2))
            var x = a.modPow(d, n)
            if (x == BigInteger.ONE || x == n - BigInteger.ONE) return@repeat
            for (i in 0 until r - 1) {
                x = x.modPow(BigInteger.valueOf(2), n)
                if (x == n - BigInteger.ONE) return@repeat
            }
            return false
        }
        return true
    }

    fun nextPrime(n: BigInteger): BigInteger {
        var p = n
        if (p % BigInteger.valueOf(2) == BigInteger.ZERO) {
            p += BigInteger.ONE
        } else {
            p += BigInteger.valueOf(2)
        }
        while (!isPrime(p)) {
            p += BigInteger.valueOf(2)
        }
        return p
    }

    fun sqrt(n: BigInteger): BigInteger {
        if (n < BigInteger.ZERO) throw ArithmeticException("Negative sqrt")
        if (n == BigInteger.ZERO) return BigInteger.ZERO
        var x = n.shiftRight(n.bitLength() / 2)
        var y: BigInteger
        while (true) {
            y = x.add(n.divide(x)).shiftRight(1)
            if (y >= x) return x
            x = y
        }
    }

    fun l2NormCeil(f: Polynomial): BigInteger {
        val sumOfSquares = f.coefficients.fold(BigInteger.ZERO) { acc, c -> acc + c * c }
        val root = sqrt(sumOfSquares)
        return if (root * root < sumOfSquares) root + BigInteger.ONE else root
    }

    fun mignotteBound(f: Polynomial): BigInteger {
        return BigInteger.valueOf(2).pow(f.deg()) * l2NormCeil(f)
    }
}
