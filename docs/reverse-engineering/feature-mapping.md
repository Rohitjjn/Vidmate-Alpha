# Feature Mapping — VidMate 6.0302 → VIDMATE ALPHA

Every row is grounded in static evidence from `jadx-plugin-out/sources` (paths cited). "Decision" is what VIDMATE ALPHA will do, not what VidMate does.

Status values: `NOT STARTED`, `INVESTIGATING`, `IMPLEMENTED`, `TESTED`, `BLOCKED`.

## Core media pipeline

| VidMate capability | Static evidence | VIDMATE ALPHA decision | Status |
|---|---|---|---|
| Paste/enter a URL, detect media | `browser/PageBrowserJS.java`, `browser/getvideo/VideoGetInfoClient.java` | URL input + link resolver with honest capability results | NOT STARTED |
| In-app browser with media sniffing | `PageBrowserJS` (`shouldInterceptRequest`, `onConsoleMessage`), `WebViewE` | WebView browser + request observation; no extraction of protected streams | NOT STARTED |
| Pick quality/format before download | `browser/PlayListSelectDownloadActivity`, `VideoGetInfoClient` | Quality picker fed only by provider-declared variants | NOT STARTED |
| Multi-part/segmented download | `download/VideoTask.java` (`MTDownloadPart`, `DownloadingPartList`) | OkHttp parallel range download with part map | NOT STARTED |
| Pause/resume/retry, wait-for-Wi-Fi | `VideoTask` states, `IDownloadInf.pauseTask/resume/continueTask`, `hasRetryTotalTimes` | Room/DataStore task persistence + resume + retry + network policy | NOT STARTED |
| Background downloads + notification | `download/service/DownloadService` (foreground service) | Foreground `DownloadService` with progress notification | NOT STARTED |
| Multi-process download control | `IDownloadInf` AIDL, `ProcessScopeInfo`, `com.nemo.vidmate.processes` | Single-process first; document multi-process as roadmap | NOT STARTED |
| HLS/m3u8 segmented download | `isVM3U8`, `canVM3u8Play`, `mergeM3U8` | HLS downloader + local playlist; independent remux only where lawful | NOT STARTED |
| Separate audio/video tracks + merge | `needMerge()`, `#url_audio`, `combineM4vM4aToMp4` | Download tracks separately, mux with Media3 Transformer/FFmpeg if license-cleared | NOT STARTED |
| Audio extraction (m4a→mp3) | `VidmateCodec.convertM4aToMp3`, `convertVideo2Mp3` | Optional audio-only export via Media3 Transformer | NOT STARTED |
| Watermark/convert extras | `VidmateCodec.addWaterMark*`, `executeFFmpeg` | Out of scope (not core value; adds native/codec risk) | NOT STARTED |
| Torrent/BT downloads | `Torrent`, `TorrentMetaInfo`, `BencodeFileItem`, `getBtTaskCount` | Out of scope for v1; keep model extensible | NOT STARTED |
| Playback of downloads | `media/player/activity/NewPlayerActivity` | Media3 player for local files | NOT STARTED |
| Online playback | `media/player/online/OnlinePlayerActivity` (Media3) | Media3 player for direct/HLS/DASH URLs | NOT STARTED |
| Background audio playback | `vplayer/watch/service/MainPlayer` (`CompactShadowService`) | Media3 `MediaSessionService` | NOT STARTED |
| Live TV | `vplayer/core/ytlive/**`, `YtLiveTagEntry`, OTF/SABR metadata | Investigate generic HLS live; no YouTube live extraction | INVESTIGATING |

## Library / organization

| VidMate capability | Static evidence | Decision | Status |
|---|---|---|---|
| Download history / my files | `ui/download/MyFilesActivity`, `DownloadProviderImpl` | Downloads tab backed by task store + MediaStore import | NOT STARTED |
| Local video/music browsing | `media/local/**` (`LocalVideoActivity`, `LocalMusicActivity`, scan caches) | MediaStore-backed library with filters | NOT STARTED |
| Favorites / watch history | `vidmate/favhis/**`, `model` favorites | Local favorites + history (DataStore/Room) | NOT STARTED |
| Playlists | `playlist/**`, `local_video/col/PlaylistConfig` | Local playlists + queue | NOT STARTED |
| Search within library | `ui/**` search screens (obfuscated adapters) | Local search over library + tasks | NOT STARTED |

## Private media / vault

| VidMate capability | Static evidence | Decision | Status |
|---|---|---|---|
| Private video library | `media/local/privatevideo/PrivateVideoActivity`, `PrivateVideoImport/Export/VerifyActivity`, `PrivacyScanCache` | Real local vault: app-private storage, PIN + Keystore AES-GCM | NOT STARTED |
| "Safe mode" gate | `ui/safe/SafeModeActivity` ("Not available in current region.") | Do not replicate regional gate; vault is always available locally | N/A |
| Vault app upsell | `model/cofig/PrivateApp` (promotes `com.flatfish.video.privacy` via `apk-dym.hillo.app`) | Explicitly excluded (no cross-app install promos) | EXCLUDED |

## Account / monetization (excluded)

| VidMate capability | Static evidence | Decision |
|---|---|---|
| Login / accounts | `account/LoginActivity`, `LoginJavaScriptBridge`, `model/user/UserInfo` | EXCLUDED — no login |
| Ads (rewarded/interstitial/splash) | `model/ad/**`, `providers/IFullScreenAdProvider`, SDKs (AppLovin, Pangle, Bidnex, MBridge, Huawei, InMobi) | EXCLUDED — no ad SDKs |
| Coins / daily tasks / lottery / treasure hunt | `com/nemo/{coin_farm,daily_task,lottery_draw,treasure_hunt,snowball,fission_pull}` | EXCLUDED |
| Game center / game guide | `com/nemo/{game_center,game_guide,game_operation}`, `model/ad/gamebox` | EXCLUDED |
| App store / APK install promos | `appstore/**`, `REQUEST_INSTALL_PACKAGES`, `PrivateApp.apk` URLs | EXCLUDED |
| WhatsApp status saver / shorts / comments | `com.nemo/{shorts,comments}`, widgets | EXCLUDED |
| Analytics / attribution | `repo/ut/**`, `ACCESS_ADSERVICES_*`, `data_collection` | EXCLUDED — privacy-first, no telemetry |
| Push / FCM | `pushmsg/**`, `fcm_guide`, `firebase-messaging` | EXCLUDED |
| Hotfix / dynamic config | `hotfix/**`, `model/cofig/**`, `jsservice` | Not replicated; our config is local/static |

## Platform support policy

VidMate's extractor is YouTube/InnerTube-centric (`com.heflash.feature.extractor` hosts: `www.youtube.com`, `youtubei.googleapis.com`, `redirector.googlevideo.com`) plus generic web sniffing.

VIDMATE ALPHA will:
- Support **direct/progressive, HLS, DASH** URLs the user is authorized to access.
- Provide per-platform adapters that return `Available`, `RequiresAuthorizedIntegration`, `Limited`, or `Unsupported` — never fabricated qualities.
- **Not** bypass DRM, signatures, tokens, paywalls, or platform terms (YouTube included).

See `docs/architecture/platform-capability-matrix.md` for the per-platform table.

## Anti-features (must not appear)

Login, ads, analytics, cross-app install prompts, WhatsApp tooling, app store, coins/referrals, gamification, push, hotfix/remote code, bundled proprietary native codecs, copied assets/branding.
