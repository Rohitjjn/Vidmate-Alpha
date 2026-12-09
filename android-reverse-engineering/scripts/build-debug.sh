#!/usr/bin/env bash
# Build the independent app, run unit tests, and publish the debug APK.
set -euo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
PROJ="$HERE/../reconstructed-app"
OUT="$HERE/../builds"

export JAVA_HOME=/usr/local/sdkman/candidates/java/21.0.13.0+2-ms
export ANDROID_HOME="${ANDROID_HOME:-$HOME/android-sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/build-tools/36.0.0:$PATH"

cd "$PROJ"
./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon --console=plain

mkdir -p "$OUT"
cp app/build/outputs/apk/debug/app-debug.apk "$OUT/app-debug.apk"
echo "== Artifact =="
sha256sum "$OUT/app-debug.apk"
ls -lh "$OUT/app-debug.apk"
