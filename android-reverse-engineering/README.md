# Android Reverse-Engineering Workspace

This workspace is for **authorized** static analysis of APKs you own or have
explicit permission to inspect, and for building an independent Android app.

## Layout

| Directory | Purpose |
| --- | --- |
| `input/` | Place the target APK here (never modified in place). |
| `decoded/` | Apktool resource/manifest decodes (`decoded/<name>/`). |
| `jadx-output/` | JADX / REA package, class, method, and reference JSON evidence. |
| `resources/` | REA Apktool provider JSON and extracted resource facts. |
| `analysis/` | Human-written evidence-based analysis notes and templates. |
| `reconstructed-app/` | Independently authored Kotlin + Compose Gradle project. |
| `builds/` | Build outputs (`app-debug.apk`, unsigned release APK). |
| `reports/` | Toolchain, workflow, and readiness reports. |
| `scripts/` | Repeatable build/verify/analyze helpers. |

## Quick start

```bash
# 1. Verify the toolchain
./scripts/verify-toolchain.sh

# 2. Build + test the independent scaffold
./scripts/build-debug.sh

# 3. Analyze an authorized APK (static only; never executes it)
./scripts/analyze-apk.sh /absolute/path/to/target.apk
```

Copy `analysis/ANALYSIS_TEMPLATE.md` to `analysis/<app>-analysis.md` and fill it
with evidence as you investigate.

## Safety rules

- Do **not** execute the target APK during analysis.
- Do **not** commit proprietary credentials, signing keys, or protected assets.
- Only analyze software you own or are explicitly authorized to inspect.
- The reconstructed app must be independently authored, with its own package
  name, code, and branding.
