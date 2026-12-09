# Remaining Manual Setup / Handoff

Everything that can be safely automated has been installed and verified. The
items below require the user, a physical device, or explicit approval.

## 1. Restart OpenCode to load REA in the active session

REA is registered and `opencode mcp list` reports `✓ rea connected`. However, an
already-running OpenCode TUI process may need a restart (or a new session) before
`rea_*` tools appear in that session's tool list. No configuration change is
needed.

## 2. Provide the authorized target APK

Place the APK in:
```
android-reverse-engineering/input/
```
Then run:
```bash
cd android-reverse-engineering
./scripts/analyze-apk.sh "$PWD/input/<your-app>.apk"
```
No target APK has been analyzed yet, and no reconstruction has been started.

## 3. Provide obfuscation mapping (if applicable)

If the target is an R8/ProGuard release build and you have `mapping.txt`, supply
its absolute path so class/method names can be resolved:
```bash
rea inspect-android-class input/target.apk a.b --mapping-path /abs/path/mapping.txt --json
```

## 4. Connect a device for install/runtime testing

`adb` is installed and working, but `adb devices` currently shows none. To test
on hardware:
```bash
adb devices
adb install -r android-reverse-engineering/builds/app-debug.apk
```
An emulator was intentionally **not** installed (resource limits: 2 vCPU,
~6 GiB free RAM, no swap). If you want one, that is a separate, heavier setup
requiring approval.

## 5. Approve production release signing (only if needed)

The release APK exists as `builds/app-release-unsigned.apk`. No production key
was generated or stored. Signing/publishing requires your explicit approval and
a secure key source.

## 6. Optional dynamic analysis

Frida was not installed (npm skipped its optional native install script) and no
dynamic/instrumentation provider is configured. Dynamic analysis is outside the
current static-only scope and would require separate authorization.

## 7. Optional native-binary analysis

REA's native engines (Ghidra/IDA/Kuna) are not configured. They are unnecessary
for JADX/Apktool-based Android analysis but can be added later if native `.so`
analysis becomes necessary.

## 8. Update procedure

```bash
npm install -g rea-agents@latest
rea setup --client opencode --dry-run --json   # review
rea setup --client opencode --yes --json        # apply after review
```
Backups are created under `~/.config/opencode/` before each change.
