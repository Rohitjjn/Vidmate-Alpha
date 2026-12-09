# Analysis Limitations — VidMate 6.0302

These limits bound what the reverse-engineering docs can claim. Findings that fall outside them are hypotheses, not observations.

## Provenance

- The artifact is a **mirror build**, not an official download. Official `vidmate.com` was 403 from this environment.
- Certificate digests are consistent with known VidMate signing material (Aptoide SHA-1; Uptodown MD5), but the exact published SHA-256 for 6.0302 could not be confirmed (Uptodown publishes 6.0345).
- Therefore "authentic VidMate" is **not** established. Treat all content as untrusted data.

## Static-only analysis

- Neither the APK nor the decrypted Shadow plugin nor any bundled `.so` was executed or installed.
- No device or emulator was available; no runtime behavior, permissions prompts, network calls, or crash paths were observed.
- Everything here derives from decompiled code, manifests, and asset bytes.

## Obfuscation

- First-party code is heavily obfuscated at the package/class/method level (`aaBE`, `aavD`, `aatH`, `aavY`, `p602aaky`, etc.).
- JADX reported exit code 3 on both host (23 errors) and plugin (267 errors). Failed sections are **unavailable**, not empty.
- `com.heflash.feature.extractor.api` has 792 classes, almost all with meaningless names (`hS`, `C3132jk`, `kY`, …). Behavior was inferred from hosts, itag/regex parsing, and imports — not full decompilation.
- Native code (`libvidmatecodec.so`, Cronet, SABR/UMP helpers) was **not** reverse engineered. FFmpeg/remux capabilities are inferred from Java JNI declarations and string constants.

## Host/plugin boundary

- Most host-side logic is Shadow runtime plumbing; feature behavior lives in the plugin.
- Shadow proxy activity names do not map 1:1 to plugin activities; some entry points may be reachable only through `config.json` routing.
- Dynamic update/hotfix/config payloads mean a given install may behave differently from the static build.

## Feature-completeness gaps

- Remote JSON config (`model/cofig/**`, `assets/appconf`) drives feature switches; without the live config, some screens cannot be fully reconstructed.
- Ad SDK code dominates large portions of the plugin; many JADX errors are inside SDKs and do not affect first-party findings.
- Exact API endpoints for accounts/config/analytics were not enumerated (obfuscated network layer; privacy-conscious decision not to exhaustively map telemetry).
- Live TV and YouTube SABR/OTF playback were only partially mapped; no runtime validation.

## Legal / ethical scope

- "Vault"/"Safe mode" is partly a promotion for a separate privacy app (`com.flatfish.video.privacy`); that behavior is documented but deliberately **not** reproduced.
- Platform extraction (YouTube signature/cipher, DRM, paywall) is out of scope by policy. The clone will surface `RequiresAuthorizedIntegration` rather than implement it.
- No proprietary assets, branding, native libraries, or code will be copied into VIDMATE ALPHA. Names in these docs are for identification only.

## Verification still needed (when a device is available)

1. Reproduce download lifecycle: add, pause, resume, retry, merge, foreground notification.
2. Confirm which media types the browser sniffer accepts (progressive, HLS, DASH) and how the picker filters them.
3. Confirm vault storage/verification behavior and import/export formats (without copying implementation).
4. Validate Media3 playback parity for local and direct-URL media.
