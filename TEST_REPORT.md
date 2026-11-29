# Test report — checkpoint 2026-11-29

## Passed

- Parsed all 7 project XML resource/manifest files with Python's XML parser.
- Compiled the two engine Kotlin source files (`StockfishController.kt` and `ChessEngineManager.kt`) with `kotlinc` against lightweight Android API stubs and the installed coroutines runtime.
- Ran a fake-UCI smoke test: FEN accepted, UCI handshake completed, `score cp 34`, `depth 8`, `pv e2e4 e7e5`, and `bestmove e2e4` were parsed as expected.

## Not tested / not passed

- No Android Gradle Sync or APK build: Android SDK and Gradle executable are not installed in this environment; the input archive also lacks Gradle Wrapper scripts/JAR.
- No real Stockfish binary is included, so no real Stockfish process has been launched.
- No physical Android device test has been performed.

The fake-UCI smoke test validates the Kotlin process/UCI plumbing only. It is not evidence that a real Stockfish Android executable or the complete Android app works.
- Parsed all 7 XML files and checked string resource references; no missing string references were found.
- Checked `MainActivity` view-binding references against layout IDs; no missing IDs were found.
- `bash -n` passed for the helper build script. The script itself has not been run because this environment has no Android NDK, Stockfish checkout, or network access.
- Re-ran the fake-UCI smoke test after adding UI cancellation handling; the engine integration Kotlin sources still compile and the mock analysis result still parses correctly.
- Checked that no overlay permission declaration or overlay control remains in the app source/manifest. The retained product scope is offline FEN analysis and review.


## Checkpoint update (2026-11-29)

- Added official Gradle 8.9 distribution SHA-256 to wrapper properties (value sourced from Gradle's release checksum page).
- Added local PowerShell and Bash build bootstrap scripts. Static inspection confirms they use the official Gradle distribution URL and verify the expected SHA-256 before extraction. Scripts were not executed because network access and Android SDK are unavailable here.
- Added a manual GitHub Actions workflow to build Stockfish Android binaries and the APK on an Ubuntu runner. Workflow syntax was inspected but the workflow was not run.
- XML parse, Gradle build, native compile, APK packaging, and device testing remain unverified in this environment.

- Re-ran `bash -n` on both build scripts: passed.
- Parsed all app XML resources/manifests: passed (7 XML files); checked XML `@string` references: no missing strings.
- Compiled and ran the actual `FenValidator` object extracted from the app source against valid-start-position, missing-kings, and invalid-side-to-move cases: passed.
- Parsed the GitHub Actions workflow as YAML. This is a syntax sanity check only; GitHub Actions has not been executed.


## Checkpoint update (2026-11-29, follow-up)

- Updated native build script to preflight NDK API 29 compilers and use Stockfish architecture names `armv8` and `x86_64`; official Stockfish build documentation/Makefile was consulted. The native build script has not been executed because NDK and Stockfish source are unavailable in this environment.
- Removed the unused OpenCV dependency and changed the readiness row to check for the bundled Stockfish executable.
- Added JVM/JUnit tests for valid initial FEN, rank width, adjacent digits, pawns on back ranks, and en-passant target rank. Gradle/JUnit test task was not run locally; instead, the actual `ChessEngineManager.kt` and `StockfishController.kt` sources were compiled with `kotlinc` against minimal Android API stubs, and a separate executable smoke harness ran five actual `FenValidator` checks successfully.
- Updated GitHub Actions to run `testDebugUnitTest` before `assembleDebug`. The workflow has not been executed.
- `bash -n` and XML/resource checks are rerun for this checkpoint; see build status. APK remains NOT BUILT.

- `bash -n tools/build-stockfish-android.sh tools/build-debug.sh`: passed.
- Parsed all 7 Android XML files; all referenced string resources resolve.
- Parsed `gradle/libs.versions.toml` with Python TOML parser and `.github/workflows/android-build.yml` with YAML parser: passed syntax checks.
- Compiled both actual engine Kotlin files against minimal Android API stubs and installed coroutines runtime: passed.
- Executed 5 smoke checks against the actual `FenValidator` implementation: passed.
- Verified Gradle 8.9 binary distribution SHA-256 in the Gradle official checksum list: matches pinned value.
- No Android SDK/NDK, Gradle executable, Stockfish source checkout, or real engine binary available locally; no Gradle task, native build, APK build, or device test was performed.
