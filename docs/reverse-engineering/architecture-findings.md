# Architecture Findings — VidMate 6.0302

Evidence: JADX output in `android-reverse-engineering/jadx-plugin-out/sources/` and `work/plugin-manifest.txt`.
All findings are **static observations** from the shipped artifact. Nothing was executed.

## 1. Layering

```
Host APK (Tencent Shadow shell)
├── host activities / proxy activities / update service / widget providers
├── assets/config.json  →  encrypted plugin asset
└── Shadow runtime  →  loads plugin classes into proxied activities

Plugin APK (real app, package com.video.fun.app)
├── com.nemo.vidmate            first-party feature code (925 classes)
├── com.nemo.*                  feature modules (download, local media, webview, hotfix, etc.)
├── com.heflash.feature.extractor  YouTube extraction engine (792 api classes)
├── androidx.media3             playback (ExoPlayer)
├── obfuscated packages (aaBE, aavD, aatH, aavY, …)  config, network, storage, DI
└── ad SDKs (AppLovin, Pangle, Bidnex, MBridge, Huawei, InMobi)
```

- `com.nemo.vidmate.common.VidmateApplication` extends `com.nemo.vidmate.common.a`, which delegates lifecycle to an obfuscated singleton (`aaGL.a.aa()`), typical of the plugin runtime.
- Cross-process download control uses AIDL: `com.nemo.vidmate.download.service.IDownloadInf` (methods `addTask`, `continueTask`, `pauseTask`, `resume`, `pauseAll`, `resumeAll`, `getTaskList`, torrents, `registerCallback`, `restartApp`).
- `DownloadService` and `MainPlayer` extend `CompactShadowService`, i.e. they run as plugin services behind the Shadow runtime.

## 2. Download architecture

Core model: `com.nemo.vidmate.download.VideoTask` (Parcelable, cloneable), with nested part types.

**State machines observed**

| Field | States |
|-------|--------|
| `mState` (`aaab`) | PENDING, DOWNLOADING, CANCELED, PAUSE, WAIT_WIFI, DONE, FAILURE |
| `mCombinState` (`aaaa`) | NONE, AUDIO_DOWNLOADING, COMBINING, … |
| `mAnalyzeState` (`aaa`) | NONE, ANALYZING, ANALYZE_FAILED, ANALYZED, ANALYZE_CANCEL |

**Capabilities encoded in the model**

- Multi-part segmented transfer: `DownloadingPartList` of `MTDownloadPart` (`byte_start`, `byte_count`, per-part progress; `MTVideoTask.aadA()` sums part progress).
- Resume/retry: persisted tasks, `hasRetryTotalTimes`, `continueTask`, `pauseTask`/`resume`, `WAIT_WIFI`.
- Adaptive/segmented m3u8: `canVM3u8Play` flips true once ≥2 local `.ts`/`.mp4` parts exist; `isVM3U8()`.
- Separate audio track: `#url_audio`, `getAudioFilePath`, `mAudioSize`; `needMerge()` gates A/V combination.
- YouTube SABR method: `isSabrDownloadMethod()` (`downloadMethod == 1`), plus SABR-specific exceptions (`SabrCopyFileException`, `SabrCreateFileException`, `SabrIOException`, …).
- Torrent/BT: `Torrent`, `TorrentMetaInfo`, `TorrentStateParcel`, `BencodeFileItem`, `getBtTaskCount`.
- Playback progress bookkeeping: `mPlayedTo`, `isPlayed()`.

**Post-processing**

`download/service/CombinTask.java` dispatches to native `com.nemo.vidmate.VidmateCodec` (`libvidmatecodec.so`):

- `mergeM3U8(src, dst, token)` — concatenate/remux HLS segments.
- `combineM4vM4aToMp4(video, audio, out, token)` — mux separate video+audio; uses `runFFprobe` (`ffprobe -show_format -print_format json`).
- `convertM4aToMp3`, `convertVideo2Mp3` — audio extraction.
- `executeFFmpeg(args, …)`, `addWaterMark`, `addWaterMarkGif`.
- State codes: INIT=1, CONVERTING=2, FINISH=3, COMBINING=4, ABORT=5, WORKING=6, ERROR=-1.

**Our implementation note:** do not reuse or ship `libvidmatecodec.so`. Implement equivalent behavior independently (Media3 Transformer / bundled FFmpeg with license review) or defer merging.

## 3. Browser / sniffing architecture

- `browser/PageBrowserJS.java`: custom `WebView` client with `onConsoleMessage`, `shouldInterceptRequest` (both legacy and `WebResourceRequest`), JS dialogs, downloads, SSL handling, and a JS/bridge layer.
- `browser/WebViewE.java`: `WebView` subclass for scroll/overscroll behavior.
- `browser/getvideo/VideoGetInfoClient.java`: bottom-sheet/dialog controller that inspects the page, shows detected media and download options, and hands off to `DownloadingStatusActivity`.
- `browser/getvideo/aaa.java` (DownloadComponentImpl): observes download task counts.
- Supporting flows: `PlayListGetInfoClient`, `PlayListSelectDownloadActivity`, `DownloadingStatusActivity`, `BrowserCommand`.
- This is a **generic web media sniffer** (intercept requests + JS console) plus a **YouTube-specific extractor**, not a per-platform extractor farm.

## 4. YouTube extraction

- `com.heflash.feature.extractor.api` holds 792 classes, mostly obfuscated (`hS`, `C3132jk`, `kE`, `nY`, …). Only `api/R.java` has a readable name.
- Network hosts observed inside the extractor: `www.youtube.com` (48 string occurrences), `youtubei.googleapis.com` (16), `redirector.googlevideo.com` (1). No Facebook/Instagram/TikTok/etc. hosts appear.
- `media/player/preload/parser/IYouTubeUrlParser.java` defines legacy itag constants 17/18/22/36/82/83/84 and regexes that recover `googlevideo` URLs out of URL-encoded player responses.
- `StringYouTubeUrlParser` / `StrategyYouTubeUrlParser` / `AbsYouTubeUrlParser` decode `url%3D…googlevideo…itag%3D…` strings.
- Therefore: extraction is YouTube/InnerTube-centric, with signature/stream handling inside heavily obfuscated code and (likely) native/JS helpers.

**Our policy:** do not reproduce YouTube stream extraction/signature handling. Adapter reports `RequiresAuthorizedIntegration` / `Unsupported` for YouTube and other DRM/auth-gated sources.

## 5. Playback architecture

- UI: `media/player/activity/NewPlayerActivity` (local/offline), `media/player/online/OnlinePlayerActivity` (online), scenes in `com.nemo.vidmate.player` (`VideoDetailScene`, `VideoMiniScene`, `IMusicScene`, `YtbMusicScene`, `AnalysedScene`).
- Engine: `androidx.media3` ExoPlayer (`ExoPlaybackException`, `PlaybackParameters` imported by `OnlinePlayerActivity`).
- Background/notification playback: `vplayer/watch/service/MainPlayer extends CompactShadowService`, with binder and play queue.
- Custom data sources: `vplayer/core/datasource/{FileDataSourceX,ContentDataSourceX}`, `DuplicationCronetDataSource` (Cronet-based network stack), plus SABR/OTF/live metadata types (`ITagVersionEntry`, `OtfTagEntry`, `YtLiveTagEntry`, `StreamInfoExtras`) and error taxonomy (`NeedRedirectException`, `RetryException`, `UpdateConfigException`, …).
- Live/YouTube-specific handling is part of the same obfuscated stack; our player will use Media3 for generic HTTP/HLS/DASH/progressive playback only.

## 6. Local media, private video, "safe mode"

- Local media browsing uses `com.nemo.vidmate.media.local.*`: `LocalVideoActivity`, `LocalMusicActivity`, scan caches (`VideoScanCache`, `MusicScanCache`, `PrivacyScanCache`), sorters and choice-list adapters.
- Private video: `media/local/privatevideo/PrivateVideoActivity` plus `PrivateVideoImportActivity`, `PrivateVideoExportActivity`, `PrivateVideoVerifyActivity` — an on-device private library with verification and import/export.
- `ui/safe/SafeModeActivity`: a **regional gate screen** ("Not available in current region."); after a multi-tap sequence it simply opens `MainActivity`. It is not a cryptographic vault.
- `model/cofig/PrivateApp.java` describes a *promoted separate app* ("Video Vault", package `com.flatfish.video.privacy`, download via `apk-dym.hillo.app/...cal_vid_release…`). In other words, VidMate's "vault" is partly a private local library and partly an **external app lead-gen**.

**Our implementation:** build a real local vault (PBKDF2 PIN + Android Keystore AES-GCM + app-private storage). Do not copy the lead-gen behavior, package names, or assets.

## 7. Module map (first-party, observed)

Feature-bearing modules under `com/nemo`:
`download`, `local_video`, `local_music`, `playlist`, `webview`, `hotfix`, `jsservice`, `kvstorage`, `database`, `router`, `source`, `permission_impl`/`permission_interface`, `host_bridge`, `lifenode` (DI/Koin), `ytbchannel`, `ytbchannel_col`, `widgets`, `share`, `shortcut`, `app_widget`, `app_notifycation`.

Business/gamification modules to exclude:
`cash_diversion`, `cash_pkg_checker`, `cash_user_interface`, `coin_farm`, `daily_task`, `treasure_hunt`, `snowball`, `lottery_draw`, `fission_pull`, `game_center`, `game_guide`, `game_operation`, `marketingvideo`, `shorts`, `comments`, `clean`, `suspect_checker`, `data_collection`.

## 8. Observed hosts (static strings, first-party code)

`www.youtube.com`, `youtubei.googleapis.com`, `redirector.googlevideo.com`, `i.ytimg.com`, `i4.ytimg.com`, `lh3.googleusercontent.com`,
`img.vidmatefilm.org`, `feedback.vidmatefilm.org`, `vdm-sg.oss-ap-southeast-1.aliyuncs.com`, `static-res.playit2019.com`,
`v.starhalo.mobi`, `getvdm1.com`, `apk-dym.hillo.app`, `apk-dym.9appsinstall.com`, `www.9appsappstore.com`,
`sharevideo1/2/3.com`, `sharemusic1.com`, `sharetv1.com`, `sharemovie1.com`.

These are observations, not endorsements. No first-party REST base URL is cleanly visible: config/network layers are obfuscated (`aaBE`, `aavD`, `aatH`, `aavY`) and driven by remote JSON config (`model/cofig/**`).
