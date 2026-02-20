package com.example.factorization

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.factorization.models.Polynomial
import com.example.factorization.parser.ParseResult
import com.example.factorization.parser.PolynomialParser
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import java.math.BigInteger

/**
 * Instrumented tests for polynomial factorization
 * These run on an Android device or emulator
 */
@RunWith(AndroidJUnit4::class)
class FactorizationInstrumentedTest {

    @Test
    fun testPolynomialParserBasic() {
        val result = PolynomialParser.parse("x^2 + 5x + 6")
        assertTrue("Should parse x^2 + 5x + 6", result is ParseResult.Success)

        if (result is ParseResult.Success) {
            val poly = result.polynomial
            assertEquals(2, poly.degree)
            assertEquals(BigInteger.valueOf(6), poly.coefficients[0])
            assertEquals(BigInteger.valueOf(5), poly.coefficients[1])
            assertEquals(BigInteger.ONE, poly.coefficients[2])
        }
    }

    @Test
    fun testFactorizeSimpleQuadratic() {
        val result = factorizeExpression("x^2 - 4")
        assertFalse("Should not return error", result.startsWith("Error"))
        assertTrue("Should contain factors", result.contains("(") || result.contains("x"))
    }

    @Test
    fun testFactorizeWithContent() {
        val result = factorizeExpression("2x^2 + 4x + 2")
        assertFalse("Should not return error", result.startsWith("Error"))
    }

    @Test
    fun testInvalidInputHandling() {
        val result = factorizeExpression("xyz")
        assertTrue("Should return error for invalid input",
            result.contains("Error") || result.contains("Parse"))
    }

    @Test
    fun testEmptyInputHandling() {
        val result = factorizeExpression("")
        assertTrue("Should return error for empty input",
            result.contains("Error") || result.contains("empty"))
    }

    @Test
    fun testMultipleVariablesRejection() {
        val result = factorizeExpression("x^2 + y^2")
        assertTrue("Should reject multiple variables",
            result.contains("Error") || result.contains("variable"))
    }

    @Test
    fun testDegreeValidation() {
        // Degree too low
        val result1 = factorizeExpression("2x + 4")
        assertTrue("Should reject degree 1", result1.contains("Error") || result1.contains("degree"))

        // Degree too high
        val result2 = factorizeExpression("x^6 + 1")
        assertTrue("Should reject degree 6", result2.contains("Error") || result2.contains("degree"))
    }

    @Test
    fun testPolynomialArithmetic() {
        val p1 = Polynomial(listOf(BigInteger.ONE, BigInteger.ONE), "x") // x + 1
        val p2 = Polynomial(listOf(BigInteger.TWO, BigInteger.ONE), "x") // x + 2

        // Test multiplication
        val product = p1 * p2
        assertEquals("Product should have degree 2", 2, product.degree)
        assertEquals("Constant term should be 2", BigInteger.TWO, product.coefficients[0])
    }
}
