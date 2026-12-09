# Independent Android App Readiness

Date: 2026-12-08
Status: **Scaffold buildable and tested; feature reconstruction awaits the target
APK and explicit approval.**

## 1. Recommended stack

| Layer | Choice |
| --- | --- |
| Language | Kotlin 2.3.21 |
| UI | Jetpack Compose (BOM 2025.09.01 / Compose 1.9.2), Material 3 |
| Build | Gradle Wrapper 8.13 + Android Gradle Plugin 8.13.2 |
| SDK | compileSdk 36, targetSdk 36, minSdk 24 |
| JDK for build | JDK 21 (`org.gradle.java.home`) |
| Tests | JUnit 4 (JVM unit tests) |
| Package id | `com.vidmatealpha.rebuild` (debug: `...rebuild.debug`) |

This stack was chosen because it is a stable, widely supported combination that
builds successfully in this environment. **It will be re-evaluated after the
target APK is inspected**: if the target is Flutter, React Native, Cordova, or
native-heavy, the reconstruction plan should be adjusted instead of assuming a
native Kotlin app.

## 2. What exists now

`android-reverse-engineering/reconstructed-app/` is an independently authored
project containing:

- `settings.gradle.kts`, root `build.gradle.kts`, Gradle wrapper 8.13.
- `app/build.gradle.kts` (AGP 8.13.2, Kotlin, Compose).
- `MainActivity.kt` with a Material 3 Compose screen (state, button, text field).
- `core/TextSanitizer.kt` — pure business logic independent of Android APIs.
- `TextSanitizerTest.kt` — 5 JVM unit tests.
- Manifest, strings, theme, and a vector launcher icon.
- No third-party proprietary code, assets, credentials, or keys.

The scaffold is only a technical proof that the toolchain works. It does **not**
reimplement any target feature yet.

## 3. Build and test evidence

| Check | Result |
| --- | --- |
| `assembleDebug` | PASS |
| `testDebugUnitTest` | PASS (5 tests, 0 failures) |
| `lintDebug` | PASS (0 errors, 6 warnings) |
| `assembleRelease` | PASS (unsigned) |
| Debug APK signature | v2 verified (`CN=Android Debug`) |
| `zipalign -c 4` | PASS |

## 4. Reconstruction principles

1. **Independent identity.** Own application id (`com.vidmatealpha.rebuild`),
   own code, own architecture, own branding.
2. **Evidence-driven.** Implement behavior only where analysis provides
   evidence; mark gaps as unknown.
3. **No proprietary borrowing.** Do not copy credentials, private backend
   access, signing keys, protected assets, or licensed binaries.
4. **No protection bypass.** Do not circumvent licensing, authentication, or
   security controls.
5. **Offline-first where feasible.** Prefer local processing and graceful
   offline behavior.
6. **Secure handling.** Minimal permissions, no plaintext secrets, use
   Keystore/DataStore for sensitive state.
7. **Maintainable.** Separate UI, domain logic, and data; add unit tests for
   important calculations.

## 5. Approval gate

Actual feature reconstruction will begin only after:

- the target APK is provided and authorized for inspection,
- static analysis is completed and reviewed,
- the user approves the reconstruction plan and scope.

Until then, no target-derived code has been written.
