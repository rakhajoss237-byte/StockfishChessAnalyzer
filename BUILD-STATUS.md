# Build status

**Status: NOT BUILT — no APK is included in this checkpoint (v4). See CHECKPOINT.md.**

The source changes and CI workflow have been updated, but this runtime has Java only: no Android SDK, Android NDK, Gradle executable, or network DNS. No genuine Android Stockfish binaries are present in `app/src/main/jniLibs`, so the app cannot yet run a real engine.

The GitHub Actions workflow at `.github/workflows/android-build.yml` is prepared to:

1. Fetch official Stockfish source at a selected ref and record its commit.
2. Build Android/Bionic executables for `arm64-v8a` and `x86_64` using Android NDK 27.2.12479018.
3. Generate Gradle Wrapper 8.9, run JVM unit tests, and build the debug APK.
4. Upload the APK, project source, Stockfish source at the matching commit, NNUE/license files, and build metadata as one artifact.

This workflow has not been run. Its success is not guaranteed until GitHub Actions logs confirm every step. Do not treat this checkpoint as an installable APK.
