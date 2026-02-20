# Kotlin Polynomial Factorization Implementation Plan

## Goal

Implement integer polynomial factorization in **Kotlin** using: -
Modular factorization over finite fields - Hensel lifting (lifting
factors mod p to mod p\^k) - LLL lattice reduction (shortest vector
reconstruction)

This corresponds to a simplified **Berlekamp--Zassenhaus + LLL
recombination pipeline**.

------------------------------------------------------------------------

# Part I --- Detailed Step-by-Step Implementation (≈ 1 hour per step)

## Step 0 --- Project Setup

-   Kotlin JVM + Gradle
-   JUnit/Kotest
-   Use `java.math.BigInteger`

------------------------------------------------------------------------

## Step 1 --- Polynomial Class (ℤ\[x\])

Create:

    data class Polynomial(val coeffs: List<BigInteger>)

Implement: - normalize - degree - add, subtract - scalar multiply -
naive multiply - evaluate

------------------------------------------------------------------------

## Step 2 --- Modular Arithmetic

Create `ModContext(p)`: - normalize - add/sub/mul - inverse (extended
Euclid) - pow (fast exponentiation)

Add polynomial arithmetic in (ℤ/pℤ)\[x\].

------------------------------------------------------------------------

## Step 3 --- Squarefree Decomposition

-   derivative f′(x)
-   gcd(f, f′)
-   remove repeated factors

------------------------------------------------------------------------

## Step 4 --- Polynomial GCD in Fp\[x\]

Implement Euclidean algorithm with polynomial division.

------------------------------------------------------------------------

## Step 5 --- Modular Factorization (Cantor--Zassenhaus)

-   monic & squarefree f
-   random splitting
-   recursive gcd splits

------------------------------------------------------------------------

## Step 6 --- Choosing Good Primes

Pick p such that: - p ∤ leading coefficient - degree preserved -
gcd(f,f′)=1 mod p

------------------------------------------------------------------------

## Step 7 --- Linear Hensel Lifting

Lift:

f ≡ g·h (mod p) → f ≡ G·H (mod p²)

Compute Bézout coefficients.

------------------------------------------------------------------------

## Step 8 --- Faster (Quadratic) Hensel Lifting

Lift p\^k → p\^(2k).

------------------------------------------------------------------------

## Step 9 --- Multi-factor Hensel Lifting

Lift all modular factors simultaneously.

------------------------------------------------------------------------

## Step 10 --- Coefficient Bound

Compute Mignotte/Cauchy bound B. Choose k such that:

p\^k \> 2B

------------------------------------------------------------------------

## Step 11 --- Lattice Construction

Construct lattice matrix:

| p\^k 0 0 ... \|
| 0 p\^k 0 ... \|
| ... \|
| g0 g1 g2... \|

Short vectors correspond to integer factors.

------------------------------------------------------------------------

## Step 12 --- Gram--Schmidt

Orthogonalization routine.

------------------------------------------------------------------------

## Step 13 --- LLL Reduction

Implement: - size reduction - Lovász condition - vector swapping

------------------------------------------------------------------------

## Step 14 --- Recover Integer Factor

Shortest vector → polynomial → exact division.

------------------------------------------------------------------------

## Step 15 --- Retry Strategy

-   different primes
-   larger k
-   combine primes via CRT

------------------------------------------------------------------------

## Step 16 --- Optimization

-   faster multiplication
-   tuning LLL δ
-   performance improvements

------------------------------------------------------------------------

## Step 17 --- Test Suite

Test: - reducible - irreducible - repeated factors

------------------------------------------------------------------------

## Step 18 --- Public API

    factorPolynomial(f: Polynomial): List<Polynomial>

------------------------------------------------------------------------

# Part II --- 1-Week Implementation Schedule

Assumption: 4--6 hours/day of focused work.

------------------------------------------------------------------------

## Day 1 --- Polynomial Infrastructure

-   Project setup
-   Polynomial arithmetic
-   Derivative
-   Primitive part
-   Tests

**Outcome:** Reliable ℤ\[x\] arithmetic.

------------------------------------------------------------------------

## Day 2 --- Modular Arithmetic & GCD

-   Modular arithmetic wrapper
-   Polynomial division mod p
-   gcd in Fp\[x\]
-   Squarefree test

**Outcome:** Euclidean algorithm in Fp\[x\].

------------------------------------------------------------------------

## Day 3 --- Factorization mod p

-   Good prime selection
-   Frobenius map
-   Distinct degree factorization
-   Cantor--Zassenhaus splitting

**Outcome:** Factorization in Fp\[x\].

------------------------------------------------------------------------

## Day 4 --- Hensel Lifting

-   Bézout coefficients
-   Linear Hensel lift
-   Iterative lifting
-   Multi-factor lifting

**Outcome:** Factors lifted to mod p\^k.

------------------------------------------------------------------------

## Day 5 --- Bounds & Lattice

-   Mignotte bound
-   Choose k
-   Construct reconstruction lattice

**Outcome:** Integer reconstruction problem prepared.

------------------------------------------------------------------------

## Day 6 --- LLL Shortest Vector

-   Gram--Schmidt
-   Size reduction
-   Lovász condition
-   Recover factor

**Outcome:** True integer factor recovered.

------------------------------------------------------------------------

## Day 7 --- Final Pipeline

-   Retry strategies
-   Combine primes (CRT)
-   Full function

```{=html}
<!-- -->
```
    factorZ(f: Polynomial)

-   Testing & debugging

**Outcome:** Working integer polynomial factorization program.

------------------------------------------------------------------------

# Final Result

You will have implemented a simplified version of:

**Berlekamp--Zassenhaus integer polynomial factorization with LLL
recombination**

(the conceptual core used in computer algebra systems).
