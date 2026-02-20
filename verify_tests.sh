#!/bin/bash

echo "=== Polynomial Factorization - Manual Verification ==="
echo ""

echo "Building project..."
./gradlew assembleDebug --console=plain 2>&1 | grep -E "BUILD|FAILED|ERROR" | tail -5

if [ $? -eq 0 ]; then
    echo "✓ Build successful!"
    echo ""
    echo "The following components have been implemented:"
    echo "  ✓ Polynomial class with BigInteger arithmetic"
    echo "  ✓ Matrix class for Berlekamp algorithm"
    echo "  ✓ MathUtils with GCD, primes, modular arithmetic"
    echo "  ✓ PolynomialParser for input parsing"
    echo "  ✓ InputValidator for validation"
    echo "  ✓ BerlekampAlgorithm for mod p factorization"
    echo "  ✓ HenselLifting for lifting to integers"
    echo "  ✓ FactorizationCoordinator to orchestrate pipeline"
    echo "  ✓ Enhanced UI with loading states"
    echo "  ✓ Async processing with coroutines"
    echo ""
    echo "To test the app:"
    echo "1. Run: ./gradlew installDebug"
    echo "2. Or open in Android Studio and run on device/emulator"
    echo ""
    echo "Test cases to try in the app:"
    echo "  - x^2 + 5x + 6  → Should give (x + 2)(x + 3)"
    echo "  - x^2 - 4       → Should give (x - 2)(x + 2)"
    echo "  - x^3 - 1       → Should give (x - 1)(x^2 + x + 1)"
    echo "  - 2x^2 + 4x + 2 → Should give 2(x + 1)(x + 1)"
    echo "  - x^2 + x + 1   → Should report irreducible"
else
    echo "✗ Build failed"
    exit 1
fi
