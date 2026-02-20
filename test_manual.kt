import com.example.factorization.*
import com.example.factorization.parser.*
import com.example.factorization.models.*
import java.math.BigInteger

fun main() {
    println("=== Manual Test Suite ===\n")

    // Test 1: Parser
    println("Test 1: Parse x^2 + 5x + 6")
    val result1 = PolynomialParser.parse("x^2 + 5x + 6")
    when (result1) {
        is ParseResult.Success -> {
            val p = result1.polynomial
            println("✓ Success: degree=${p.degree}, coeffs=${p.coefficients}")
        }
        is ParseResult.Error -> println("✗ Error: ${result1.message}")
    }
    println()

    // Test 2: Factorization - simple
    println("Test 2: Factorize x^2 - 4")
    val result2 = factorizeExpression("x^2 - 4")
    println("Result: $result2")
    println()

    // Test 3: Factorization - with content
    println("Test 3: Factorize 2x^2 + 4x + 2")
    val result3 = factorizeExpression("2x^2 + 4x + 2")
    println("Result: $result3")
    println()

    // Test 4: Irreducible
    println("Test 4: Factorize x^2 + x + 1 (should be irreducible)")
    val result4 = factorizeExpression("x^2 + x + 1")
    println("Result: $result4")
    println()

    // Test 5: Invalid input
    println("Test 5: Invalid input")
    val result5 = factorizeExpression("xyz")
    println("Result: $result5")
    println()

    println("=== Tests Complete ===")
}
