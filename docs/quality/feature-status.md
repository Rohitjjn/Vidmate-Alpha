# VIDMATE ALPHA — Feature Status

Legend: `NOT STARTED` · `INVESTIGATING` · `IN_PROGRESS` · `IMPLEMENTED` · `TESTED` · `VERIFIED` · `BLOCKED` · `EXCLUDED`

Updated after static analysis of VidMate 6.0302 (see `docs/reverse-engineering/`).

## Foundation

| Feature | Status | Evidence / notes |
|---|---|---|
| Gradle multi-module build | TESTED | `settings.gradle.kts`, 5 modules; `assembleDebug` + `lintDebug` green |
| Version catalog + AGP/Kotlin pins | IMPLEMENTED | Gradle 8.13, AGP 8.13.2, Kotlin 2.3.21, Compose BOM 2025.09.01 |
| `:core:common` platform model | IMPLEMENTED | `Models.kt`, `PlatformResolver.kt`, `M3uParser.kt`, `FileNameSanitizer.kt` + tests |
| `:core:designsystem` theme | IMPLEMENTED | `Theme.kt` (light/dark/dynamic) |
| `:core:security` PIN hashing | IMPLEMENTED | `PinHasher.kt` (PBKDF2-HMAC-SHA256, 120k, 256-bit, 16-byte salt) |
| `:core:security` vault crypto | IMPLEMENTED | `VaultCrypto.kt` Keystore AES-GCM; device-only verification pending |
| `:core:security` vault repository | IMPLEMENTED | `VaultRepository.kt` atomic encrypted files |
| `:core:download` engine | TESTED | Range downloader, JSON store, persisted engine + JVM tests |
| `:app` shell (Application/MainActivity/nav) | TESTED | Compose tabs: Home, Downloads, Library, Vault, Settings; debug APK builds |
| CI workflow | IMPLEMENTED | `.github/workflows/android-build.yml` |
| Exclusion audit script | IMPLEMENTED | `scripts/audit-exclusions.sh` (passing) |

## Media pipeline

| Feature | Status | Notes |
|---|---|---|
| Link resolution + capability honesty | IMPLEMENTED | `PlatformResolver` returns Available / RequiresAuthorizedIntegration / Limited / Unsupported |
| M3U parsing | IMPLEMENTED | `M3uParser` + tests |
| Browser (WebView) | NOT STARTED | VidMate uses custom WebView + JS bridge (`PageBrowserJS`) |
| Media sniffing | NOT STARTED | Will observe requests only; no protected-stream extraction |
| Quality picker | NOT STARTED | Fed only by provider-declared variants |
| Download queue + persistence | IMPLEMENTED | `DownloadEngine` + `FileDownloadStore` (atomic JSON) |
| Parallel/range download + resume | IMPLEMENTED | `RangeDownloader` (206 append, 200 restart, 416 finalize) |
| Foreground service + notification | NOT STARTED | Media3/`NotificationCompat` |
| HLS download | NOT STARTED | VidMate: `isVM3U8`, `canVM3u8Play`, `mergeM3U8` |
| A/V merge / mux | NOT STARTED | VidMate: native `libvidmatecodec.so`; we use independent tooling |
| Audio-only export | NOT STARTED | Optional, Media3 Transformer |
| Local playback | NOT STARTED | Media3 ExoPlayer |
| Online playback (direct/HLS/DASH) | NOT STARTED | Media3 ExoPlayer |
| Background audio playback | NOT STARTED | Media3 `MediaSessionService` |
| Live TV (generic HLS) | INVESTIGATING | VidMate live stack is YouTube OTF/SABR — out of scope for extraction |
| Torrent/BT | NOT STARTED | Out of scope v1; model stays extensible |

## Library

| Feature | Status | Notes |
|---|---|---|
| Downloads / My Files | IMPLEMENTED | Downloads tab backed by engine state |
| Local video library | NOT STARTED | MediaStore-backed |
| Local music library | NOT STARTED | MediaStore-backed |
| Favorites | NOT STARTED | DataStore/Room |
| Watch history | NOT STARTED | Local only |
| Playlists / queue | NOT STARTED | Local playlists |
| Search | NOT STARTED | Local search over library + tasks |

## Vault

| Feature | Status | Notes |
|---|---|---|
| Private video library | IN_PROGRESS | Encrypted note demo shipped; video import/export pending |
| PIN + Keystore encryption | IMPLEMENTED | PBKDF2 PIN, `PinStore`, AES-GCM repository |
| Import/export | NOT STARTED | SAF-based import/export |
| Regional gate / app upsell | EXCLUDED | VidMate's "safe mode" partly promotes `com.flatfish.video.privacy` |

## Excluded anti-features

`EXCLUDED`: login/accounts, ads (AppLovin/Pangle/Bidnex/MBridge/Huawei/InMobi), analytics/attribution, FCM push, hotfix/remote code, app-store/APK install promos, coins/daily tasks/lottery/treasure hunt, game center, shorts, comments, WhatsApp tooling, copied assets/native codecs.

## Platform policy

- Direct/HLS/DASH: supported where the user is authorized.
- YouTube and other DRM/auth-gated platforms: adapter returns `RequiresAuthorizedIntegration` / `Unsupported`; no signature/cipher/DRM bypass.
- No fabricated qualities or stream URLs.

## Blockers

- No Android device/emulator for runtime verification.
- No release signing key (release builds unsigned until approved).
- Mirror APK provenance not fully confirmed (cert consistent; exact build not published).
- Room/KSP deferred until a version pairing with Kotlin 2.3.21 is confirmed.
