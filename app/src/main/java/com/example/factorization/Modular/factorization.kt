package com.example.factorization.factorization

import android.R.attr.left
import com.example.factorization.models.ModContext
import com.example.factorization.models.Polynomial
import com.example.factorization.models.FactorTreeNode
import com.example.factorization.models.divideMod
import com.example.factorization.models.gcdMod
import com.example.factorization.models.isSquareFree
import com.example.factorization.models.makeMonicMod
import com.example.factorization.models.mod
import com.example.factorization.models.powMod
import com.example.factorization.models.randomPolynomial
import com.example.factorization.models.extendedGCDMod
import java.math.BigInteger

fun isGoodPrime(f: Polynomial, prime: BigInteger): Boolean {
    val leadingCoeff = f.coefficients.last()
    if (leadingCoeff.mod(prime) == BigInteger.ZERO) return false
    return isSquareFree(f, ModContext(prime))
}

/**
 * Distinct-degree factorization.
 * Returns a list where element i is the product of all irreducible factors of degree i+1.
 */
fun dDF(f: Polynomial, prime: BigInteger): List<Polynomial> {
    val ctx = ModContext(prime)
    var power = Polynomial.monomial(1) // x
    val res = mutableListOf<Polynomial>()
    var remaining = f
    for (i in 1..f.deg()) {
        // Compute x^(p^i) mod remaining by raising power to the p-th power
        power = power.powMod(prime, remaining, ctx)
        val g = gcdMod(power.sub(Polynomial.monomial(1)), remaining, ctx)
        res.add(g)
        if (!g.isOne()) {
            remaining = remaining.divideMod(g, ctx).first
        }
    }
    return res
}

/**
 * Equal-degree factorization: splits f into irreducible factors all of degree d.
 * Uses Cantor-Zassenhaus algorithm.
 */
fun equalDegreeFactorization(f: Polynomial, d: Int, ctx: ModContext): List<Polynomial> {
    if (f.deg() <= 0) return emptyList()
    if (f.deg() == d) return listOf(makeMonicMod(f, ctx))

    while (true) {
        val a = randomPolynomial(f.deg() - 1, ctx)
        val exponent = (ctx.p.pow(d) - BigInteger.ONE) / BigInteger.valueOf(2)
        val b = a.powMod(exponent, f, ctx)
        val g = gcdMod(f, b.sub(Polynomial.ONE), ctx)

        if (g.deg() > 0 && g.deg() < f.deg()) {
            val quotient = f.divideMod(g, ctx).first
            return equalDegreeFactorization(g, d, ctx) +
                    equalDegreeFactorization(quotient, d, ctx)
        }
    }
}

/**
 * Single Hensel lifting step: lifts a factorization f ≡ g·h (mod m)
 * with s·g + t·h ≡ 1 (mod m) to mod m^2.
 */
fun henselStep(node: FactorTreeNode, mod: BigInteger): FactorTreeNode {
    val f = node.value
    val g = node.left!!.value
    val h = node.right!!.value
    val s = node.s!!
    val t = node.t!!

    val ctx = ModContext(mod * mod)

    val e = f.sub(g.mult(h)).mod(ctx)
    val (q, r) = s.mult(e).divideMod(h, ctx)
    val gStar = g.add(t.mult(e)).add(q.mult(g)).mod(ctx)
    val hStar = h.add(r).mod(ctx)

    val b = s.mult(gStar).add(t.mult(hStar)).sub(Polynomial.ONE).mod(ctx)
    val (c, d) = s.mult(b).divideMod(hStar, ctx)
    val sStar = s.sub(d).mod(ctx)
    val tStar = t.sub(t.mult(b)).sub(c.mult(gStar)).mod(ctx)

    node.left!!.value = gStar
    node.right!!.value = hStar
    node.s = sStar
    node.t = tStar
    return node
}

fun productAll(polynomials: List<Polynomial>): Polynomial {
    return polynomials.fold(Polynomial.ONE) { acc, p -> acc.mult(p) }
}

fun makeFactrTreeMod(
    f: Polynomial,
    facters: List<Polynomial>,
    ctx: ModContext
): FactorTreeNode {
    if (facters.size == 1) return FactorTreeNode(facters[0])

    val middle = facters.size / 2
    val root = FactorTreeNode(f)
    val leftFacters = facters.subList(0, middle)
    println("leftFacters$leftFacters")
    val rightFacters = facters.subList(middle, facters.size)
    println("rightFacters$rightFacters")

    val leftProduct = productAll(leftFacters).mod(ctx)
    println("leftProduct$leftProduct")
    val rightProduct = productAll(rightFacters).mod(ctx)
    println("rightProduct$rightProduct")


    root.left = makeFactrTreeMod(leftProduct, leftFacters, ctx)
    println("root.left${root.left?.value}")
    root.right = makeFactrTreeMod(rightProduct, rightFacters, ctx)
    println("root.right${root.right?.value}")

    val (s, t, _) = extendedGCDMod(leftProduct, rightProduct, ctx)
    root.s = s
    root.t = t

    return root
}
