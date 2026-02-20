# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Test Commands

```bash
# Run all unit tests (JVM, no device required)
./gradlew test

# Run a single test class
./gradlew test --tests "com.example.factorization.models.PolynomialTests"
./gradlew test --tests "com.example.factorization.models.modContext_basicOperation"

# Build debug APK
./gradlew assembleDebug

# Install on connected device/emulator
./gradlew installDebug
```

Unit tests live under `app/src/test/` and run on the JVM with no Android device needed. Instrumented tests (`app/src/androidTest/`) require a connected device or emulator.

## Architecture

The goal of this app is to factor integer polynomials over Z using modular methods (Berlekamp/Cantor-Zassenhaus + Hensel lifting). The UI layer (`MainActivity`, Jetpack Compose) is currently a stub; the mathematical core is where active development is happening.

### Core Data Structures

**`models/Polynomial.kt`**
- `Polynomial(coeffs: List<BigInteger>)` — coefficients stored with `coefficients[i]` = coefficient of xⁱ (constant term at index 0, leading term at last index). Trailing zeros are stripped on construction.
- Constants: `Polynomial.ZERO`, `Polynomial.ONE`; factory: `Polynomial.monomial(deg)`
- Instance methods: `mult`, `add`, `sub`, `scalarTimes`, `powers`, `derivative`, `evaluateAt`, `content`, `primitivePart`, `deg()`, `isZero()`, `isOne()`
- Extension functions (for modular arithmetic, also in `Polynomial.kt`): `mod(ctx)`, `powMod(exponent, modPoly, ctx)`, `divideMod(divisor, ctx)`
- Free functions: `gcdMod`, `extendedGCDMod`, `makeMonicMod`, `isSquareFree`, `addMod`, `mulMod`, `getMultiplicityMod`, `randomPolynomial`

**`models/ModContext.kt`**
- `ModContext(p: BigInteger)` — encapsulates arithmetic in Z/pZ. Methods: `mod`, `add`, `sub`, `mul`, `pow`, `inv`.
- **Known bug**: `mul` adds instead of multiplies (`mod(a + b)` should be `mod(a * b)`).

**`models/FactorTreeNode.kt`**
- Binary tree node holding `value: Polynomial` and optional `left`, `right` children plus Bézout coefficients `s`, `t` for Hensel lifting.

### Factorization Algorithm Pipeline (`Modular/factorization.kt`)

The modular factorization follows the standard approach:
1. **`isGoodPrime(f, prime)`** — selects a prime p that doesn't divide the leading coefficient and keeps f square-free mod p.
2. **`dDF(f, prime)`** → Distinct-Degree Factorization: returns a list where `result[i]` is the product of all irreducible factors of degree `i+1`.
3. **`equalDegreeFactorization(f, d, ctx)`** → Cantor-Zassenhaus: probabilistically splits a polynomial whose irreducible factors all have degree `d`.
4. **`henselStep(node, mod)`** → lifts a factorization `f ≡ g·h (mod m)` to `mod m²` (quadratic Hensel lifting).
5. **`makeFactrTreeMod` / `liftFactorTree`** → build and lift a multi-factor tree for the full Hensel lifting phase.

### Utilities (`utils/MathUtils.kt`)

`MathUtils` (object) provides: `gcd`, `extendedGcd`, `modInverse`, `isPrime` (Miller-Rabin), `nextPrime`, `findSuitablePrime`, `chineseRemainder`, `modPow`, `sqrt`, `isPerfectSquare`, `legendreSymbol`, `modularSquareRoot` (Tonelli-Shanks), `binomial`, `factorial`.

## Key Conventions

- All polynomial coefficients use `BigInteger` (arbitrary precision, no floating-point).
- Package: `com.example.factorization`; sub-packages `models`, `Modular` (capital M), `utils`, `ui.theme`.
- The README describes an older quadratic-only architecture that no longer reflects the code. The current implementation is building general-degree modular factorization.
- `FactorTreeNode.s` and `FactorTreeNode.t` are nullable (`Polynomial?`) — the root of a single-factor tree has no Bézout coefficients set.
