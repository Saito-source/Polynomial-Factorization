# 整数多項式因数分解アルゴリズム — バグ調査レポート

## 概要

Berlekamp/Cantor-Zassenhaus + Hensel lifting による整数多項式因数分解の実装において、
70テスト中19件が失敗していた。原因は独立した6つのバグの連鎖であった。

---

## バグ一覧

### Bug 1: クラス定義の誤り（コンパイルエラーの起点）

**ファイル**: `models/FactorTreeNode.kt`

| | 内容 |
|---|---|
| **症状** | コンパイルエラー38件。後続ファイルのインポートが全て失敗 |
| **原因** | クラス名が `factorTreeNode`（小文字）、フィールド型が `Polynomial?` でなく `Polynomial`（nullableでない） |
| **影響** | Modular/ 以下のファイルが全滅し、算術演算が不可能に |

```kotlin
// 間違い
class factorTreeNode(var value: Polynomial, var left: Polynomial, var s: Polynomial)

// 正しい
class FactorTreeNode(
    var value: Polynomial,
    var left: FactorTreeNode? = null,
    var s: Polynomial? = null
)
```

---

### Bug 2: Henselツリーのトラバーサル順序が逆（主要バグ）

**ファイル**: `factorization/HenselLifter.kt`

| | 内容 |
|---|---|
| **症状** | 3因数以上の多項式でリーフが degree-12 などのゴミ多項式になる |
| **原因** | `applyOneHenselPass` が post-order（子→親）で処理していた |
| **影響** | 3・4因数の全テストが失敗 |

**なぜ順序が重要か**:

Henselツリーの各ノードは `f = g * h` という分解を持つ。
`henselStep(root)` は `root.right.value` を正しくリフトした値 `hStar` に更新する。
右の子ノードはその `hStar` を自分の `f` として使う必要がある。

```
ツリー:     root (f = x³-6x²+11x-6)
           /                      \
       左(x-1)               右(x²-5x+6)
                             /          \
                          (x-2)        (x-3)
```

- **post-order（旧）**: 右子を処理 → 親を処理
  → 右子が古い `f = x²+x`（mod p の初期値）を参照してリフト → ゴミ

- **pre-order（新）**: 親を処理 → 右子を処理
  → 右子が更新後の `f = x²-5x+6` を参照してリフト → 正しい

```kotlin
// 間違い: post-order
applyOneHenselPass(root.left, currentMod)
applyOneHenselPass(root.right, currentMod)
henselStep(root, currentMod)

// 正しい: pre-order
henselStep(root, currentMod)           // 先に親を処理して left/right の値を更新
applyOneHenselPass(root.left, currentMod)
applyOneHenselPass(root.right, currentMod)
```

---

### Bug 3: Bezout係数更新式の符号誤り

**ファイル**: `Modular/factorization.kt` — `henselStep` 関数

| | 内容 |
|---|---|
| **症状** | 2回目以降のHenselリフトでリーフが誤った値に収束 |
| **原因** | `tStar` の計算式で `+c*g*` が `−c*g*` であるべき |
| **影響** | 2回以上のリフトが必要な多項式（大きい係数など）が失敗 |

**数学的導出**:

`s·g* + t·h* = 1 + b` （b は mod m でゼロ）とする。
`s·b = c·h* + d`（多項式除算）として：

```
s* = s − d
t* = t − t·b − c·g*    ← マイナス
```

**数値検証**（`x²-1`, prime=3, `s=1, t=2`, `b=3x`）:

```
s·b = 3x,  3x ÷ (x+1) → c=3, d=−3≡6 (mod 9)

正しい: t* = 2 − 6x − 3(x−1) = 5
       検証: 4(x−1) + 5(x+1) = 9x+1 ≡ 1 (mod 9)  ✓

間違い: t* = 2 − 6x + 3(x−1) = 8+6x
       検証: 4(x−1) + (8+6x)(x+1) = 6x²+4       ✗
```

```kotlin
// 間違い
val tStar = t.sub(t.mult(b)).add(c.mult(gStar))

// 正しい
val tStar = t.sub(t.mult(b)).sub(c.mult(gStar))
```

---

### Bug 4: LLL因数回復が線形因数を取り逃がす

**ファイル**: `factorization/FactorRecovery.kt` — `recoverByLLL` 関数

| | 内容 |
|---|---|
| **症状** | modular因数分解は正しく2個返るのに、整数因数は1個しか返らない |
| **原因** | `buildLLLattice` が `j ≤ d` のとき `emptyList` を返す。線形因数（d=1, j=1）は必ずこの条件を踏む |
| **影響** | ループが何もせず、元の多項式全体を1因数として返す |

```kotlin
// buildLLLattice の入口条件
if (j <= d || d < 0) return emptyList()
// 線形因数: d=1, j の範囲も1のみ → 常に emptyList
```

**修正**: 指数時間だが実用上十分な `recoverByTrialCombination`（古典的Zassenhaus部分集合探索）に切り替え。

---

### Bug 5: 因数分解の再試行で同じ素数を使い続ける

**ファイル**: `factorization/IntegerFactorization.kt` — `factorizeSquarefree` 関数

| | 内容 |
|---|---|
| **症状** | 因数回復失敗後、50回リトライしても全て同じ結果 |
| **原因** | ループの中で毎回 `findGoodPrime(f)` を呼んでいた。同関数は常に3から探索を始めるため同じ素数を返す |
| **影響** | 回復不能な失敗が50回繰り返され、最終的に「既約」と誤判定 |

```kotlin
// 間違い: 毎回同じ素数
repeat(50) {
    val prime = findGoodPrime(f)  // 常に同じ値（例: 3）が返る
}

// 正しい: 失敗したら次の素数へ進む
var prime = findGoodPrime(f)
repeat(50) {
    // ...（失敗したら）
    prime = MathUtils.nextPrime(prime)
    while (!isGoodPrime(f, prime)) prime = MathUtils.nextPrime(prime)
}
```

---

### Bug 6: 先頭係数が負のとき積が一致しない

**ファイル**: `factorization/IntegerFactorization.kt` — `factorizeOverZ` 関数

| | 内容 |
|---|---|
| **症状** | `-x²+1` を分解すると因数数は正しく2個だが `verifyFactors` が失敗 |
| **原因** | Henselリフトのために内部で符号正規化（正の先頭係数に統一）するが、返す因数はその正規化版のまま |
| **影響** | `factors の積 = x²-1` vs `f.primitivePart() = -x²+1` で不一致 |

```kotlin
// 修正: 符号を反転していた場合、最初の因数の符号を戻す
val needsSignFlip = f.coefficients.last() < BigInteger.ZERO
// ...分解を実行...
return if (needsSignFlip) applySignFlip(result) else result
// applySignFlip: result[0] *= -1 → 積が元の f.primitivePart() に一致
```

---

## バグ間の依存関係

```
Bug 1 (FactorTreeNode名誤り)
  └─→ コンパイルエラー → Bug 2, 3 が潜伏したまま顕在化せず

Bug 2 (post-order)
  └─→ 3因数以上でリーフがゴミ → 因数回復が意味をなさない

Bug 3 (tStar符号)
  └─→ 2回目以降のリフトで誤収束 → 特に大係数多項式で失敗

Bug 4 (LLL線形因数見逃し)
  └─→ Bug 2, 3 を直しても最終段階で1個しか返らない

Bug 5 (同じprime再試行)
  └─→ Bug 4 を直しても因数回復失敗時に回復できない

Bug 6 (符号不一致)
  └─→ 正しく因数分解できているのに検証が失敗
```

---

## 修正後の結果

| | 修正前 | 修正後 |
|---|---|---|
| テスト総数 | 70 | 70 |
| 成功 | 51 | **70** |
| 失敗 | 19 | **0** |

---

## 学んだこと

1. **数値アルゴリズムのバグは症状が遠い**: tStar の符号ミスは1ステップ後は問題ないが、2ステップ目で突然破綻する
2. **トラバーサル順序は状態依存の処理で重要**: ツリーの更新順序が結果の正確性に直結した
3. **アルゴリズムの数学的導出を追う**: 公式の符号ミスは「動いているように見えて実は誤っている」パターンの典型
4. **単純な実装（TrialCombination）が堅牢**: LLL は理論上高速だが実装バグが隠れやすい。段階的に実装するべきだった
