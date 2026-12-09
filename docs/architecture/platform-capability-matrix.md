# Platform Capability Matrix — VIDMATE ALPHA

The adapters are intentionally conservative. They recognise links and report
what could lawfully be done; they never extract or fabricate streams.

| Source | Adapter status | Capability returned | Notes |
|---|---|---|---|
| Direct `http(s)` media (`.mp4`, `.mkv`, `.webm`, `.m4v`, `.mov`, `.mp3`, `.m4a`, `.aac`, `.flac`, `.wav`, `.ogg`, `.opus`) | Implemented | `Available` | Downloaded by the Range engine into app-private storage |
| Unknown host, non-media path | Implemented | `Unsupported` | No adapter registered |
| Malformed / non-HTTP URL | Implemented | `Unsupported` | Rejected before any network call |
| YouTube (`youtube.com`, `youtu.be`) | Implemented (recognise only) | `RequiresAuthorizedIntegration` | No InnerTube/SABR/OTF extraction, no signature or cipher bypass |
| Instagram | Implemented (recognise only) | `RequiresAuthorizedIntegration` | No scraping; private accounts never accessed |
| Facebook (`facebook.com`, `fb.watch`) | Implemented (recognise only) | `RequiresAuthorizedIntegration` | Permitted public media only |
| X / Twitter | Implemented (recognise only) | `RequiresAuthorizedIntegration` | Permitted media only |
| Pinterest | Implemented (recognise only) | `RequiresAuthorizedIntegration` | Permitted public media only |
| Vimeo | Implemented (recognise only) | `RequiresAuthorizedIntegration` | Respect uploader permissions |
| Dailymotion | Implemented (recognise only) | `RequiresAuthorizedIntegration` | Permitted media only |
| Reddit | Implemented (recognise only) | `RequiresAuthorizedIntegration` | Public permitted media only |
| Snapchat | Implemented (recognise only) | `RequiresAuthorizedIntegration` | Explicit creator permission only |
| ShareChat | Implemented (recognise only) | `RequiresAuthorizedIntegration` | Permitted public media only |
| Moj | Implemented (recognise only) | `RequiresAuthorizedIntegration` | Permitted public media only |
| HLS (`.m3u8`) / DASH (`.mpd`) | Planned | `Unsupported` today | Media3 download/playback planned; playlist URLs are not claimed as directly downloadable |
| Live TV (generic HLS) | Investigating | — | Original uses YouTube OTF/SABR; extraction stays out of scope |
| Torrent / BitTorrent | Not planned (v1) | — | Model remains extensible; no client shipped |

## Cross-cutting capabilities

| Capability | Status | Evidence |
|---|---|---|
| HTTP Range resume | Implemented | `RangeDownloader` + MockWebServer tests |
| Persisted queue | Implemented | `FileDownloadStore` atomic JSON |
| Pause / resume / cancel / remove | Implemented | `DownloadEngine` + Compose actions |
| Vault (PIN + Keystore AES-GCM) | Implemented | `:core:security`; device-only Keystore |
| Local media library | Planned | MediaStore integration |
| Local/direct playback | Planned | Media3 ExoPlayer dependency already present |
| Background audio | Planned | Media3 `MediaSessionService` |

## Capability vocabulary

- `Available` — the app can perform the action now, within the user's rights.
- `RequiresAuthorizedIntegration` — needs an authorized API or explicit
  permission; the app does not bypass it.
- `Limited` — partially supported with a stated reason (reserved).
- `Unsupported` — no lawful or implemented path.

## Policy invariants

1. No signature/cipher/DRM/authentication bypass.
2. No fabricated quality labels or invented stream URLs.
3. No private-account or restricted-content access.
4. Capability reports are shown to the user before any download action.
