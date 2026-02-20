package com.example.factorization.factorization

import com.example.factorization.lll.IntBasis
import com.example.factorization.lll.lllReduce
import com.example.factorization.models.ModContext
import com.example.factorization.models.Polynomial
import com.example.factorization.models.divideMod
import com.example.factorization.models.mod
import com.example.factorization.utils.MathUtils
import com.example.factorization.utils.exactDivideZ
import java.math.BigInteger
import kotlin.math.min

/**
 * Converts polynomial coefficients from [0, modulus) to the symmetric range (-modulus/2, modulus/2].
 * If c > modulus/2, replaces c with c - modulus.
 */
fun symmetricLift(f: Polynomial, modulus: BigInteger): Polynomial {
    val half = modulus / BigInteger.valueOf(2)
    val lifted = f.coefficients.map { c ->
        val cMod = c.mod(modulus)
        if (cMod > half) cMod - modulus else cMod
    }
    return Polynomial(lifted)
}

/**
 * Builds the Zassenhaus lattice matrix for LLL-based factor combination search.
 * This is part of the old algorithm and not used by the new `recoverByLLL`.
 */
fun buildZassenhausLattice(liftedFactors: List<Polynomial>, f: Polynomial, modulus: BigInteger): IntBasis {
    val r = liftedFactors.size
    val n = f.deg() + 1
    val lc = f.coefficients.last()

    val rows = mutableListOf<List<BigInteger>>()
    for (i in 0 until r) {
        val row = MutableList(r + n) { BigInteger.ZERO }
        row[i] = modulus
        rows.add(row)
    }
    val product = productAll(liftedFactors)
    val scaled = symmetricLift(product.scalarTimes(lc), modulus)
    val lastRow = MutableList(r + n) { BigInteger.ZERO }
    for (i in 0 until r) lastRow[i] = BigInteger.ONE
    for (i in 0 until n) {
        lastRow[r + i] = scaled.coefficients.getOrElse(i) { BigInteger.ZERO }
    }
    rows.add(lastRow)
    return rows
}

/**
 * Returns true if [divisor] divides [dividend] exactly in Z[x].
 */
fun exactDividesZ(dividend: Polynomial, divisor: Polynomial): Boolean {
    if (divisor.isZero()) return false
    if (divisor.isConstant()) return true
    return try { exactDivideZ(dividend, divisor); true } catch (e: ArithmeticException) { false }
}

/**
 * Recovers integer factors by trying all subsets of [liftedFactors].
 * This is the fallback method.
 */
fun recoverByTrialCombination(
    f: Polynomial,
    liftedFactors: List<Polynomial>,
    modulus: BigInteger
): List<Polynomial> {
    val result = mutableListOf<Polynomial>()
    var remaining = f.primitivePart()
    val pool = liftedFactors.toMutableList()
    val lc = remaining.coefficients.last()

    var s = 1
    while (s <= pool.size / 2) {
        val subsets = combinations(pool.indices.toList(), s)
        var found = false
        for (subset in subsets) {
            val subFactors = subset.map { pool[it] }
            val productMod = productAll(subFactors)
            val modCtx = ModContext(modulus)
            val scaled = symmetricLift(productMod.scalarTimes(lc).mod(modCtx), modulus)
            val candidate = scaled.primitivePart()

            if (!candidate.isConstant() && exactDividesZ(remaining, candidate)) {
                result.add(candidate)
                remaining = exactDivideZ(remaining, candidate).primitivePart()
                val sortedIndices = subset.sortedDescending()
                for (idx in sortedIndices) pool.removeAt(idx)
                found = true
                break
            }
        }
        if (!found) s++
    }

    if (!remaining.isConstant()) {
        result.add(remaining)
    }
    return result
}

private fun <T> combinations(items: List<T>, k: Int): List<List<T>> {
    if (k == 0) return listOf(emptyList())
    if (items.isEmpty()) return emptyList()
    val head = items.first()
    val tail = items.drop(1)
    val withHead = combinations(tail, k - 1).map { listOf(head) + it }
    val withoutHead = combinations(tail, k)
    return withHead + withoutHead
}

/**
 * Builds the lattice for LLL-based factor finding, as per Algorithm 16.22.
 */
fun buildLLLattice(u: Polynomial, m: BigInteger, j: Int): IntBasis {
    val d = u.deg()
    if (j <= d || d < 0) return emptyList()
    val latticeBasis = mutableListOf<List<BigInteger>>()
    val dim = j
    for (i in 0 until j - d) {
        val p = u.mult(Polynomial.monomial(i))
        val vec = MutableList(dim) { BigInteger.ZERO }
        for (k in 0 until min(dim, p.coefficients.size)) {
            vec[k] = p.coefficients[k]
        }
        latticeBasis.add(vec)
    }
    for (i in 0 until d) {
        val p = Polynomial.monomial(i).scalarTimes(m)
        val vec = MutableList(dim) { BigInteger.ZERO }
        for (k in 0 until min(dim, p.coefficients.size)) {
            vec[k] = p.coefficients[k]
        }
        latticeBasis.add(vec)
    }
    return latticeBasis
}

/**
 * Recovers integer factors using LLL lattice reduction, based on Algorithm 16.22.
 */
fun recoverByLLL(
    f: Polynomial,
    liftedFactors: List<Polynomial>,
    modulus: BigInteger,
    p: BigInteger
): List<Polynomial> {
    var fStar = f.primitivePart()
    val T = liftedFactors.toMutableList()
    val G = mutableListOf<Polynomial>()
    val ctx = ModContext(p)
    val B = mignotteBound(f)

    while (T.isNotEmpty()) {
        val u = T.maxByOrNull { it.deg() } ?: break
        T.remove(u)

        var foundFactor = false
        for (j in u.deg() until fStar.deg()) {
            if (j == 0) continue
            val lattice = buildLLLattice(u, modulus, j)
            if (lattice.isEmpty()) continue
            
            val reducedBasis = lllReduce(lattice)
            if (reducedBasis.isEmpty() || reducedBasis[0].isEmpty()) continue
            val gStarPoly = Polynomial(reducedBasis[0].subList(0, min(j, reducedBasis[0].size)))

            if (gStarPoly.isConstant() || gStarPoly.isZero()) continue
            val ppG = gStarPoly.primitivePart()
            if (ppG.isConstant() || ppG.isZero()) continue

            try {
                val hStar = exactDivideZ(fStar, ppG)
                val ppH = hStar.primitivePart()
                if (mignotteBound(ppG) * mignotteBound(ppH) <= B) {
                    G.add(ppG)
                    fStar = ppH
                    val factorMod = ppG.mod(ctx)
                    T.removeIf { h -> 
                        try { factorMod.divideMod(h, ctx).second.isZero() } 
                        catch (e: ArithmeticException) { false } 
                    }
                    foundFactor = true
                    break
                }
            } catch (e: ArithmeticException) { /* Not a factor, continue */ }
        }

        if (foundFactor) {
            continue
        }
    }

    if (!fStar.isConstant()) {
        G.add(fStar)
    }

    if (G.isEmpty() && f.deg() > 0) {
        return recoverByTrialCombination(f, liftedFactors, modulus)
    }
    return G
}

/**
 * Recovers integer factors by trial combination (subset search).
 * Falls back to this from LLL when LLL cannot split the polynomial.
 */
fun recoverIntegerFactors(
    f: Polynomial,
    liftedFactors: List<Polynomial>,
    modulus: BigInteger,
    p: BigInteger
): List<Polynomial> {
    return recoverByTrialCombination(f, liftedFactors, modulus)
}
