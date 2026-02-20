package com.example.factorization.lll

import com.example.factorization.utils.Rational
import java.math.BigInteger

typealias IntBasis = List<List<BigInteger>>
typealias RationalVector = List<Rational>

fun dotProduct(a: RationalVector, b: RationalVector): Rational {
    require(a.size == b.size)
    return a.indices.fold(Rational.ZERO) { acc, i -> acc + a[i] * b[i] }
}

fun normSquared(v: RationalVector): Rational = dotProduct(v, v)

/**
 * Computes Gram-Schmidt orthogonalization using Rational numbers for precision.
 * Returns (orthogonalBasis, muMatrix)
 */
fun gramSchmidt(basis: IntBasis): Pair<List<RationalVector>, List<RationalVector>> {
    val n = basis.size
    if (n == 0) return Pair(emptyList(), emptyList())

    val bStar = MutableList(n) { emptyList<Rational>() }
    val mu = MutableList(n) { MutableList(n) { Rational.ZERO } }

    for (i in 0 until n) {
        val bi = basis[i].map { Rational(it) }
        var tempVec = bi.toMutableList()

        for (j in 0 until i) {
            val bStarJ = bStar[j]
            val bStarJNorm2 = normSquared(bStarJ)
            if (bStarJNorm2 == Rational.ZERO) continue

            mu[i][j] = dotProduct(bi, bStarJ) / bStarJNorm2
            
            for (k in tempVec.indices) {
                tempVec[k] = tempVec[k] - mu[i][j] * bStar[j][k]
            }
        }
        bStar[i] = tempVec.toList()
    }

    return Pair(bStar, mu.map { it.toList() })
}

/**
 * LLL lattice basis reduction.
 * @param basis  Integer basis (list of row vectors)
 * @param delta  Lovász condition parameter, as a Rational
 * @return LLL-reduced basis
 */
fun lllReduce(basis: IntBasis, delta: Rational = Rational(BigInteger.valueOf(3), BigInteger.valueOf(4))): IntBasis {
    if (basis.isEmpty()) return basis
    val n = basis.size
    val dim = basis[0].size

    val B = Array(n) { i -> basis[i].toMutableList() }

    var k = 1
    while (k < n) {
        // We have to re-calculate GSO in each step in this simple version
        val (bStar, mu) = gramSchmidt(B.map { it.toList() })

        // Size-reduce: for j from k-1 down to 0
        for (j in k - 1 downTo 0) {
            val muKJ = mu[k][j]
            if (muKJ.abs() > Rational(BigInteger.ONE, BigInteger.valueOf(2))) {
                val rounded = muKJ.roundToLong()
                if (rounded != 0L) {
                    val roundedBig = BigInteger.valueOf(rounded)
                    for (idx in 0 until dim) {
                        B[k][idx] = B[k][idx] - roundedBig * B[j][idx]
                    }
                    // GSO needs to be updated after size reduction
                }
            }
        }
        
        // Recompute GSO after all size reductions for simplicity
        val (bStar2, mu2) = gramSchmidt(B.map { it.toList() })
        val bStarK = bStar2[k]
        val bStarKm1 = bStar2[k - 1]
        val muKKm1 = mu2[k][k - 1]

        // Lovász condition
        val lhs = normSquared(bStarK)
        val rhs = (delta - muKKm1 * muKKm1) * normSquared(bStarKm1)

        if (lhs.numerator * rhs.denominator >= rhs.numerator * lhs.denominator) {
            k++
        } else {
            // Swap B[k-1] and B[k]
            val tmp = B[k - 1]
            B[k - 1] = B[k]
            B[k] = tmp
            k = (k - 1).coerceAtLeast(1)
        }
    }

    return B.map { it.toList() }
}
