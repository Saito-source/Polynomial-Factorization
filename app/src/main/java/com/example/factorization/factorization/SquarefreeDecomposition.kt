package com.example.factorization.factorization

import com.example.factorization.models.Polynomial
import com.example.factorization.utils.exactDivideZ
import com.example.factorization.utils.pseudoGcdZ
import java.math.BigInteger

/**
 * Yun's algorithm for squarefree decomposition over Z.
 * Returns a list of (factor, multiplicity) pairs for the squarefree parts of f,
 * in order from multiplicity 1 upward. Constant factors are omitted.
 */
fun squarefreeDecomposition(f: Polynomial): List<Pair<Polynomial, Int>> {
    val primitive = f.primitivePart()
    val derivative = primitive.derivative()

    if (derivative.isZero()) {
        // f is a perfect power (constant derivative only possible if all exponents divisible by char=0 for const poly)
        // In Z[x] with char 0, f' = 0 implies f is constant
        return emptyList()
    }

    val a0 = pseudoGcdZ(primitive, derivative)
    var b = exactDivideZ(primitive, a0)
    var c = exactDivideZ(derivative, a0)

    val result = mutableListOf<Pair<Polynomial, Int>>()
    var i = 1

    while (!b.isConstant()) {
        val d = c.sub(b.derivative())
        val ai = pseudoGcdZ(b, d)
        b = exactDivideZ(b, ai)
        c = exactDivideZ(d, ai)
        if (!ai.isConstant()) {
            result.add(Pair(ai.primitivePart(), i))
        }
        i++
    }

    return result
}

/**
 * Returns true if this polynomial is a non-zero constant (degree 0).
 */
fun Polynomial.isConstant(): Boolean = deg() <= 0
