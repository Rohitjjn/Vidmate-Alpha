# APK Analysis — <APP NAME>

- Analyzed file: `input/<file>.apk`
- SHA-256: `<sha256>`
- Analysis date: `<YYYY-MM-DD>`
- Analyst: `<name>`
- Authorization basis: `<owner / written permission / self-authored>`
- Tools: JADX headless MCP 0.8.0 (via REA 7.0.0), Apktool 3.0.3,
  Android build-tools 36.0.0

> Static analysis only. The target was not executed. Findings are derived from
> decompiled representations and may omit runtime behavior, reflection, native
> code, or server-side logic.

## 1. Package and version

| Field | Value | Evidence |
| --- | --- | --- |
| Package name | | `jadx-output/<name>.package.json` |
| Version name / code | | |
| minSdk / targetSdk / compileSdk | | |
| Signing certificate | | `analysis/<name>.signature.txt` |
| Architectures / ABIs | | |

## 2. Manifest and permissions

| Permission | Protection level | Declared where | Why it is needed | Confidence |
| --- | --- | --- | --- | --- |

Components (activities, services, receivers, providers):

| Kind | Name | Exported | Intent filters | Evidence |
| --- | --- | --- | --- | --- |

## 3. Activities and navigation

| Screen / Activity | Entry points | Transitions to | Evidence |
| --- | --- | --- | --- |

## 4. UI screens and layouts

| Screen | Layout resource | Key widgets | Notes | Confidence |
| --- | --- | --- | --- | --- |

## 5. Interactions and user flows

Describe each flow as: trigger → observed code path → result.

| Flow | Trigger | Class.method | Behavior | Confidence |
| --- | --- | --- | --- | --- |

## 6. Local storage and databases

| Store | Type (SharedPreferences / Room / SQLite / files) | Location | What is stored | Evidence |
| --- | --- | --- | --- | --- |

## 7. Network and API dependencies

Only document endpoints you are authorized to inspect. Do not attempt to bypass
authentication or access private backends.

| Endpoint | Method | Purpose | Auth type | Evidence |
| --- | --- | --- | --- | --- |

## 8. Business logic and calculations

| Logic | Class.method | Filesystem location | Observed behavior | Confidence | Unresolved |
| --- | --- | --- | --- | --- | --- |

## 9. Authentication and account flows

| Step | Class.method | Behavior | Notes |
| --- | --- | --- | --- |

## 10. Background services and workers

| Component | Trigger | Work performed | Evidence |
| --- | --- | --- | --- |

## 11. Resources (images, icons, fonts)

| Resource | Type | Path | Reusable? (license/permission) |
| --- | --- | --- | --- |

## 12. Offline vs online behavior

| Feature | Offline capable? | Evidence | Notes |
| --- | --- | --- | --- |

## 13. Limitations of this analysis

- Decompilation is a derived representation, not original source.
- Obfuscation (R8/ProGuard) may rename classes/members; supply `mapping.txt` if
  available.
- Native (JNI) code, reflection, dynamic loading, and server logic may not be
  fully recoverable.
- Runtime behavior was not observed.

## 14. Independent reconstruction plan

- Proposed stack: Kotlin + Jetpack Compose + Material 3 (confirm after analysis).
- Independent application ID: `com.vidmatealpha.rebuild`
- Reimplemented features and their evidence-backed behavior:
  - `<feature>` — based on `<class.method>`
- Features intentionally **not** reproduced (proprietary backend, licensing,
  credentials, protected assets):
  - `<feature>` — reason

## Finding record template

For every important finding, record:

```text
Finding: <short title>
Source file: <decoded file or JADX class>
Class / method: <fully.qualified.Class#method>
Code location: <file:line or dex offset>
Observed behavior: <what the code does>
Confidence: high | medium | low
Unresolved questions: <what remains unknown>
```
