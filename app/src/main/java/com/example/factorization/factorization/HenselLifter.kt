package com.example.factorization.factorization

import com.example.factorization.models.FactorTreeNode
import com.example.factorization.models.ModContext
import com.example.factorization.models.Polynomial
import com.example.factorization.models.mod
import com.example.factorization.models.printFactorTreeNode
import java.math.BigInteger

/**
 * Applies one top-down Hensel pass to the tree, using [currentMod] as the current modulus.
 * After this call the tree's factorization is valid mod currentMod^2.
 * Applies henselStep at the current node first (pre-order), then recurses into children.
 * Pre-order is required so that children receive the updated parent values before their own lift.
 */
fun applyOneHenselPass(root: FactorTreeNode?, currentMod: BigInteger) {
    if (root == null) return
    if (root.left == null && root.right == null) return  // leaf: nothing to lift

    henselStep(root, currentMod)          // update left.value and right.value first
    applyOneHenselPass(root.left, currentMod)   // then recurse with updated values
    applyOneHenselPass(root.right, currentMod)
}

/**
 * Repeatedly applies [applyOneHenselPass], doubling the modulus each time,
 * until the modulus exceeds [targetModulus].
 * Returns the final modulus achieved (which is >= targetModulus).
 */
fun liftToRequiredModulus(
    root: FactorTreeNode,
    prime: BigInteger,
    targetModulus: BigInteger
): BigInteger {
    var currentMod = prime
    while (currentMod <= targetModulus) {
        applyOneHenselPass(root, currentMod)
        currentMod = currentMod * currentMod  // henselStep lifts from m to m^2
    }
    return currentMod
}

/**
 * Builds a Hensel lifting tree for [f] from the given [modularFactors] mod [prime],
 * then lifts until the modulus exceeds [targetModulus].
 * Returns (tree, finalModulus).
 */
fun henselLiftFactors(
    f: Polynomial,
    modularFactors: List<Polynomial>,
    prime: BigInteger,
    targetModulus: BigInteger
): Pair<FactorTreeNode, BigInteger> {
    val ctx = ModContext(prime)
    val tree = makeFactrTreeMod(f.mod(ctx), modularFactors, ctx)
    println("printFactorTreeNode:start")
    printFactorTreeNode(tree)
    println("printFactorTreeNode:end")

    // Root must hold the original integer polynomial f so henselStep computes
    // e = f - g*h correctly over Z (not just mod p).
    tree.value = f
    val finalMod = liftToRequiredModulus(tree, prime, targetModulus)
    return Pair(tree, finalMod)
}

/**
 * Collects all leaf polynomial values from the factor tree.
 * A leaf is a node with no children.
 */
fun extractLeaves(root: FactorTreeNode): List<Polynomial> {
    if (root.left == null && root.right == null) return listOf(root.value)
    val result = mutableListOf<Polynomial>()
    root.left?.let { result.addAll(extractLeaves(it)) }
    root.right?.let { result.addAll(extractLeaves(it)) }
    return result
}
