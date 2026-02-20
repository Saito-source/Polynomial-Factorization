# ファイル責務一覧

このドキュメントは、Factorizationアプリの各ファイルの責務を明記したものです。

## アプリケーション層

### MainActivity.kt
**場所**: `app/src/main/java/com/example/factorization/MainActivity.kt`

**責務**:
- アプリケーションのエントリーポイント
- `ComponentActivity`を継承し、アプリのライフサイクルを管理
- Jetpack ComposeのUIセットアップ（`setContent`）
- `FactorizationScreen` Composableの呼び出し

**主な機能**:
- `onCreate()`: アクティビティ初期化時の処理
- `FactorizationScreen()`: 因数分解のUI画面を表示するComposable関数
  - ユーザー入力フィールド
  - 因数分解ボタン
  - 結果表示カード

**依存関係**:
- `FactorizationLogic.kt`の`factorizeExpression()`関数を呼び出し

---

## ビジネスロジック層

### FactorizationLogic.kt
**場所**: `app/src/main/java/com/example/factorization/FactorizationLogic.kt`

**責務**:
- 因数分解のロジックを実装
- UIから独立した純粋なビジネスロジック
- 数式の解析と因数分解の計算処理

**主な機能**:
- `factorizeExpression(expression: String): String`
  - 入力された数式文字列を受け取る
  - 因数分解を実行
  - 結果を文字列で返す

**依存関係**:
- なし（独立したユーティリティ関数）

---

## UI/テーマ層

### ui/theme/Theme.kt
**場所**: `app/src/main/java/com/example/factorization/ui/theme/Theme.kt`

**責務**:
- アプリ全体のテーマ設定
- ライトモード・ダークモードの切り替え
- Material Design 3のテーマ適用

**主な機能**:
- `FactorizationTheme()`: アプリのテーマを提供するComposable関数

---

### ui/theme/Color.kt
**場所**: `app/src/main/java/com/example/factorization/ui/theme/Color.kt`

**責務**:
- アプリで使用するカラーパレットの定義
- ライトモード・ダークモード用の色設定

---

### ui/theme/Type.kt
**場所**: `app/src/main/java/com/example/factorization/ui/theme/Type.kt`

**責務**:
- アプリで使用するタイポグラフィの定義
- フォントサイズ、フォントファミリー、行間などの設定

---

## アーキテクチャ概要

```
┌─────────────────────────────────────┐
│         MainActivity.kt             │
│    (UI & イベント処理)               │
└───────────┬─────────────────────────┘
            │
            │ 呼び出し
            ↓
┌─────────────────────────────────────┐
│     FactorizationLogic.kt           │
│    (ビジネスロジック)                │
└─────────────────────────────────────┘

┌─────────────────────────────────────┐
│         ui/theme/                   │
│  - Theme.kt (テーマ設定)            │
│  - Color.kt (カラー定義)            │
│  - Type.kt (タイポグラフィ)         │
└─────────────────────────────────────┘
```

## 責務の分離の利点

1. **保守性**: 各ファイルが明確な責務を持つため、変更箇所が特定しやすい
2. **テスト容易性**: `FactorizationLogic.kt`はUIから独立しているため、単体テストが書きやすい
3. **再利用性**: ビジネスロジックを他の画面やアプリでも再利用可能
4. **可読性**: コードの目的が明確で、理解しやすい
