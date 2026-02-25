# Polynomial Factorization

An Android app that factors integer polynomials over **Z** using modular methods.

## Algorithm Overview

The factorization pipeline follows the standard approach for integer polynomials:

1. **Content extraction** — pull out the integer GCD of all coefficients
2. **Good prime selection** — find a prime `p` that doesn't divide the leading coefficient and keeps the polynomial square-free mod `p`
3. **Distinct-Degree Factorization (DDF)** — group irreducible factors by degree mod `p`
4. **Cantor-Zassenhaus** — probabilistically split equal-degree factors
5. **Hensel Lifting** — lift the modular factorization to one over the integers

## Project Structure

```
app/src/main/java/com/example/factorization/
├── MainActivity.kt              # UI (Jetpack Compose, stub)
├── models/
│   ├── Polynomial.kt            # Core polynomial data structure + modular extensions
│   ├── ModContext.kt            # Arithmetic in Z/pZ
│   └── FactorTreeNode.kt        # Binary tree for Hensel lifting
├── Modular/
│   └── factorization.kt         # DDF, Cantor-Zassenhaus, Hensel step
└── utils/
    └── MathUtils.kt             # GCD, Miller-Rabin primality, Tonelli-Shanks, etc.
```

## Build & Test

```bash
# Run unit tests (JVM, no device required)
./gradlew test

# Run a specific test class
./gradlew test --tests "com.example.factorization.models.PolynomialTests"

# Build debug APK
./gradlew assembleDebug

# Install on connected device/emulator
./gradlew installDebug
```

Unit tests live under `app/src/test/` and run on the JVM without a device.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose
- **Arithmetic**: `BigInteger` (arbitrary precision, no rounding errors)
- **Min SDK**: Android 7.0 (API 24)
- **Target SDK**: Android 15 (API 36)

## License

This project is for educational purposes.
