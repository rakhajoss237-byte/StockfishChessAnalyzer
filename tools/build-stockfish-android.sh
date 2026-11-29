#!/usr/bin/env bash
# Build Stockfish Android executables from an official Stockfish source checkout.
# Run from MSYS2/Git Bash on Windows or bash on Linux, with Android NDK installed.
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
: "${STOCKFISH_SRC:?Set STOCKFISH_SRC to the official Stockfish source checkout directory}"
: "${ANDROID_NDK_ROOT:?Set ANDROID_NDK_ROOT to the Android NDK directory}"

HOST_TAG="${ANDROID_NDK_HOST_TAG:-windows-x86_64}"
NDK_BIN="$ANDROID_NDK_ROOT/toolchains/llvm/prebuilt/$HOST_TAG/bin"
if [[ ! -d "$NDK_BIN" ]]; then
  echo "NDK toolchain directory not found: $NDK_BIN" >&2
  exit 1
fi
export PATH="$NDK_BIN:$PATH"

for compiler in aarch64-linux-android29-clang++ x86_64-linux-android29-clang++; do
  if ! command -v "$compiler" >/dev/null 2>&1; then
    echo "Missing NDK compiler: $compiler" >&2
    exit 1
  fi
done

if [[ ! -f "$STOCKFISH_SRC/src/Makefile" ]]; then
  echo "STOCKFISH_SRC must point to the official Stockfish repository root." >&2
  exit 1
fi

cd "$STOCKFISH_SRC/src"
make net
echo "--- Arsitektur yang didukung Makefile Stockfish (make help) ---"
make help | grep -iE "armv8|x86-64" || true
echo "-------------------------------------------------------------"

# Match the official Stockfish Android cross-build flags.
export LDFLAGS="${LDFLAGS:--static -Wno-unused-command-line-argument}"

build_one() {
  local arch="$1"
  local abi="$2"
  local out="$PROJECT_ROOT/app/src/main/jniLibs/$abi"
  echo "Building Stockfish for $abi ($arch)..."
  make clean
  make -j"${BUILD_JOBS:-4}" build "ARCH=$arch" COMP=ndk
  make strip "ARCH=$arch" COMP=ndk
  mkdir -p "$out"
  cp stockfish "$out/libstockfish.so"
  chmod 755 "$out/libstockfish.so"
  echo "Created $out/libstockfish.so"
}

build_one armv8 arm64-v8a
build_one x86-64 x86_64

echo "Stockfish source commit: $(git -C "$STOCKFISH_SRC" rev-parse HEAD)"
if command -v sha256sum >/dev/null 2>&1; then
  sha256sum \
    "$PROJECT_ROOT/app/src/main/jniLibs/arm64-v8a/libstockfish.so" \
    "$PROJECT_ROOT/app/src/main/jniLibs/x86_64/libstockfish.so"
else
  shasum -a 256 \
    "$PROJECT_ROOT/app/src/main/jniLibs/arm64-v8a/libstockfish.so" \
    "$PROJECT_ROOT/app/src/main/jniLibs/x86_64/libstockfish.so"
fi
echo "Done. Keep the source commit, hashes, and GPLv3 source/license with any distributed build."
