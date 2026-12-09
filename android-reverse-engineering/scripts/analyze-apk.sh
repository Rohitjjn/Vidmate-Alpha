#!/usr/bin/env bash
# Static analysis of an authorized APK. Does NOT execute the APK.
# Usage: ./scripts/analyze-apk.sh /absolute/path/to/target.apk
set -euo pipefail

APK="${1:?usage: $0 /absolute/path/to/target.apk}"
[ -f "$APK" ] || { echo "APK not found: $APK" >&2; exit 1; }
APK="$(cd "$(dirname "$APK")" && pwd)/$(basename "$APK")"

HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="$HERE/.."
NAME="$(basename "$APK" .apk)"

export JAVA_HOME=/usr/local/sdkman/candidates/java/21.0.13.0+2-ms
export ANDROID_HOME="${ANDROID_HOME:-$HOME/android-sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/build-tools/36.0.0:$HOME/.local/bin:$PATH"
export REA_JADX_MCP_JAR="${REA_JADX_MCP_JAR:-$HOME/.local/share/rea/android/jadx-headless-mcp-0.8.0-all.jar}"
export REA_APKTOOL_COMMAND="${REA_APKTOOL_COMMAND:-$HOME/.local/share/apktool/apktool}"
BT="$ANDROID_HOME/build-tools/36.0.0"

mkdir -p "$ROOT/input" "$ROOT/decoded" "$ROOT/jadx-output" "$ROOT/resources" "$ROOT/analysis"

echo "== SHA-256 ==" | tee "$ROOT/analysis/$NAME.sha256"
sha256sum "$APK" | tee -a "$ROOT/analysis/$NAME.sha256"

echo "== Signature =="
"$BT/apksigner" verify --verbose --print-certs "$APK" \
  > "$ROOT/analysis/$NAME.signature.txt" 2>&1 || true
grep -E 'Verified using|Signer #1 certificate (DN|SHA-256)' \
  "$ROOT/analysis/$NAME.signature.txt" | head -10 || true

echo "== Badging =="
"$BT/aapt2" dump badging "$APK" > "$ROOT/analysis/$NAME.badging.txt" 2>&1 || true
grep -E "package:|sdkVersion|targetSdkVersion|application-label:" \
  "$ROOT/analysis/$NAME.badging.txt" | head -6 || true

echo "== JADX package inspection =="
rea inspect-android-package "$APK" --json > "$ROOT/jadx-output/$NAME.package.json"

echo "== Apktool decode =="
rm -rf "$ROOT/decoded/$NAME"
JAVA_HOME="$JAVA_HOME" apktool d -f -s -o "$ROOT/decoded/$NAME" "$APK"

echo "== REA Apktool resource facts =="
rea decode-android-resources "$APK" --json > "$ROOT/resources/$NAME.resources.json"

echo
echo "Done. Evidence written under:"
echo "  $ROOT/analysis/"
echo "  $ROOT/jadx-output/"
echo "  $ROOT/decoded/$NAME/"
echo "  $ROOT/resources/"
echo
echo "Next: copy analysis/ANALYSIS_TEMPLATE.md to analysis/${NAME}-analysis.md and record findings."
