package com.example.factorization.factorization

import com.example.factorization.models.Polynomial
import com.example.factorization.utils.MathUtils
import java.math.BigInteger

/**
 * Computes ceil(sqrt(sum of squares of coefficients)) — the L2 norm of f rounded up.
 */
fun l2NormCeil(f: Polynomial): BigInteger {
    val sumOfSquares = f.coefficients.fold(BigInteger.ZERO) { acc, c -> acc + c * c }
    val root = MathUtils.sqrt(sumOfSquares)
    return if (root * root < sumOfSquares) root + BigInteger.ONE else root
}

/**
 * Mignotte's bound: 2^deg(f) * l2NormCeil(f).
 */
fun mignotteBound(f: Polynomial): BigInteger {
    return BigInteger.valueOf(2).pow(f.deg()) * l2NormCeil(f)
}

/**
 * The lifting target: 2 * |lc(f)| * mignotteBound(f).
 */
fun liftThreshold(f: Polynomial): BigInteger {
    val lc = f.coefficients.last().abs()
    return BigInteger.valueOf(2) * lc * mignotteBound(f)
}

/**
 * Returns the minimum k such that prime^k > liftThreshold(f).
 */
fun requiredLiftingSteps(f: Polynomial, prime: BigInteger): Int {
    val target = liftThreshold(f)
    var power = prime
    var k = 1
    while (power <= target) {
        power *= prime
        k++
    }
    return k
}
