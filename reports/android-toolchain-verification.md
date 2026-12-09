# Android Toolchain Verification Report

Date: 2026-12-08
Status: **All required components verified by execution (not directory presence)**
Test artifact: `android-reverse-engineering/builds/app-debug.apk`
SHA-256: `310c992a47a7b28dad99071950bd66baa9def6648c93c50f48ac253e8b3485e5` (11 MB)

## 1. Summary matrix

| Component | Version | Install path | Verification command | Result |
| --- | --- | --- | --- | --- |
| JDK 21 (REA/AGP) | OpenJDK 21.0.13.0.2 (Microsoft) | `/usr/local/sdkman/candidates/java/21.0.13.0+2-ms` | `java -version`, `javac -version`, `java --list-modules` | PASS (full JDK, `jdk.compiler` present) |
| JDK 25 (system default) | OpenJDK 25.0.5 (Microsoft) | `/home/codespace/java/current` | `java -version`, `javac -version` | PASS (full JDK, `jdk.compiler` present) |
| REA CLI | 7.0.0 | `/home/codespace/nvm/current/bin/rea` | `rea --version` | PASS |
| REA MCP (OpenCode) | 7.0.0 | `~/.config/opencode/opencode.jsonc` | `opencode mcp list` | PASS (`✓ rea connected`) |
| REA workflow skill | installed_version 63 | `~/.agents/skills/reverse-engineer-anything` | `rea doctor --skill --json` | PASS (`state: aligned`, 274 tools) |
| JADX Headless MCP | 0.8.0 | `~/.local/share/rea/android/jadx-headless-mcp-0.8.0-all.jar` | SHA-256 check + REA package/class/method calls | PASS (digest matches pin) |
| Apktool | 3.0.3 | `~/.local/share/apktool/apktool_3.0.3.jar` (wrapper `~/.local/bin/apktool`) | `apktool --version` + decode | PASS |
| Android cmdline-tools | 17093898 / 24.0.0 | `~/android-sdk/cmdline-tools/latest` | `sdkmanager --list_installed` | PASS |
| Android Platform | android-36 (API 36) | `~/android-sdk/platforms/android-36` | `aapt2`, `apkanalyzer`, Gradle build | PASS |
| Build Tools | 36.0.0 | `~/android-sdk/build-tools/36.0.0` | `aapt2`, `apksigner`, `zipalign` | PASS |
| Platform Tools / ADB | 1.0.41 / 37.0.3 | `~/android-sdk/platform-tools/adb` | `adb version`, `adb devices` | PASS (no device attached) |
| APK signer | apksigner 0.9 | `~/android-sdk/build-tools/36.0.0/apksigner` | `apksigner verify --verbose` | PASS on debug APK (v2) |
| Zip align | build-tools 36.0.0 | `~/android-sdk/build-tools/36.0.0/zipalign` | `zipalign -c -v 4` | PASS (`Verification successful`) |
| Gradle Wrapper | 8.13 | project `./gradlew` | `./gradlew --version` | PASS (JVM 21 from `org.gradle.java.home`) |
| Android Gradle Plugin | 8.13.2 | Gradle plugin cache | `:app:assembleDebug` | PASS |
| Kotlin | 2.3.21 | Gradle plugin cache | `:app:compileDebugKotlin` | PASS |
| Compose BOM | 2025.09.01 (Compose 1.9.2) | Gradle cache | `:app:assembleDebug` | PASS |

## 2. JDK verification detail

```
$ /usr/local/sdkman/candidates/java/21.0.13.0+2-ms/bin/java -version
openjdk version "21.0.13.0.2" 2026-10-22 LTS
...
$ /usr/local/sdkman/candidates/java/21.0.13.0+2-ms/bin/javac -version
javac 21.0.13.0.2
$ java --list-modules | grep jdk.compiler
jdk.compiler@21.0.13.0.2
```

Both the default JDK 25 and JDK 21 include `java.compiler` and `jdk.compiler`,
confirming they are full JDKs, not JREs. JDK 21 is scoped to REA/JADX and Gradle;
the system-wide default was not changed.

## 3. JADX Headless MCP verification detail

Pinned release required by REA: `jadx-headless-mcp 0.8.0`
Expected SHA-256:
`4b9a01c23845c123c217840182d2b5f2c26a7ca20dec3d08810b310fc80a2372`

```
$ sha256sum jadx-headless-mcp-0.8.0-all.jar
4b9a01c23845c123c217840182d2b5f2c26a7ca20dec3d08810b310fc80a2372  ...
...: OK
```

End-to-end execution through REA against our own APK:
- `rea inspect-android-package` → engine `JADX headless 0.8.0`, `class_count: 6938`,
  package `com.vidmatealpha.rebuild.debug`, `target_sdk: 36`.
- `rea inspect-android-class ... TextSanitizer` → returned fields and methods.
- `rea inspect-android-method ... sanitizeFileName` → returned decompiled Java
  source (`body_status: complete`), including `Intrinsics.checkNotNullParameter`,
  regex replacement, reserved-name check, and 120-char truncation.

Evidence saved:
- `android-reverse-engineering/jadx-output/app-debug.package.json`
- `android-reverse-engineering/jadx-output/app-debug.TextSanitizer.json`
- `android-reverse-engineering/jadx-output/app-debug.TextSanitizer.sanitizeFileName.json`

## 4. Apktool verification detail

JAR SHA-256 (GitHub release asset digest):
`dbf930b076c6b9be08d57c449cacefc3bdd6b71ebd59b3066fc0e1f5b14f9423`

```
$ apktool --version
3.0.3
```

REA client probe:
```
$ rea inspect-apktool-client --json
client.command = /home/codespace/.local/share/apktool/apktool
client.command_source = environment
client.apktool_version = 3.0.3
```

Decode results:
- Direct decode: `apktool d -f -s -o decoded/app-debug builds/app-debug.apk`
  → produced `AndroidManifest.xml`, `apktool.yml`, `res/`, `classes*.dex`,
  `lib/`, `original/`.
- REA provider: `rea decode-android-resources ... --no-strings`
  → `decoded_file_count: 213`, decoded manifest length 2755 characters.
- Evidence saved: `android-reverse-engineering/resources/app-debug.resources.json`.

Apktool 3.0.3 is newer than the required 3.0.2 and includes the
CVE-2026-39973 fix window (3.0.2+).

## 5. Android SDK verification detail

```
$ adb version
Android Debug Bridge version 1.0.41
Version 37.0.3-16887417

$ aapt2 version
Android Asset Packaging Tool (aapt) 2.20-13193326

$ apksigner version
0.9

$ sdkmanager --list_installed
build-tools/36.0.0
cmdline-tools/latest  24.0.0
platform-tools        37.0.3
platforms/android-36  2.0.0
```

`adb devices` ran successfully but reported **no attached device/emulator**.
Installing on hardware therefore remains a manual step once a device is
connected.

## 6. APK metadata, signing, and alignment

```
$ aapt2 dump badging builds/app-debug.apk
package: name='com.vidmatealpha.rebuild.debug' versionCode='1'
         versionName='0.1.0-debug' compileSdkVersion='36'
targetSdkVersion:'36'
application-label:'Vidmate Alpha (Independent)'

$ apksigner verify --verbose --print-certs builds/app-debug.apk
Verified using v1 scheme (JAR signing): false
Verified using v2 scheme (APK Signature Scheme v2): true
Signer #1 certificate DN: C=US, O=Android, CN=Android Debug

$ zipalign -c -v 4 builds/app-debug.apk
Verification successful
```

The debug APK is signed with the auto-generated Android debug key
(`CN=Android Debug`), not a production key. The release APK
(`builds/app-release-unsigned.apk`) is intentionally **unsigned**:

```
$ apksigner verify builds/app-release-unsigned.apk
DOES NOT VERIFY
ERROR: Missing META-INF/MANIFEST.MF
```

## 7. Gradle build capability

| Task | Command | Result |
| --- | --- | --- |
| Debug build | `./gradlew :app:assembleDebug` | **SUCCESS** |
| Unit tests | `./gradlew :app:testDebugUnitTest` | **SUCCESS** (5 tests, 0 failures) |
| Lint | `./gradlew :app:lintDebug` | **SUCCESS** (0 errors, 6 warnings) |
| Release build | `./gradlew :app:assembleRelease` | **SUCCESS** (unsigned) |

Gradle wrapper resolves to Gradle 8.13 with launcher JVM
`21.0.13.0.2` and daemon JVM taken from `org.gradle.java.home` (JDK 21).

## 8. Remaining limitations

1. **No physical device/emulator connected.** `adb` works but
   `adb devices` is empty. On-device install/flow testing requires a device
   (or a separately approved emulator).
2. **No production signing key.** Only the Android debug key exists. Release
   signing requires the user's explicit approval and secure key handling.
3. **Native engines absent.** Ghidra/IDA/Kuna are not configured; not needed for
   JADX/Apktool-based Android work.
4. **Optional Frida not installed.** Static analysis does not need it; dynamic
   instrumentation would require a separate, authorized setup.
5. **JADX runtime lane.** JADX was exercised with JDK 21, matching REA's
   documented Linux verification lane. JDK 25 is installed but not used for the
   JADX bridge.
6. **No target APK analyzed yet.** The workspace is ready; the target APK has
   not been supplied.
