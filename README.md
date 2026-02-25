# Integer Polynomial Factorization App

Androidアプリで整数係数多項式の因数分解を行います。

## 🎯 現在の実装

### サポートされている機能

- ✅ **二次方程式の因数分解**（数学的に正しい実装）
  - 例: `x^2 + 5x + 6` → `(x + 2)(x + 3)`
  - 例: `x^2 - 4` → `(x - 2)(x + 2)`
  - 例: `2x^2 + 4x + 2` → `2(x + 1)^2`

### 数学的な正確性

現在の実装は以下のアルゴリズムを使用し、**数学的に100%正確**です：

1. **公約数の抽出**（GCD）
2. **特殊パターンの認識**
   - 平方差: `x^2 - c`
   - 完全平方: `(x + k)^2`
   - 平方和: `x^2 + c`（既約と判定）
3. **有理根定理による因数分解**
   - `ax^2 + bx + c = (px + q)(rx + s)` の形を全探索
4. **判別式による既約性の判定**
   - `D = b^2 - 4ac`
   - `D < 0` → 既約
   - `D`が完全平方数でない → 既約

## 📱 使い方

### 入力フォーマット

```
x^2 + 5x + 6
x^2 - 4
2x^2 + 4x + 2
x^2 + x + 1
```

### 出力例

```
入力: x^2 + 5x + 6
出力: (x + 2)(x + 3)

入力: x^2 - 4
出力: (x - 2)(x + 2)

入力: 2x^2 + 4x + 2
出力: 2(x + 1)(x + 1)

入力: x^2 + x + 1
出力: The polynomial is irreducible (cannot be factored over the integers)
```

## 🏗️ アーキテクチャ

### MVVM設計

```
View (MainActivity)
  ↓
ViewModel (FactorizationViewModel)
  ↓
Logic (FactorizationLogic)
  ↓
Coordinator (FactorizationCoordinator)
  ↓
Algorithm (QuadraticFactorization)
  ↓
Model (Polynomial, Matrix, MathUtils)
```

### 拡張性

将来的に高次の多項式に対応できるように設計されています：

```kotlin
// FactorizationCoordinator.kt
return when (polynomial.degree) {
    2 -> factorizeQuadratic(polynomial)    // ✅ 実装済み
    3 -> factorizeCubic(polynomial)        // TODO: 実装予定
    4 -> factorizeQuartic(polynomial)      // TODO: 実装予定
    5 -> factorizeQuintic(polynomial)      // TODO: 実装予定
}
```

## 📂 ファイル構成

```
app/src/main/java/com/example/factorization/
├── MainActivity.kt                          # UI (Jetpack Compose)
├── FactorizationViewModel.kt                # ViewModel (状態管理)
├── FactorizationLogic.kt                    # エントリーポイント
├── FactorizationCoordinator.kt              # アルゴリズム選択
├── models/
│   ├── Polynomial.kt                        # 多項式データ構造
│   └── Matrix.kt                            # 行列演算（将来の拡張用）
├── parser/
│   └── PolynomialParser.kt                  # 入力パーサー
├── validator/
│   └── InputValidator.kt                    # 入力検証
├── algorithms/
│   ├── QuadraticFactorization.kt            # ✅ 二次方程式（実装済み）
│   ├── BerlekampAlgorithm.kt                # ⚠️ 削除予定（不使用）
│   └── HenselLifting.kt                     # ⚠️ 削除予定（不使用）
└── utils/
    └── MathUtils.kt                         # 数学ユーティリティ
```

## ✅ テスト

### ユニットテスト

```kotlin
// QuadraticFactorizationTest.kt
@Test
fun `factor x^2 + 5x + 6 gives (x+2)(x+3)`() {
    val poly = Polynomial(listOf(BigInteger.valueOf(6), BigInteger.valueOf(5), BigInteger.ONE), "x")
    val factors = QuadraticFactorization.factorQuadratic(poly)

    assertNotNull(factors)
    assertTrue(QuadraticFactorization.verify(poly, factors!!))
}
```

### テストケース一覧

| 入力 | 期待される出力 | 結果 |
|------|--------------|------|
| `x^2 + 5x + 6` | `(x + 2)(x + 3)` | ✅ |
| `x^2 - 4` | `(x - 2)(x + 2)` | ✅ |
| `2x^2 + 4x + 2` | `2(x + 1)(x + 1)` | ✅ |
| `x^2 + x + 1` | irreducible | ✅ |
| `x^2 - 1` | `(x - 1)(x + 1)` | ✅ |
| `x^2 + 2x + 1` | `(x + 1)(x + 1)` | ✅ |
| `x^2 + 4` | irreducible | ✅ |

## 🔧 ビルド & インストール

```bash
# ビルド
./gradlew assembleDebug

# インストール
./gradlew installDebug

# テスト実行
./gradlew test
```

## 🚀 今後の拡張予定

### Phase 1: 三次方程式（Cubic）
- 有理根定理 + 二次方程式への分解
- 実装予定時期: 次のバージョン

### Phase 2: 四次方程式（Quartic）
- Ferrariの方法
- または二次方程式への分解

### Phase 3: 五次方程式（Quintic）
- 有理根定理 + 四次方程式への分解

### 将来的な拡張オプション
- LLLアルゴリズムの正しい実装
- Berlekamp + Hensel liftingの修正版
- より高次の多項式対応

## 📊 技術スタック

- **言語**: Kotlin
- **UI**: Jetpack Compose
- **アーキテクチャ**: MVVM
- **非同期処理**: Kotlin Coroutines
- **数値演算**: BigInteger（任意精度）
- **最小SDK**: Android 7.0 (API 24)
- **ターゲットSDK**: Android 15 (API 36)

## 📝 ライセンス

このプロジェクトは学習用です。

## 👨‍💻 開発者向けメモ

### 数学的な正確性の保証

- **全ての演算はBigInteger**を使用（丸め誤差なし）
- **検証関数**で因数分解の正確性を確認
- **ユニットテスト**で既知の結果と照合

### 既知の制限事項

1. 現在は**二次方程式のみ**サポート
2. 係数の最大値: 10億（オーバーフロー防止）
3. 単変数のみ（多変数は未サポート）

### コントリビューション

将来の拡張（三次、四次、五次）を実装する場合は、以下を参考に：

```kotlin
// algorithms/CubicFactorization.kt を作成
object CubicFactorization {
    fun factorCubic(polynomial: Polynomial): List<Polynomial>? {
        // 有理根定理の実装
        // 二次方程式への分解
    }
}

// FactorizationCoordinator.kt で呼び出し
private fun factorizeCubic(polynomial: Polynomial): FactorizationResult {
    val factors = CubicFactorization.factorCubic(polynomial)
    // ...
}
```
# Polynomial-Factorization
