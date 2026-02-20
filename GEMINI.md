# GEMINI.md

## Project Overview

This is an Android application for factoring integer-coefficient polynomials. The project is written in Kotlin and utilizes the Jetpack Compose toolkit for the user interface. It follows the MVVM (Model-View-ViewModel) architectural pattern.

The core functionality of the app is to factor polynomials using the Zassenhaus algorithm, which involves the following main steps:

1.  **Square-free decomposition:** The input polynomial is decomposed into a product of square-free factors.
2.  **Modular factorization:** Each square-free factor is factored over a finite field (i.e., modulo a prime number).
3.  **Hensel lifting:** The modular factorization is lifted to a factorization over the p-adic integers.
4.  **Factor recombination:** The true integer factors are recovered from the p-adic factors using the LLL (Lenstra–Lenstra–Lovász) lattice reduction algorithm or by trial combinations.

The project is well-structured, with a clear separation of concerns between the UI, business logic, and mathematical algorithms.

## Building and Running

### Building the app

To build the application, run the following command in the root directory of the project:

```bash
./gradlew assembleDebug
```

### Installing the app

To install the application on a connected Android device or emulator, run:

```bash
./gradlew installDebug
```

### Running tests

To run the unit tests, execute the following command:

```bash
./gradlew test
```

## Development Conventions

*   **Language:** The project is written entirely in Kotlin.
*   **UI:** The user interface is built with Jetpack Compose.
*   **Architecture:** The app follows the MVVM pattern, with a clear separation between the UI (`MainActivity.kt`), the ViewModel, and the factorization logic.
*   **Asynchronous Operations:** Kotlin Coroutines are used for handling asynchronous tasks, such as the factorization process.
*   **Code Style:** The code generally follows the standard Kotlin coding conventions.
*   **Testing:** Unit tests are used to verify the correctness of the factorization algorithms. The tests can be found in the `app/src/test/java/com/example/factorization/` directory.
