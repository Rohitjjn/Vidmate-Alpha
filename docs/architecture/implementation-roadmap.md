# Implementation Roadmap — VIDMATE ALPHA

Status: `DONE` · `IN PROGRESS` · `PLANNED` · `BLOCKED`

## Phase 0 — Evidence and environment (DONE)

- [x] Install JDK 21, Android SDK 36, build-tools 36, Gradle 8.13.
- [x] Register and verify REA MCP; JADX + Apktool toolchain.
- [x] Acquire VidMate 6.0302, record hashes and signer certificate.
- [x] Decode host APK; identify Tencent Shadow container.
- [x] Decrypt the Shadow plugin payload (XOR `0xb7`) for static analysis.
- [x] Decompile host + plugin; inventory first-party packages and hosts.
- [x] Write evidence docs: provenance, architecture, feature mapping, limits.

## Phase 1 — Foundation (DONE)

- [x] Multi-module Gradle build with version catalog.
- [x] `:core:common`: platform model, resolver, sanitizer, M3U parser, tests.
- [x] `:core:designsystem`: Material 3 theme.
- [x] `:core:security`: PBKDF2 PIN, Keystore AES-GCM, vault repository.
- [x] `:core:download`: Range downloader, JSON store, persisted engine, tests.
- [x] `:app`: Application, Compose shell, Home/Downloads/Library/Vault/Settings.
- [x] Debug build + unit tests + Android Lint green.

## Phase 2 — Download UX hardening (IN PROGRESS)

- [ ] Foreground service with progress notification and cancel/pause actions.
- [ ] Wi-Fi-only queue state (VidMate `WAIT_WIFI`) and network callbacks.
- [ ] Retry/backoff policy and per-task error surfaces.
- [ ] Storage check before enqueue; low-space failure state.
- [ ] HLS/DASH download via Media3 `DownloadManager` (user-authorized media).
- [ ] A/V merge and audio export with licence-cleared tooling.
- [ ] SAF import/export for completed files.

## Phase 3 — Library and playback (PLANNED)

- [ ] MediaStore-backed local video/music scanning.
- [ ] Media3 ExoPlayer screens: local, direct-HLS/DASH, background audio.
- [ ] Playlists, favorites, watch history (local only).
- [ ] Search across library and downloads.
- [ ] Download-to-library indexing with MediaStore metadata.

## Phase 4 — Privacy vault (IN PROGRESS)

- [x] PIN create/verify and lock flow.
- [x] Encrypted note storage demo.
- [ ] Private video import/export through SAF.
- [ ] Thumbnail generation without plaintext leaks.
- [ ] Auto-lock, PIN change, and brute-force rate limiting.
- [ ] Encryption-at-rest migration and key invalidation handling.

## Phase 5 — Browser-assisted capture (PLANNED)

- [ ] In-app WebView with URL bar and download interception.
- [ ] Direct media sniffing (observe requests; no protected streams).
- [ ] Provider-declared variants only; explicit authorization states.
- [ ] Link sharing intent filter (`ACTION_SEND`) into the resolver.

## Phase 6 — Quality, CI, release (IN PROGRESS)

- [x] GitHub Actions workflow: tests, lint, debug APK artifact.
- [x] Exclusion audit script for ads/login/coin dependencies.
- [ ] Instrumented tests on a device/emulator.
- [ ] Baseline profiles and startup tracing.
- [ ] Release signing (requires explicit approval and key custody).
- [ ] F-Droid-style reproducible build notes and dependency licence audit.

## Blockers

- No emulator/device in the current environment → runtime verification pending.
- No release keystore → release builds stay unsigned until approved.
- Mirror APK provenance remains unverified; analysis is static-only.
- Extractors and network layer of the original are obfuscated; platform
  behavior beyond observed evidence is documented as unknown.

## Non-goals

Login/accounts, ads, analytics, push, remote code/hotfix, app-store promos,
coins/tasks/lottery, game center, WhatsApp tools, torrent client (v1), and any
reuse of VidMate assets or native codecs.
