package com.example.factorization.parser

import com.example.factorization.models.Polynomial
import java.math.BigInteger

class parser {
    fun internalize(input: String): Polynomial {
        var polynomial = Polynomial.ZERO
        val cleanedInput = input.replace(" ", "") // Remove spaces
            .replace("−", "-") // Handle full-width minus
            .replace("–", "-") // Handle en-dash
            .replace("＋", "+") // Handle full-width plus
            .replace("ｘ", "x") // Handle full-width x
            .replace("X", "x") // Handle uppercase X

        // Prepend '+' if the first term doesn't have a sign
        val normalizedInput = if (cleanedInput.startsWith("+") || cleanedInput.startsWith("-")) {
            cleanedInput
        } else {
            "+$cleanedInput"
        }

        // Regex to capture terms including their sign.
        // Example: "+2x^3", "-x", "+5", "x3" (caret is optional)
        val termPattern = "([+\\-])(?:(\\d*)x(?:\\^?(\\d+))?|(\\d+))".toRegex()

        termPattern.findAll(normalizedInput).forEach { matchResult ->
            // The matchResult.value will be something like "+2x^3" or "-x" or "+5" or "+x3"
            polynomial = polynomial.add(monomialParser(matchResult.value))
        }
        return polynomial
    }

    fun monomialParser(input: String): Polynomial {
        val cleanedInput = input.replace(" ", "") // Remove spaces
            .replace("−", "-")
            .replace("–", "-")
            .replace("＋", "+")
            .replace("ｘ", "x")
            .replace("X", "x")

        // Regex to parse a single monomial term, including its sign.
        // Group 1: Sign (+ or -) - REQUIRED now due to internalize's normalization
        // Group 2: Optional coefficient (digits) before 'x' (for x-terms)
        // Group 3: Optional exponent (digits) after optional '^' (for x-terms)
        // Group 4: Constant term (digits) if no 'x'
        val regex = "([+\\-])(?:(\\d*)x(?:\\^?(\\d+))?|(\\d+))".toRegex()
        val match = regex.find(cleanedInput)
            ?: throw IllegalArgumentException("Invalid monomial format: $input. Expected format like +2x^3 or -5.")

        val sign = match.groups[1]!!.value
        val effectiveSign = if (sign == "-") BigInteger.ONE.negate() else BigInteger.ONE

        val coefficient: BigInteger
        val degree: Int

        // Check if it's an x-term (group 2 or 3 is present, or it has an 'x' implicitly matched if both groups are empty but it matched the first part of the OR)
        // Wait, if it's "x", group 2 is empty, group 3 is null. Group 4 is null.
        // So we need to check if group 4 is null to know it's an x-term.
        if (match.groups[4] == null) {
            val coeffStr = match.groups[2]?.value
            val expStr = match.groups[3]?.value

            coefficient = when {
                coeffStr.isNullOrEmpty() -> effectiveSign // "x" or "-x" (coefficient is 1 or -1)
                else -> effectiveSign * coeffStr.toBigInteger()
            }
            degree = when {
                expStr.isNullOrEmpty() -> 1 // "x" or "2x" (degree is 1)
                else -> expStr.toInt()
            }
        } else { // It's a constant term (group 4 is present)
            val constCoeffStr = match.groups[4]?.value
                ?: throw IllegalArgumentException("Invalid monomial format: $input. Missing constant value.")
            coefficient = effectiveSign * constCoeffStr.toBigInteger()
            degree = 0
        }

        return Polynomial.monomial(degree).scalarTimes(coefficient)
    }

    fun externalize(f: Polynomial): String {
        val externalizedPolynomial = StringBuilder()
        var firstTerm = true

        if (f.isZero()) {
            return "0"
        }

        // Iterate from highest degree down to 0
        for (i in f.deg() downTo 0) {
            val coefficient = f.coefficients[i]

            // Only append if coefficient is not zero
            if (coefficient != BigInteger.ZERO) {
                if (!firstTerm) {
                    if (coefficient.signum() > 0) {
                        externalizedPolynomial.append(" + ")
                    } else {
                        externalizedPolynomial.append(" - ")
                    }
                } else {
                    if (coefficient.signum() < 0) {
                        externalizedPolynomial.append("-")
                    }
                }

                val absCoefficient = coefficient.abs()

                // Append coefficient if it's not 1 (or -1 handled by sign) for x terms, or if it's a constant
                if (i == 0 || absCoefficient != BigInteger.ONE) {
                    externalizedPolynomial.append(absCoefficient)
                }

                // Append 'x' part
                if (i > 0) {
                    externalizedPolynomial.append("x")
                    if (i > 1) {
                        externalizedPolynomial.append("^$i")
                    }
                }
                firstTerm = false
            }
        }
        return externalizedPolynomial.toString()
    }
}