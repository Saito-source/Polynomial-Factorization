package com.example.factorization.models

class FactorTreeNode(
    var value: Polynomial,
    var left: FactorTreeNode? = null,
    var right: FactorTreeNode? = null,
    var s: Polynomial? = null,
    var t: Polynomial? = null
)

fun printFactorTreeNode(root: FactorTreeNode?) {
    if (root == null) return
    println(root.value)
    printFactorTreeNode(root.left)
    printFactorTreeNode(root.right)
}
