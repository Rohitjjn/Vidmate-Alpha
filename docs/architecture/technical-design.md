# Technical Design — VIDMATE ALPHA

## Goals

A clean-room Android media app that keeps the useful parts of VidMate's feature
set (download manager, browser-assisted link capture, local media, privacy vault,
playback) without login, ads, tracking, remote code loading, or unauthorized
stream extraction.

## Module layout

```
:app                  Compose UI, navigation, Application wiring
:core:common          Platform model, link resolution, file names, M3U parsing
:core:designsystem    Material 3 theme and typography
:core:security        PBKDF2 PIN, Keystore AES-GCM, encrypted vault repository
:core:download        Persisted queue, HTTP Range downloader, resume engine
```

Dependency direction is one-way: `:app` → `:core:*`; core modules never depend on
`:app`. `:core:common` is a pure Kotlin/JVM module and is unit-tested on the JVM.

## Runtime topology

```
MainActivity (Compose)
  AppRoot ── HomeScreen ── PlatformResolver ── capability report
          ├─ DownloadsScreen ── DownloadEngine.state (StateFlow)
          ├─ LibraryScreen (roadmap placeholder)
          ├─ VaultScreen ── PinStore + VaultRepository
          └─ SettingsScreen

VidMateAlphaApp
  ├─ PlatformResolver (stateless)
  ├─ DownloadEngine(FileDownloadStore, filesDir/downloads)
  └─ FileVaultRepository(filesDir/vault) + PinStore
```

## Download pipeline

1. **Resolve** — `PlatformResolver` validates the URL, maps known hosts, and
   returns a `LinkResolution` with an honest `DownloadCapability`. Progressive
   media extensions on unknown hosts are `Available`; platform links are
   `RequiresAuthorizedIntegration`.
2. **Enqueue** — `DownloadEngine.enqueue` writes a `QUEUED` task through
   `DownloadStore`, then schedules work on a semaphore-limited dispatcher.
3. **Fetch** — `RangeDownloader` sends `GET` with `Range: bytes=<offset>-` when a
   `.part` file exists. A `206` appends; a `200` restarts from zero; a `416`
   with a complete file finalizes. Progress is reported per chunk.
4. **Finalize** — bytes land in `<id>.part`, then are renamed to the sanitized
   file name. Task status becomes `COMPLETED` with `totalBytes` and `filePath`.
5. **Persist** — `FileDownloadStore` rewrites the JSON task list atomically
   (`tasks.json.tmp` → `tasks.json`). Persistence on pause/cancel/failure runs in
   `NonCancellable` context.
6. **Restore** — on startup, `DownloadEngine.restore()` loads persisted tasks and
   demotes `DOWNLOADING`/`QUEUED` to `PAUSED` so nothing resumes implicitly.

State flow: `QUEUED → DOWNLOADING → COMPLETED | FAILED | PAUSED | CANCELED`.
Resume from `PAUSED`/`FAILED`/`CANCELED` re-enqueues. `remove()` deletes the
partial and final files, then drops the task.

## Security model

- **PIN**: PBKDF2-HMAC-SHA256, 120,000 iterations, 256-bit output, 16-byte random
  salt. Only salt/hash/iterations are stored in `SharedPreferences`; comparison
  is constant-time (`MessageDigest.isEqual`).
- **Vault data**: AES/GCM/NoPadding with a non-exportable Android Keystore key
  (`vidmate_alpha_vault_v1`). Payload layout is `12-byte IV || ciphertext+tag`.
- **Storage**: app-private `filesDir/vault`, one `.enc` file per entry, atomic
  temp-file rename, IDs constrained to `[A-Za-z0-9_-]{1,128}`.
- **Backup**: `allowBackup=false` plus explicit `dataExtractionRules` and
  `fullBackupContent` exclusions, so vault material never leaves the device via
  backup or device transfer.
- **Network**: `usesCleartextTraffic=false`; permissions limited to `INTERNET`
  and `ACCESS_NETWORK_STATE`.

## State and concurrency

- UI observes `StateFlow<List<DownloadTask>>` via `collectAsState`.
- Engine mutations are serialized by a `Mutex`; downloads use a `Semaphore` for
  concurrency and a dedicated `Dispatchers.IO` scope.
- `FileDownloadStore` lazily loads once and serializes all reads/writes through
  its own `Mutex`.

## Platform adapter policy

Adapters expose capability, not streams:

- `Available` — direct progressive media only.
- `RequiresAuthorizedIntegration` — YouTube, Instagram, Facebook, X, Pinterest,
  Vimeo, Dailymotion, Reddit, Snapchat, ShareChat, Moj.
- `Limited` — reserved for future provider-declared variants.
- `Unsupported` — unknown non-media hosts and malformed input.

No adapter fabricates qualities, bypasses signatures/DRM, or scrapes private
content.

## Testing

- `:core:common` — resolver, sanitizer, M3U parser (JVM).
- `:core:security` — PIN hash/verify (JVM; Keystore repository is device-only).
- `:core:download` — Range semantics against MockWebServer, store round-trips,
  engine completion and restore behavior (Robolectric-free JVM tests).
- `:app` — compile + lint in CI; instrumented UI tests pending a device.

## Build configuration

Gradle 8.13, AGP 8.13.2, Kotlin 2.3.21, JDK 21, Compose BOM 2025.09.01,
compileSdk/targetSdk 36, minSdk 24. Version catalog pins are deliberate: newer
Compose BOMs require AGP 9.x. `-Xmx1536m`, parallel off, build cache on.

## Deliberate exclusions

Login, ads/attribution, FCM, hotfix/remote code, app-store promos,
coins/tasks/lottery, game center, WhatsApp tooling, torrent client (v1), and all
copied VidMate assets or native codecs.
