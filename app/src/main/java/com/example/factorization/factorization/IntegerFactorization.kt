package com.example.factorization.factorization

import com.example.factorization.models.ModContext
import com.example.factorization.models.Polynomial
import com.example.factorization.models.divideMod
import com.example.factorization.models.extendedGCDMod
import com.example.factorization.models.gcdMod
import com.example.factorization.models.makeMonicMod
import com.example.factorization.models.mod
import com.example.factorization.models.powMod
import com.example.factorization.models.randomPolynomial
import com.example.factorization.utils.MathUtils
import java.math.BigInteger

private fun isSquareFreeFixed(f: Polynomial, prime: BigInteger): Boolean {
    val ctx = ModContext(prime)
    val fMod = f.mod(ctx)
    val fPrimeMod = f.derivative().mod(ctx)
    if (fPrimeMod.isZero()) return fMod.deg() == 0
    val (_, _, gcd) = extendedGCDMod(fMod, fPrimeMod, ctx)
    return gcd.isOne() || gcd.isZero()
}

fun findGoodPrime(f: Polynomial): BigInteger {
    var prime = BigInteger.valueOf(3)
    repeat(200) {
        val lc = f.coefficients.last()
        if (lc.mod(prime) != BigInteger.ZERO && isSquareFreeFixed(f, prime)) return prime
        prime = MathUtils.nextPrime(prime)
    }
    throw ArithmeticException("Could not find a suitable prime for $f after 200 attempts")
}

private fun fixedEDF(f: Polynomial, d: Int, ctx: ModContext): List<Polynomial> {
    if (f.deg() <= 0) return emptyList()
    if (f.deg() == d) return listOf(makeMonicMod(f, ctx))

    while (true) {
        val a = randomPolynomial(f.deg() - 1, ctx)
        val exponent = (ctx.p.pow(d) - BigInteger.ONE) / BigInteger.valueOf(2)
        val b = a.powMod(exponent, f, ctx)
        val g = gcdMod(f, b.sub(Polynomial.ONE), ctx)

        if (g.deg() > 0 && g.deg() < f.deg()) {
            val quotient = f.divideMod(g, ctx).first
            return fixedEDF(g, d, ctx) + fixedEDF(quotient, d, ctx)
        }
    }
}

fun factorizeModP(f: Polynomial, prime: BigInteger): List<Polynomial> {
    val ctx = ModContext(prime)
    val fMod = makeMonicMod(f.mod(ctx), ctx)
    val ddFactors = dDF(fMod, prime)

    val irreducibles = mutableListOf<Polynomial>()
    for ((index, factor) in ddFactors.withIndex()) {
        val degree = index + 1
        if (factor.deg() > 0) {
            irreducibles.addAll(fixedEDF(factor, degree, ctx))
        }
    }
    return irreducibles
}

fun factorizeSquarefree(f: Polynomial): List<Polynomial> {
    if (f.deg() <= 0) return emptyList()
    if (f.deg() == 1) return listOf(f)

    var prime = findGoodPrime(f)
    repeat(50) {
        try {
            val modFactors = factorizeModP(f, prime)
            if (modFactors.size == 1) return listOf(f) // Irreducible mod p → irreducible over Z

            val targetMod = liftThreshold(f)
            val (tree, finalMod) = henselLiftFactors(f, modFactors, prime, targetMod)
            val leaves = extractLeaves(tree)
            val factors = recoverIntegerFactors(f, leaves, finalMod, prime)
            val product = factors.fold(Polynomial.ONE) { acc, p -> acc.mult(p) }
            if (product.primitivePart() == f.primitivePart()) {
                return factors
            }
            // Factor recovery failed: advance to the next good prime and retry
        } catch (e: Exception) {
            // Skip bad primes
        }
        // Advance to the next suitable prime
        prime = MathUtils.nextPrime(prime)
        while (f.coefficients.last().mod(prime) == BigInteger.ZERO || !isSquareFreeFixed(f, prime)) {
            prime = MathUtils.nextPrime(prime)
        }
    }
    // Exhausted retries; assume irreducible
    return listOf(f)
}

private val factorizationCache = mutableMapOf<Polynomial, List<Polynomial>>()

fun factorizeOverZ(f: Polynomial): List<Polynomial> {
    if (f.isZero()) return listOf(Polynomial.ZERO)
    if (f.deg() <= 0) return emptyList()

    // Sign-normalize so the leading coefficient is positive (required for Hensel lifting).
    val needsSignFlip = f.coefficients.last() < BigInteger.ZERO
    val normalized = if (needsSignFlip) f.scalarTimes(BigInteger.ONE.negate()) else f
    val primitive = normalized.primitivePart()

    if (primitive.deg() <= 0) return emptyList()
    if (primitive.deg() == 1) {
        // Adjust sign so product matches f.primitivePart().
        return if (needsSignFlip) listOf(primitive.scalarTimes(BigInteger.ONE.negate()))
               else listOf(primitive)
    }

    // Cache stores factors of the sign-normalized primitive.
    factorizationCache[primitive]?.let { cached ->
        return if (needsSignFlip) applySignFlip(cached) else cached
    }

    val sqfComponents = squarefreeDecomposition(primitive)
    val result = mutableListOf<Polynomial>()
    if (sqfComponents.isEmpty()) {
        // primitive is squarefree and has constant derivative — shouldn't happen for deg > 0
        result.addAll(factorizeSquarefree(primitive))
    } else {
        // Each component from Yun's algorithm is guaranteed squarefree.
        // Call factorizeSquarefree directly to avoid infinite recursion.
        for ((component, multiplicity) in sqfComponents) {
            val factors = factorizeSquarefree(component)
            repeat(multiplicity) {
                result.addAll(factors)
            }
        }
    }

    factorizationCache[primitive] = result
    // Negate the first factor to restore the original sign when needed.
    return if (needsSignFlip) applySignFlip(result) else result
}

/** Negates the first factor so the product of factors has the opposite sign. */
private fun applySignFlip(factors: List<Polynomial>): List<Polynomial> {
    if (factors.isEmpty()) return factors
    val adjusted = factors.toMutableList()
    adjusted[0] = adjusted[0].scalarTimes(BigInteger.ONE.negate())
    return adjusted
}
