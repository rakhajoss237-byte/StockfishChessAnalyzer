# Progress handoff — StockfishFloatingAnalyzer

Updated: 2026-11-29

## Project goal / safe scope

Android app for offline chess-position analysis, learning, training, and post-game review. Do not add a live-game overlay, screen-reading move suggestions, or any feature that supplies moves during an active online game. Keep the workflow based on a user-entered/imported FEN or a completed-game review.

## Input archives

- User-provided baseline: `StockfishFloatingAnalyzer-tahap1.zip` (17 files).
- Previous generated archive: `StockfishFloatingAnalyzer-tahap2.zip` (20 files); it contained initial UCI integration code but no Stockfish executable and no Gradle wrapper JAR/scripts.

## Current checkpoint

Tahap 1 source structure retained. Tahap 2 integration code improved:

- `app/src/main/java/com/stockfishfloating/analyzer/engine/StockfishController.kt`
  - launches `libstockfish.so` from Android `nativeLibraryDir`
  - reads stdout on a daemon thread into a blocking queue
  - has a real queue-poll timeout instead of a timeout around blocking `readLine()`
  - sends UCI commands and stops the process
- `app/src/main/java/com/stockfishfloating/analyzer/engine/ChessEngineManager.kt`
  - UCI handshake, ready check, one thread, 32 MB hash, FEN position, depth search
  - FEN shape validation
  - parses cp, mate distance, depth, PV, bestmove separately
  - cleanup in `NonCancellable` finally block
  - UI can cancel an active analysis; cancellation stops the engine process
- `MainActivity.kt`
  - input FEN and depth
  - shows cp or mate separately, depth, bestmove, PV
  - readiness status checks whether the native Stockfish executable is bundled
  - overlay permissions and overlay UI removed; app remains an offline FEN analyzer
- `app/src/test/.../FenValidatorTest.kt`
  - JVM tests for initial position, rank width, consecutive digits, pawn back-rank, and en-passant rank
- `tools/build-stockfish-android.sh`
  - NDK compiler preflight now checks Android API 29 compiler names
  - builds Stockfish `armv8` and `x86_64` targets, matching official Stockfish Makefile naming
  - uses the official Android static-link flags used by Stockfish CI

## Known blockers / not verified

1. No Android Stockfish binary is present in either ABI folder. Runtime analysis will fail with a clear error until a genuine Android/Bionic executable is added.
2. Baseline archive lacks `gradlew`, `gradlew.bat`, and `gradle-wrapper.jar`.
3. This environment has Java and Kotlin compiler, but no Android SDK, no Gradle executable, and no network DNS. Full Android Gradle build and device testing cannot be claimed.
4. No APK has been produced or tested.

## New work in this checkpoint (2026-11-29)

- Removed the unused OpenCV dependency and replaced the UI status row with a Stockfish-binary readiness check. This reduces unrelated dependencies and avoids showing a misleading OpenCV failure for a FEN-only app.
- Strengthened FEN shape validation: rejects adjacent digit runs, pawns on first/eighth rank, and en-passant target ranks inconsistent with side to move. This remains a structural plausibility check, not a full legal-position validator.
- Added JVM unit tests for the FEN validator.
- Corrected Stockfish Android build script to check NDK API 29 compiler names and use `ARCH=x86_64` (not `x86-64`) for the x86_64 target. The official Stockfish Makefile currently maps NDK compiler targets to API 29 and supports `armv8` and `x86_64`.
- Updated CI to run unit tests before assembling the APK and removed an unverified hard-coded checksum check for the generated wrapper JAR. Gradle distribution SHA-256 remains pinned in `gradle-wrapper.properties`.
- Updated documentation and status labels. No Android build or native compile was run in this environment.

## Next tasks

1. Run `tools/build-stockfish-android.sh` with the official Stockfish source checkout and Android NDK to produce binaries for `arm64-v8a` and `x86_64`; record version/commit and SHA-256. The script follows the official compile guide: https://official-stockfish.github.io/docs/stockfish-wiki/Compiling-from-source.html.
2. Ensure the Android executable is PIE/Bionic and compatible with minSdk 29. Place as `app/src/main/jniLibs/<abi>/libstockfish.so`.
3. Run the GitHub Actions workflow or local build, inspect its logs, and verify the produced APK and source artifact. The workflow packages the checked-out source and any downloaded NNUE network files for license/source handoff.
4. Add official Gradle 8.9 wrapper scripts/JAR (or generate with trusted Gradle install).
5. Run Gradle Sync/build with Android SDK 35 and resolve any compiler/resource errors.
6. Test UCI handshake and a known FEN on arm64 Android device; verify process start, cp/mate parsing, timeout, cancellation, and cleanup.
7. Only after the above, mark Tahap 2 runtime complete. Then plan offline board editor/game import and post-game analysis; do not add live match assistance.

## Dependencies / versions from baseline

AGP 8.7.3, Kotlin 2.0.21, Gradle 8.9, compileSdk/targetSdk 35, minSdk 29, ABI filters arm64-v8a and x86_64. OpenCV was removed because the current app accepts FEN directly.
