#!/usr/bin/env bash
# Fails if the app sources or build files reintroduce excluded SDKs or features.
set -euo pipefail

cd "$(dirname "$0")/.."

PATTERNS='com\.applovin|com\.bytedance|com\.mbridge|com\.vungle|com\.inmobi|com\.unity3d\.ads|com\.adcolony|com\.mopub|com\.bidnex|com\.huawei\.hms\.ads|play-services-ads|firebase-analytics|firebase-crashlytics|com\.facebook\.login|whatsapp|coin_farm|lottery_draw|treasure_hunt|referral'

mapfile -t files < <(
  find app core -type f \
    \( -name '*.kt' -o -name '*.kts' -o -name '*.java' -o -name '*.xml' -o -name '*.toml' \) \
    -not -path '*/build/*' | sort
)

shopt -s nullglob
files+=(
  settings.gradle.kts
  build.gradle.kts
  gradle.properties
  gradle/libs.versions.toml
)

if grep -InEi "$PATTERNS" "${files[@]}"; then
  echo
  echo "Exclusion audit failed: excluded SDK or feature reference found." >&2
  exit 1
fi

echo "Exclusion audit passed (${#files[@]} files scanned)."
