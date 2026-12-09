#!/usr/bin/env bash
# Verify the Android/REA toolchain. Read-only.
set -uo pipefail

export JAVA_HOME_ANDROID=/usr/local/sdkman/candidates/java/21.0.13.0+2-ms
export JAVA_HOME="$JAVA_HOME_ANDROID"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/android-sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/build-tools/36.0.0:$HOME/.local/bin:$PATH"
export REA_JADX_MCP_JAR="${REA_JADX_MCP_JAR:-$HOME/.local/share/rea/android/jadx-headless-mcp-0.8.0-all.jar}"
export REA_APKTOOL_COMMAND="${REA_APKTOOL_COMMAND:-$HOME/.local/share/apktool/apktool}"

echo "== Java =="
"$JAVA_HOME_ANDROID/bin/java" -version 2>&1 | head -1
"$JAVA_HOME_ANDROID/bin/javac" -version
"$JAVA_HOME_ANDROID/bin/java" --list-modules 2>/dev/null | grep -q jdk.compiler \
  && echo "jdk.compiler: present" || echo "jdk.compiler: MISSING"

echo "== REA =="
rea --version

echo "== JADX JAR =="
echo "4b9a01c23845c123c217840182d2b5f2c26a7ca20dec3d08810b310fc80a2372  $REA_JADX_MCP_JAR" \
  | sha256sum -c - 2>/dev/null || echo "JADX JAR checksum FAILED/missing"

echo "== Apktool =="
JAVA_HOME="$JAVA_HOME_ANDROID" "$REA_APKTOOL_COMMAND" --version

echo "== Android SDK =="
"$ANDROID_HOME/platform-tools/adb" version | head -2
"$ANDROID_HOME/build-tools/36.0.0/aapt2" version
"$ANDROID_HOME/build-tools/36.0.0/apksigner" version
"$ANDROID_HOME/build-tools/36.0.0/zipalign" 2>&1 | head -1

echo "== Gradle =="
( cd "$(dirname "$0")/../reconstructed-app" && ./gradlew --version 2>/dev/null | grep -E '^Gradle|Launcher JVM' )

echo "== ADB devices =="
"$ANDROID_HOME/platform-tools/adb" devices
