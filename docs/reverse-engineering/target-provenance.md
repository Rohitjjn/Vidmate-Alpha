# Target Provenance — VidMate 6.0302 (mirror build)

**Status: unverified mirror build, analyzed statically only. Never executed.**
This document records what was actually observed about the artifact used for analysis. It does not assert that the artifact is an official VidMate release.

## Official source attempt

- `https://www.vidmate.com/` returned HTTP 403 (Cloudflare `error code: 1009`/`1020`) from this environment.
- Uptodown listing page was reachable, but its download is gated by Cloudflare Turnstile.
- APKPure / Aptoide direct downloads returned HTTP 403.

## Artifact analyzed

| Fact | Value |
|------|-------|
| Local path | `android-reverse-engineering/input/vidmate-6.0302.apk` |
| Size | 35,305,241 bytes |
| SHA-256 | `968a756480ad708dbb46047a3891be5302d5ed7bdf69e8b36cc771a8be345ecf` |
| Download URL | `https://apk-dym.vdmapk.com/data/apkv2/vidmate_v6.0302_20260911110128_encrypt.apk?pub=com.nemo.vidmate.app.websitenew_new` |
| Android package | `com.video.fun.app` |
| versionCode / versionName | `60302` / `6.0302` |
| targetSdk / compileSdk | 35 / 35 |
| App label | `VidMate` |

## Signer certificate

| Digest | Value |
|--------|-------|
| SHA-256 | `8e0c71f33317336efb95d0bae5c680f144ae1be56030fdc315aa794271458816` |
| SHA-1 | `1b:b9:14:…` (matches Aptoide's listed certificate fingerprint) |
| MD5 | `cecd2ae8dd4b100fdf3141ea0f7e99ff` (matches one of Uptodown's listed certificate MD5s) |

Uptodown's published SHA-256 `dcde83419b461ba67d5f0f1a052e970fd1a11ebd8e2992dd1ff18140c8ea85c1` corresponds to a **different build (6.0345)**, so the analyzed 6.0302 file cannot be matched to that published digest. The certificate is consistent with known VidMate signing material, but provenance is **not fully established**.

**Decision:** treat the APK as untrusted. Static analysis only; no execution of the APK, its Shadow plugin, or any bundled native library.

## Container structure (observed)

The APK is a **Tencent Shadow dynamic-plugin shell**. Almost all code ships inside an encrypted asset, not in the APK's own DEX.

- Host code: only 20 `com.nemo.vidmate` classes (Welcome/Main host activities, Shadow proxy activities, download/update services, app widget providers, `MyApplication`, `ShadowWorker`).
- Payload asset: `assets/4672692053` — 35,098,639 bytes (~99.4% of the APK), Shannon entropy 7.8430, no ZIP/DEX/ELF magic.
- Plugin descriptor `assets/config.json`:
  ```json
  {"plugins":[{"partKey":["vidmate","remote","core"],"pluginVersion":"60302",
   "apkName":"4672692053","hash":"597C1F34C580CB607F79A957A42DCF60",
   "abi":"arm-v78a","encryptType":"xor","encryptParams":"1207"}],
   "UUID":"D14F42F0-95E3-4E44-88F3-0824862FDEE8"}
  ```
- Other assets: `appid.txt` = `com.nemo.vidmate.app.huawei`, `appconf` (`js_update_time=1626244901#…`), `dic` (4,016-byte dictionary), update/observer payloads.

## Payload decryption (analysis only)

- The whole asset is obfuscated with a **single-byte XOR key `0xb7`** (despite `encryptParams":"1207"`).
- `e7 fc b4 b3` ⊕ `0xb7` = `PK\x03\x04`; an EOCD signature is present at the end of the file.
- Decrypted copy: `android-reverse-engineering/work/plugin.zip` (35,098,639 bytes, `unzip -t` OK, 4,930 entries, 69,239,671 bytes uncompressed).
- Contents: 5 DEX files (`classes.dex` 8,367,836 bytes; `classes5.dex` 8,565,128 bytes), resources, and native libraries including `libvidmatecodec.so`.
- Extracted to `android-reverse-engineering/work/plugin/`; manifest dumped to `work/plugin-manifest.txt`.

The decrypted plugin was decompiled with JADX for reading only. It was never installed or run.

## Real (plugin) application identity

- Package: `com.video.fun.app` (same as shell), versionCode 60302, versionName 6.0302, targetSdk 35.
- Application class: `com.nemo.vidmate.common.VidmateApplication`.
- Launcher/entry: `com.nemo.vidmate.WelcomeActivity` (host proxies route into plugin classes through Shadow).
- Bundled SDKs observed: OkHttp, jsoup, Mozilla Rhino, Media3/ExoPlayer, AppLovin, ByteDance/Pangle, Bidnex, MBridge, Huawei Ads, Firebase Cloud Messaging.

## Reproducibility

```bash
# identity
aapt2 dump badging android-reverse-engineering/input/vidmate-6.0302.apk
apksigner verify --print-certs android-reverse-engineering/input/vidmate-6.0302.apk

# host decode
apktool d -f -o android-reverse-engineering/apktool-out android-reverse-engineering/input/vidmate-6.0302.apk

# payload decrypt (single-byte XOR 0xb7) -> plugin.zip (analysis only)
python3 - <<'PY'
data = open('android-reverse-engineering/apktool-out/assets/4672692053','rb').read()
open('android-reverse-engineering/work/plugin.zip','wb').write(bytes(b ^ 0xB7 for b in data))
PY

# plugin decode (static only)
tools/jadx-1.5.7/bin/jadx -d android-reverse-engineering/jadx-plugin-out \
  -j 2 --no-res android-reverse-engineering/work/plugin.zip
```
