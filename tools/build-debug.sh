#!/usr/bin/env bash
set -euo pipefail
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION=8.9
EXPECTED_SHA256=d725d707bfabd4dfdc958c624003b3c80accc03f7037b5122c4b1d0ef15cecab
CACHE_ROOT="${XDG_CACHE_HOME:-$HOME/.cache}/stockfish-chess-analyzer/gradle"
GRADLE_HOME="$CACHE_ROOT/gradle-$VERSION"
GRADLE_BIN="$GRADLE_HOME/bin/gradle"
if [[ ! -x "$GRADLE_BIN" ]]; then
  mkdir -p "$CACHE_ROOT"
  ZIP="$CACHE_ROOT/gradle-$VERSION-bin.zip"
  curl -fL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ZIP"
  ACTUAL=$(sha256sum "$ZIP" | awk '{print $1}')
  [[ "$ACTUAL" == "$EXPECTED_SHA256" ]] || { echo "Gradle checksum mismatch" >&2; rm -f "$ZIP"; exit 1; }
  unzip -q "$ZIP" -d "$CACHE_ROOT"
  rm -f "$ZIP"
fi
cd "$PROJECT_ROOT"
"$GRADLE_BIN" --no-daemon testDebugUnitTest assembleDebug
printf 'APK: %s\n' "$PROJECT_ROOT/app/build/outputs/apk/debug/app-debug.apk"
