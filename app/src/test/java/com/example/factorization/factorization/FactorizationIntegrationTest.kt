package com.example.factorization.factorization

import com.example.factorization.models.Polynomial
import org.junit.Assert.*
import org.junit.Test
import java.math.BigInteger

/**
 * 総合的な因数分解テスト。
 * factorizeOverZ の入出力を多様なケースで検証する。
 *
 * 検証方針：
 *  1. 因数の個数（multiplicity を含む）
 *  2. 因数の積が元の多項式の primitive part に一致すること
 *  3. 各因数が reducible でないこと（次数1かつ特定の値を持つ場合は直接比較）
 */
class FactorizationIntegrationTest {

    private fun bi(v: Long) = BigInteger.valueOf(v)
    private fun poly(vararg coeffs: Long) = Polynomial(coeffs.map { bi(it) })

    /**
     * 因数の積が f.primitivePart() と一致するか検証する。
     * factors が空の場合は f が定数多項式であることを検証。
     */
    private fun verifyFactors(f: Polynomial, factors: List<Polynomial>, msg: String = "") {
        if (factors.isEmpty()) {
            assertTrue("$msg: 定数多項式のみ factors が空になるはず", f.deg() <= 0)
            return
        }
        val product = factors.fold(Polynomial.ONE) { acc, p -> acc.mult(p) }.primitivePart()
        assertEquals(
            "$msg: factors の積が元の多項式と一致しない",
            f.primitivePart().coefficients,
            product.coefficients
        )
    }

    // ────────────────────────────────────────────────────────────────────────
    // 1次因数のみに分解されるケース
    // ────────────────────────────────────────────────────────────────────────

    @Test
    fun linear_xMinus3() {
        // x - 3 は既約
        val f = poly(-3, 1)
        val factors = factorizeOverZ(f)
        assertEquals("x-3 は既約", 1, factors.size)
        verifyFactors(f, factors, "x-3")
    }

    @Test
    fun cubic_threeLinearFactors() {
        // x^3 - 6x^2 + 11x - 6 = (x-1)(x-2)(x-3)
        val f = poly(-6, 11, -6, 1)
        val factors = factorizeOverZ(f)
        println("factors$factors")
        assertEquals("(x-1)(x-2)(x-3) で 3 因数", 3, factors.size)
        verifyFactors(f, factors, "x^3-6x^2+11x-6")
    }

    @Test
    fun cubic_threeLinearFactors_withNegative() {
        // x^3 + 2x^2 - x - 2 = (x-1)(x+1)(x+2)
        val f = poly(-2, -1, 2, 1)
        val factors = factorizeOverZ(f)
        assertEquals("(x-1)(x+1)(x+2) で 3 因数", 3, factors.size)
        verifyFactors(f, factors, "x^3+2x^2-x-2")
    }

    @Test
    fun degree4_fourLinearFactors() {
        // x^4 + 2x^3 - 7x^2 - 8x + 12 = (x-1)(x-2)(x+2)(x+3)
        val f = poly(12, -8, -7, 2, 1)
        val factors = factorizeOverZ(f)
        assertEquals("4 つの線形因数", 4, factors.size)
        verifyFactors(f, factors, "x^4+2x^3-7x^2-8x+12")
    }

    // ────────────────────────────────────────────────────────────────────────
    // 線形因数 + 既約2次因数の組み合わせ
    // ────────────────────────────────────────────────────────────────────────

    @Test
    fun cubic_linearPlusIrreducibleQuadratic() {
        // x^3 - 1 = (x-1)(x^2+x+1)
        // x^2+x+1 は判別式 -3 < 0 なので Z 上既約
        val f = poly(-1, 0, 0, 1)
        val factors = factorizeOverZ(f)
        assertEquals("(x-1)(x^2+x+1) で 2 因数", 2, factors.size)
        verifyFactors(f, factors, "x^3-1")
        // 1次因数が必ず含まれることを確認
        assertTrue("1次因数(x-1)が含まれる", factors.any { it.deg() == 1 })
        assertTrue("2次因数が含まれる",      factors.any { it.deg() == 2 })
    }

    @Test
    fun degree5_linearPlusDegree4Cyclotomic() {
        // x^5 - 1 = (x-1)(x^4+x^3+x^2+x+1)
        // x^4+x^3+x^2+x+1 は第5円分多項式で Z 上既約
        val f = poly(-1, 0, 0, 0, 0, 1)
        val factors = factorizeOverZ(f)
        assertEquals("(x-1)(Φ_5) で 2 因数", 2, factors.size)
        verifyFactors(f, factors, "x^5-1")
        assertTrue("1次因数が含まれる",  factors.any { it.deg() == 1 })
        assertTrue("4次因数が含まれる",  factors.any { it.deg() == 4 })
    }

    @Test
    fun degree6_fourFactors() {
        // x^6 - 1 = (x-1)(x+1)(x^2-x+1)(x^2+x+1)
        val f = poly(-1, 0, 0, 0, 0, 0, 1)
        val factors = factorizeOverZ(f)
        assertEquals("4 因数 (1次×2 + 2次×2)", 4, factors.size)
        verifyFactors(f, factors, "x^6-1")
        assertEquals("1次因数が2個", 2, factors.count { it.deg() == 1 })
        assertEquals("2次因数が2個", 2, factors.count { it.deg() == 2 })
    }

    // ────────────────────────────────────────────────────────────────────────
    // 既約2次因数のみ
    // ────────────────────────────────────────────────────────────────────────

    @Test
    fun sophieGermain_x4Plus4() {
        // x^4 + 4 = (x^2+2x+2)(x^2-2x+2)  ← Sophie Germain 恒等式
        // 両因数は判別式 < 0 で Z 上既約
        val f = poly(4, 0, 0, 0, 1)
        val factors = factorizeOverZ(f)
        assertEquals("Sophie Germain: 2 因数", 2, factors.size)
        verifyFactors(f, factors, "x^4+4")
        assertTrue("両方とも2次", factors.all { it.deg() == 2 })
    }

    @Test
    fun x4PlusX2Plus1_twoQuadratics() {
        // x^4 + x^2 + 1 = (x^2+x+1)(x^2-x+1)
        // 両因数とも既約（第6・第3円分多項式）
        val f = poly(1, 0, 1, 0, 1)
        val factors = factorizeOverZ(f)
        assertEquals("2 つの2次因数", 2, factors.size)
        verifyFactors(f, factors, "x^4+x^2+1")
        assertTrue("両方とも2次", factors.all { it.deg() == 2 })
    }

    // ────────────────────────────────────────────────────────────────────────
    // 既約多項式（因数分解されない）
    // ────────────────────────────────────────────────────────────────────────

    @Test
    fun irreducible_x2PlusXPlus1() {
        // x^2 + x + 1 は判別式 -3 < 0 で既約
        val f = poly(1, 1, 1)
        val factors = factorizeOverZ(f)
        assertEquals("x^2+x+1 は既約", 1, factors.size)
        verifyFactors(f, factors, "x^2+x+1")
    }

    @Test
    fun irreducible_x2Plus1() {
        // x^2 + 1 は判別式 -4 < 0 で既約
        val f = poly(1, 0, 1)
        val factors = factorizeOverZ(f)
        assertEquals("x^2+1 は既約", 1, factors.size)
        verifyFactors(f, factors, "x^2+1")
    }

    @Test
    fun irreducible_cubicEisenstein() {
        // x^3 - 2 は Eisenstein (p=2) により Q 上既約
        // modular factors が存在しても整数因数は見つからない
        val f = poly(-2, 0, 0, 1)
        val factors = factorizeOverZ(f)
        assertEquals("x^3-2 は既約", 1, factors.size)
        verifyFactors(f, factors, "x^3-2")
    }

    @Test
    fun irreducible_x4PlusX3PlusX2PlusXPlus1() {
        // x^4+x^3+x^2+x+1 = Φ_5(x) は既約
        val f = poly(1, 1, 1, 1, 1)
        val factors = factorizeOverZ(f)
        assertEquals("Φ_5 は既約", 1, factors.size)
        verifyFactors(f, factors, "Φ_5")
    }

    // ────────────────────────────────────────────────────────────────────────
    // 重複根を持つ多項式（Yun 無平方分解 + multiplicity 展開）
    // ────────────────────────────────────────────────────────────────────────

    @Test
    fun repeatedRoot_squaredLinear() {
        // (x-1)^2 = x^2 - 2x + 1 → 因数 [x-1, x-1]
        val f = poly(1, -2, 1)
        val factors = factorizeOverZ(f)
        assertEquals("(x-1)^2 で 2 因数（重複）", 2, factors.size)
        verifyFactors(f, factors, "(x-1)^2")
    }

    @Test
    fun repeatedRoot_squaredLinearTimesLinear() {
        // (x-1)^2 * (x+2) = x^3 - 3x + 2  → 因数 [x-1, x-1, x+2]
        val f = poly(2, -3, 0, 1)
        val factors = factorizeOverZ(f)
        assertEquals("(x-1)^2*(x+2) で 3 因数", 3, factors.size)
        verifyFactors(f, factors, "(x-1)^2*(x+2)")
    }

    @Test
    fun repeatedRoot_bothSquared() {
        // (x-1)^2*(x+1)^2 = (x^2-1)^2 = x^4 - 2x^2 + 1 → 4 因数
        val f = poly(1, 0, -2, 0, 1)
        val factors = factorizeOverZ(f)
        assertEquals("(x-1)^2*(x+1)^2 で 4 因数", 4, factors.size)
        verifyFactors(f, factors, "(x-1)^2*(x+1)^2")
    }

    @Test
    fun repeatedRoot_cubedLinear() {
        // (x-1)^3 = x^3 - 3x^2 + 3x - 1 → 3 因数
        val f = poly(-1, 3, -3, 1)
        val factors = factorizeOverZ(f)
        assertEquals("(x-1)^3 で 3 因数", 3, factors.size)
        verifyFactors(f, factors, "(x-1)^3")
    }

    // ────────────────────────────────────────────────────────────────────────
    // content（係数の GCD）を持つ多項式
    // ────────────────────────────────────────────────────────────────────────

    @Test
    fun withContent_2times_x2minus1() {
        // 2x^2 - 2 = 2*(x-1)(x+1): content=2 を除去後に (x-1)(x+1) で 2 因数
        val f = poly(-2, 0, 2)
        val factors = factorizeOverZ(f)
        assertEquals("content を除いた後の因数は 2 個", 2, factors.size)
        verifyFactors(f, factors, "2(x^2-1)")
    }

    @Test
    fun withContent_6times_quadratic() {
        // 6x^2 - 6 = 6*(x-1)(x+1): content=6 を除去後に (x-1)(x+1)
        val f = poly(-6, 0, 6)
        val factors = factorizeOverZ(f)
        assertEquals("2 因数", 2, factors.size)
        verifyFactors(f, factors, "6(x^2-1)")
    }

    // ────────────────────────────────────────────────────────────────────────
    // 大きい係数を持つ多項式
    // ────────────────────────────────────────────────────────────────────────

    @Test
    fun largeCoefficients_x2minus100() {
        // x^2 - 100 = (x-10)(x+10)
        val f = poly(-100, 0, 1)
        val factors = factorizeOverZ(f)
        assertEquals("(x-10)(x+10) で 2 因数", 2, factors.size)
        verifyFactors(f, factors, "x^2-100")
    }

    @Test
    fun largeCoefficients_specificValues() {
        // x^2 - 5x + 6 = (x-2)(x-3): 因数の値を直接確認
        val f = poly(6, -5, 1)
        val factors = factorizeOverZ(f)
        assertEquals(2, factors.size)
        verifyFactors(f, factors, "x^2-5x+6")
        // ソートして比較（順番は実装依存）
        val sorted = factors.sortedBy { it.coefficients[0] }
        assertEquals("定数項 -3 の因数", bi(-3), sorted[0].coefficients[0])
        assertEquals("定数項 -2 の因数", bi(-2), sorted[1].coefficients[0])
    }

    // ────────────────────────────────────────────────────────────────────────
    // 特殊ケース（定数・ゼロ）
    // ────────────────────────────────────────────────────────────────────────

    @Test
    fun constant_returnsEmpty() {
        val f = poly(42)
        val factors = factorizeOverZ(f)
        assertEquals("定数多項式: 因数なし", 0, factors.size)
    }

    @Test
    fun zero_returnsZero() {
        val f = Polynomial.ZERO
        val factors = factorizeOverZ(f)
        assertEquals("零多項式: [0] を返す", listOf(Polynomial.ZERO.coefficients), factors.map { it.coefficients })
    }

    // ────────────────────────────────────────────────────────────────────────
    // 符号が負の先頭係数
    // ────────────────────────────────────────────────────────────────────────

    @Test
    fun negativeLeadingCoeff_normalizes() {
        // -(x-1)(x+1) = -x^2 + 1: 先頭係数が負でも (x-1)(x+1) で 2 因数
        val f = poly(1, 0, -1)
        val factors = factorizeOverZ(f)
        assertEquals("先頭係数が負でも 2 因数", 2, factors.size)
        verifyFactors(f, factors, "-x^2+1")
    }
}
