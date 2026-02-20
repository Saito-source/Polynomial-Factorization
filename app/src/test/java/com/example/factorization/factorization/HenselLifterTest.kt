package com.example.factorization.factorization

import com.example.factorization.models.FactorTreeNode
import com.example.factorization.models.Polynomial
import org.junit.Assert.*
import org.junit.Test
import java.math.BigInteger

class HenselLifterTest {

    private fun bi(v: Long) = BigInteger.valueOf(v)
    private fun poly(vararg coeffs: Long) = Polynomial(coeffs.map { bi(it) })

    @Test
    fun extractLeaves_singleNode() {
        val node = FactorTreeNode(poly(1, 1))
        val leaves = extractLeaves(node)
        assertEquals(1, leaves.size)
        assertEquals(poly(1, 1).coefficients, leaves[0].coefficients)
    }

    @Test
    fun extractLeaves_twoLeaves() {
        val root = FactorTreeNode(poly(-1, 0, 1))
        root.left = FactorTreeNode(poly(-1, 1))
        root.right = FactorTreeNode(poly(1, 1))
        val leaves = extractLeaves(root)
        assertEquals(2, leaves.size)
    }

    @Test
    fun extractLeaves_threeLeaves() {
        // Build a tree with 3 leaves
        val root = FactorTreeNode(poly(0, -1, 0, 1))
        root.left = FactorTreeNode(poly(-1, 1))
        val rightNode = FactorTreeNode(poly(0, 1, 1))  // x^2 + x
        rightNode.left = FactorTreeNode(poly(0, 1))    // x
        rightNode.right = FactorTreeNode(poly(1, 1))   // x+1
        root.right = rightNode
        val leaves = extractLeaves(root)
        assertEquals(3, leaves.size)
    }

    @Test
    fun henselLiftFactors_x2minus1() {
        // f = x^2 - 1 = (x-1)(x+1)
        // mod 5: (x-1)(x+1) mod 5 are both good
        val f = poly(-1, 0, 1)
        val prime = bi(5)
        val modFactors = factorizeModP(f, prime)
        assertTrue("Should find 2 factors mod 5", modFactors.size == 2)

        val targetMod = liftThreshold(f)
        val (tree, finalMod) = henselLiftFactors(f, modFactors, prime, targetMod)
        assertTrue("Final modulus should exceed threshold", finalMod > targetMod)

        val leaves = extractLeaves(tree)
        assertEquals(2, leaves.size)
    }
}
