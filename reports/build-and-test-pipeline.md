# Build and Test Pipeline

Project: `android-reverse-engineering/reconstructed-app/`
Package: `com.vidmatealpha.rebuild`
Toolchain: Gradle 8.13 wrapper, AGP 8.13.2, Kotlin 2.3.21, JDK 21, compileSdk 36.

## 1. One-shot build + tests + artifact

```bash
cd android-reverse-engineering
./scripts/build-debug.sh
```

This runs unit tests, assembles the debug APK, and copies it to
`android-reverse-engineering/builds/app-debug.apk`.

## 2. Manual Gradle commands

```bash
cd android-reverse-engineering/reconstructed-app
export JAVA_HOME=/usr/local/sdkman/candidates/java/21.0.13.0+2-ms

# Build debug APK
./gradlew :app:assembleDebug

# Unit tests
./gradlew :app:testDebugUnitTest

# Android lint
./gradlew :app:lintDebug

# Unsigned release build
./gradlew :app:assembleRelease
```

## 3. Verified results

| Step | Command | Result | Artifact |
| --- | --- | --- | --- |
| Debug build | `:app:assembleDebug` | PASS | `builds/app-debug.apk` (11 MB) |
| Unit tests | `:app:testDebugUnitTest` | PASS 5/5 | `app/build/test-results/` |
| Lint | `:app:lintDebug` | PASS 0 errors, 6 warnings | `app/build/reports/lint-results-debug.html` |
| Release build | `:app:assembleRelease` | PASS | `builds/app-release-unsigned.apk` (7.6 MB) |

Debug APK SHA-256:
`310c992a47a7b28dad99071950bd66baa9def6648c93c50f48ac253e8b3485e5`

## 4. Package metadata verification

```bash
export ANDROID_HOME="$HOME/android-sdk"
BT="$ANDROID_HOME/build-tools/36.0.0"
APK=android-reverse-engineering/builds/app-debug.apk

"$BT/aapt2" dump badging "$APK"
JAVA_HOME=/usr/local/sdkman/candidates/java/21.0.13.0+2-ms \
  "$BT/apksigner" verify --verbose --print-certs "$APK"
"$BT/zipalign" -c -v 4 "$APK"
```

Observed:
- package `com.vidmatealpha.rebuild.debug`, versionName `0.1.0-debug`
- targetSdk 36, compileSdk 36
- v2 signature verified with the Android debug certificate
- zipalign verification successful

## 5. Device install (when a device is connected)

```bash
"$ANDROID_HOME/platform-tools/adb" devices
"$ANDROID_HOME/platform-tools/adb" install -r android-reverse-engineering/builds/app-debug.apk
"$ANDROID_HOME/platform-tools/adb" shell am start -n com.vidmatealpha.rebuild.debug/com.vidmatealpha.rebuild.MainActivity
```

Currently no device is attached, so install/flow testing was **not** performed.

## 6. Release signing workflow (requires approval)

The release APK is intentionally unsigned. Production signing must **not** be
performed without explicit user approval. When approved:

1. Create/obtain a private keystore outside the repository.
2. Store credentials in environment variables or a secrets manager, never in
   Git.
3. Configure a `release` signing config (via env vars) or sign manually:
   ```bash
   zipalign -p -f 4 app-release-unsigned.apk app-release-aligned.apk
   apksigner sign --ks "$KEYSTORE" --ks-key-alias "$ALIAS" \
     --out builds/app-release.apk app-release-aligned.apk
   apksigner verify --verbose builds/app-release.apk
   ```
4. Never publish a production release without the user's explicit approval.

## 7. Build report checklist

- [x] Debug APK produced at `builds/app-debug.apk`
- [x] Unit tests pass
- [x] Lint passes (no errors)
- [x] Package metadata verified
- [x] Debug APK signature verified
- [x] Zipalign verified
- [ ] Installed on a physical device / tested major flows (blocked: no device)
- [ ] Release signed (blocked: requires approval and key)
