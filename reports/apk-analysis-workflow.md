# APK Analysis Workflow (Evidence-Based)

Scope: **authorized, static-only** analysis of APKs you own or are explicitly
permitted to inspect. The target is never executed.

## 0. Intake

1. Place the APK in `android-reverse-engineering/input/`.
2. Record its SHA-256 before anything else (the analyze script does this).
3. Note the authorization basis in the analysis file.
4. Do not modify the original APK.

```bash
cd android-reverse-engineering
./scripts/analyze-apk.sh "$PWD/input/target.apk"
```

This produces:

| Output | Location |
| --- | --- |
| SHA-256 | `analysis/target.sha256` |
| Signature facts | `analysis/target.signature.txt` |
| Badging (package/SDK/label) | `analysis/target.badging.txt` |
| JADX package evidence | `jadx-output/target.package.json` |
| Apktool decode | `decoded/target/` |
| REA Apktool facts | `resources/target.resources.json` |

## 1. Investigation checklist

Use `analysis/ANALYSIS_TEMPLATE.md`. Every finding must cite a source file,
class, method, and code location, plus a confidence level.

### 1. Package information
- `aapt2 dump badging`, `jadx-output/<name>.package.json`.
- Package id, label, version code/name, app id suffix, split APK hints.

### 2. Version and SDK requirements
- `min_sdk`, `target_sdk`, `compileSdk`, supported ABIs.
- Read `decoded/<name>/apktool.yml` and the decoded manifest.

### 3. Manifest and permissions
- Decoded `AndroidManifest.xml`.
- Enumerate permissions, `uses-feature`, exported components, `intent-filter`s,
  providers, `android:allowBackup`, `networkSecurityConfig`.

### 4. Activities and navigation
- `rea search-android-classes <apk> Activity`
- `rea inspect-android-class <apk> <class>`
- Build a screen/transition table from `Intent`s and `setContentView`/Compose
  entry points.

### 5. UI screens and layouts
- Apktool `decoded/<name>/res/layout/*.xml`, Compose `@Composable` functions,
  navigation graphs.
- Map layout ids to activities/fragments/view models.

### 6. Buttons, interactions, user flows
- For each flow: trigger → `Class.method` → result.
- Use `rea inspect-android-method` for onClick handlers and click listeners.
- Use `rea trace-android-references` to find callers.

### 7. Local database and storage
- Search for Room (`@Database`), SQLite (`SQLiteOpenHelper`, `.db`), DataStore,
  `SharedPreferences`, file APIs.
- Record schema, file names, and what is persisted.

### 8. API endpoints and network dependencies
- Only where authorized. Inspect Retrofit/OkHttp/Ktor interfaces, base URLs,
  headers, and auth interceptors.
- Do **not** attempt to bypass auth/lensing or access private backends.

### 9. Business logic and calculations
- Prioritize pure logic: parsers, formatters, validators, pricing/scoring.
- `rea inspect-android-method` extracts Java bodies; `dex_static_value` exposes
  compile-time constants.
- Check `<clinit>` for constants moved into field initializers.
- Native/JNI logic may need a separate, authorized native-analysis provider.

### 10. Authentication and account flows
- Token storage, refresh logic, sign-in activities, biometric/keystore usage.
- Never extract or reuse real credentials or private keys.

### 11. Background services
- `Service`, `WorkManager`, `JobScheduler`, `BroadcastReceiver`, foreground
  service types and triggers.

### 12. Images, icons, fonts, resources
- `decoded/<name>/res/`, `assets/`, fonts, vector drawables.
- Record licensing/permission before reusing any asset. Prefer original assets
  for the independent app.

### 13. Offline vs online behavior
- Determine which features work without network, what is cached, and failure
  paths.

### 14. Decompilation limitations
- JADX output is derived, not original source.
- Obfuscation: request the matching `mapping.txt` and use `--mapping-path`.
- Native code, reflection, dynamic loading, and server logic may be incomplete.
- No runtime observation is performed by this workflow.

## 2. Useful REA commands

```bash
rea inspect-android-package   input/target.apk --json
rea search-android-classes    input/target.apk MainActivity --limit 50
rea inspect-android-class     input/target.apk com.example.MainActivity --json
rea inspect-android-method    input/target.apk com.example.MainActivity onCreate --json
rea trace-android-references  input/target.apk com.example.MainActivity --json
rea inspect-apk-signature     input/target.apk --json
rea decode-android-resources  input/target.apk --json
```

For obfuscated builds:
```bash
rea inspect-android-class input/target.apk a.b --mapping-path /abs/mapping.txt --json
```

## 3. Evidence rules

- Never invent behavior. If code is missing, say **unknown**.
- Separate observed facts from inferences.
- Quote the smallest relevant code location.
- Mark confidence: high (clear code path), medium (indirect/dynamic), low
  (inferred or partially recovered).
- Keep unresolved questions explicit.
