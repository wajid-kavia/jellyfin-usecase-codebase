---
artifact_type: implementation_plan
plan_id: plan-playback-stats-overlay
title: Playback Stats Overlay for the Jellyfin Android TV video player
status: draft
revision: 1
approved_revision: null
approval:
  state: pending
execution:
  state: not_started
  executing_revision: null
risk_level: medium
plan_depth: standard
source_specs: []
primary_references:
  - "User request attachment: temp-attachments/orchestrator_user_input_20261126_142726_862880.txt (Playback Stats Overlay requirements and 5-step verification scenario)"
other_references:
  - app/src/main/java/org/jellyfin/androidtv/ui/playback/CustomPlaybackOverlayFragment.java
  - app/src/main/java/org/jellyfin/androidtv/ui/playback/PlaybackController.java
  - app/src/main/java/org/jellyfin/androidtv/ui/playback/VideoManager.java
  - app/src/main/java/org/jellyfin/androidtv/ui/playback/PlaybackManager.kt
  - app/src/main/java/org/jellyfin/androidtv/data/compat/StreamInfo.java
  - app/src/main/java/org/jellyfin/androidtv/ui/playback/overlay/CustomPlaybackTransportControlGlue.java
  - app/src/main/java/org/jellyfin/androidtv/ui/playback/overlay/SkipOverlayView.kt
  - app/src/main/java/org/jellyfin/androidtv/ui/playback/overlay/action/ZoomAction.kt
  - app/src/main/java/org/jellyfin/androidtv/ui/player/video/PlaybackInfoOverlay.kt
  - app/src/main/java/org/jellyfin/androidtv/preference/UserPreferences.kt
  - app/src/main/java/org/jellyfin/androidtv/ui/settings/screen/playback/SettingsPlaybackScreen.kt
  - app/src/main/res/layout/vlc_player_interface.xml
  - app/src/main/res/values/strings.xml
  - app/src/test/kotlin/ui/playback/VideoSpeedControllerTests.kt
dependencies: []
open_questions: []
acceptance_criteria:
  - id: AC-01
    text: "While a video plays in the default (legacy) player, pressing the remote INFO key shows a semi-transparent stats panel in the top-right corner; pressing it again hides it. The same toggle is available as a 'Playback stats' action in the player's options row."
  - id: AC-02
    text: "The panel shows four labelled groups. Playback: play method (direct play, direct stream or transcode), a plain-language transcode reason when transcoding, and container. Video: resolution (source and displayed when they differ), codec, frame rate, current and source bitrate, dynamic range. Audio: codec, channel layout, sample rate, bitrate, language of the selected track. Performance: seconds buffered ahead, total dropped frames, position and duration, estimated bandwidth."
  - id: AC-03
    text: "Values refresh about once per second while visible and reflect pause, seek and audio-track changes. Any unavailable value renders as a dash, never an error or the string 'null'. Values are formatted such as '8.2 Mbps' and '1920x1080'."
  - id: AC-04
    text: "Lowering Max streaming bitrate so the server transcodes makes the panel show Transcode with a plain-language reason."
  - id: AC-05
    text: "A new Playback settings entry 'Playback stats overlay' (checkbox, default off) controls whether the panel is shown automatically at the start of every video; the value survives leaving the player and restarting the app."
  - id: AC-06
    text: "The panel never takes focus or consumes keys other than INFO: seek bar, play/pause, options row and Back behave exactly as before while it is visible."
  - id: AC-07
    text: "When the panel is hidden or the player is closed no sampling coroutine runs and no stats work happens in the background."
  - id: AC-08
    text: "All user-visible text comes from strings.xml resources (labels, units patterns, reasons, settings entry)."
  - id: AC-09
    text: "Automated unit tests cover stats interpretation and formatting for normal data, missing data and the transcode case, and pass."
  - id: AC-10
    text: "The app still builds, and existing unit tests and lint checks still pass."
validation_strategy:
  - id: VAL-01
    validates: [AC-02, AC-03, AC-04, AC-08, AC-09]
    method: "./gradlew :app:testDebugUnitTest --tests 'org.jellyfin.androidtv.ui.playback.stats.*' passes with the new Kotest suites"
  - id: VAL-02
    validates: [AC-10]
    method: "./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug succeed; run detekt if the task exists (check './gradlew tasks --all' for detekt/ktlint) since detekt.yaml is at the repo root"
  - id: VAL-03
    validates: [AC-01, AC-02, AC-03, AC-06]
    method: "Emulator or Android TV device, legacy player, one account and one video: press INFO (adb shell input keyevent KEYCODE_INFO), compare values with the server's Dashboard > Playback or the item's media info, pause and seek, confirm seek bar, play/pause and Back unchanged"
  - id: VAL-04
    validates: [AC-04]
    method: "Settings > Playback > Advanced > Max streaming bitrate lowered; replay the video; panel shows Transcode and a reason matching the server's session transcode reason"
  - id: VAL-05
    validates: [AC-05]
    method: "Enable the setting, play a video (panel auto-visible), toggle it off with INFO, leave the player, replay (panel visible again because the setting governs the initial state), force-stop and relaunch the app and confirm the checkbox is still on; repeat with the setting off"
  - id: VAL-06
    validates: [AC-07]
    method: "Code inspection of PlaybackStatsController (job cancelled on hide, onStop and onDestroyView) plus logcat/debug counter showing no sampler ticks after hide"
steps:
  - id: STEP-01
    title: Add stats model, interpreter, formatter and strings
    agent: CodeWritingAgent
    container: app
    depends_on: []
    acceptance: [AC-02, AC-03, AC-04, AC-08]
    validation: [VAL-01, VAL-02]
    recovery: "New package only plus additive strings; delete app/src/main/java/org/jellyfin/androidtv/ui/playback/stats and the added strings to roll back."
    status: complete
  - id: STEP-02
    title: Add the persisted auto-show preference and Playback settings entry
    agent: CodeWritingAgent
    container: app
    depends_on: [STEP-01]
    acceptance: [AC-05, AC-08]
    validation: [VAL-02, VAL-05]
    recovery: "Revert UserPreferences.kt, SettingsPlaybackScreen.kt and the added strings; an unused SharedPreferences key is harmless."
    status: complete
  - id: STEP-03
    title: Add the on-demand stats sampler and controller
    agent: CodeWritingAgent
    container: app
    depends_on: [STEP-01]
    acceptance: [AC-03, AC-07]
    validation: [VAL-02, VAL-06]
    recovery: "Revert the new controller/reader files and the PlaybackController.getVideoManager() getter; nothing else depends on them until STEP-04."
    status: complete
  - id: STEP-04
    title: Render the overlay and wire the INFO shortcut and options-row action
    agent: CodeWritingAgent
    container: app
    depends_on: [STEP-02, STEP-03]
    acceptance: [AC-01, AC-05, AC-06, AC-07, AC-08]
    validation: [VAL-02, VAL-03, VAL-05, VAL-06]
    recovery: "Revert vlc_player_interface.xml, CustomPlaybackOverlayFragment.java, CustomPlaybackTransportControlGlue.java and the new view/action files; player returns to its previous behaviour."
    status: complete
  - id: STEP-05
    title: Add unit tests for stats interpretation and formatting
    agent: TestCodeWritingAgent
    container: app
    depends_on: [STEP-01]
    acceptance: [AC-02, AC-03, AC-04, AC-09]
    validation: [VAL-01]
    recovery: not_applicable
    status: complete
  - id: STEP-06
    title: Run build, lint, unit tests and the manual verification scenario
    agent: TestExecutionAgent
    container: app
    depends_on: [STEP-04, STEP-05]
    acceptance: [AC-01, AC-02, AC-03, AC-04, AC-05, AC-06, AC-07, AC-09, AC-10]
    validation: [VAL-01, VAL-02, VAL-03, VAL-04, VAL-05, VAL-06]
    recovery: "Report failures with logs to CodeWritingAgent; no persistent state to clean up other than the test preference value."
    status: in_progress
revision_history: []
---

[CodeWiki](../../index.md) / [Artifacts](../index.md) / [Plans](index.md)

# Playback Stats Overlay for the Jellyfin Android TV video player

## 1. Outcome and boundaries

**Planning route disclosure.** The request asked for a plan "using spec builder", and the orchestrator reported that its lookup of that workflow returned not found. I checked: a `spec_builder` skill package is available in this runtime, but its entrypoint scopes it to Spec Builder artifact families (roadmaps, epics, user stories, test cases, feature/architecture specs, detailed designs, research docs, execution blueprints, impact analyses). An implementation plan is not one of those families, and the Implementation Plan skill states it is authoritative for plan artifacts. This document is therefore an ordinary `implementation_plan` stored under `kavia-docs/CodeWiki/Artifacts/Plans/`, not a Spec Builder JSON artifact. No Spec Builder JSON or generated pages were created. If Spec Builder feature-spec or detailed-design artifacts are wanted in addition, they should be requested separately and can be derived from this plan.

**Outcome.** While a video plays, the user can toggle a small, semi-transparent stats panel in the top-right corner using the remote's INFO key or a new "Playback stats" action in the player's options row. The panel shows grouped Playback, Video, Audio and Performance details, refreshes about once per second, and uses dashes for missing values. A new Playback setting controls whether the panel starts visible for every video; it is off by default and persisted.

**Scope.** The default player: `CustomPlaybackOverlayFragment` + `PlaybackController` + `VideoManager` (ExoPlayer/Media3), launched by `PlaybackLauncher` when `UserPreferences.playbackRewriteVideoEnabled` is false (its default).

**Non-goals.** The opt-in "new player" under `ui/player/video` (it already has its own manual `PlaybackInfoOverlay`, built on `org.jellyfin.playback.core`, and is gated by `BuildConfig.DEVELOPMENT` or the rewrite preference); the external player; music/photo players; server-side session statistics; any change to playback logic, stream selection or progress reporting; persisting the transient on/off toggle.

**Invariants.** Seek bar, play/pause, options-row actions, Back handling and the existing `keyListener` branches behave as before for every key except INFO. The panel is never focusable. No new Gradle dependency.

## 2. Current architecture

| Concern | Verified current state |
| --- | --- |
| Player UI host | `ui/playback/CustomPlaybackOverlayFragment.java` inflates `res/layout/vlc_player_interface.xml` (`VlcPlayerInterfaceBinding`) into a root `FrameLayout` that already hosts the title/clock header and `SkipOverlayView` (id `skip_overlay`, full size). A child `LeanbackOverlayFragment` (id `leanback_fragment`) draws the transport controls. |
| Key handling | `prepareOverlayFragment()` sets `leanbackOverlayFragment.setOnKeyInterceptListener(keyListener)`. `keyListener.onKey` runs for every key on `ACTION_DOWN`; its first statements call `leanbackOverlayFragment.setShouldShowOverlay(true)` (or hide it when the guide is visible), so any key currently raises the controls. The fragment's own `onKey` (ACTION_UP branch) also delegates to `keyListener`. `KEYCODE_INFO` is not handled anywhere. |
| Options row | `overlay/CustomPlaybackTransportControlGlue.initActions()` builds actions (`SelectAudioAction`, `ZoomAction`, ...). `addMediaActions()` fills `primaryActionsAdapter` and `secondaryActionsAdapter`; `zoomAction` is always last in the secondary row. Popup-style actions extend `overlay/action/CustomAction` (a `PlaybackControlsRow.MultiAction`) and implement `handleClickAction(playbackController, videoPlayerAdapter, context, view)`; `onCustomActionClicked` dispatches to it. |
| Overlay precedent | `overlay/SkipOverlayView.kt` is an `AbstractComposeView` driven by `MutableStateFlow`s, placed in the layout XML, using `colorResource(R.color.popup_menu_background).copy(alpha = 0.6f)` and 18sp text. |
| Playback state | `PlaybackController` holds `mCurrentStreamInfo` (`data/compat/StreamInfo.java`: `playMethod`, `container`, `mediaUrl`, `mediaSource`), `getCurrentMediaSource()`, `getAudioStreamIndex()`, `getCurrentPosition()` (returns the seek position while paused/seeking), `getDuration()`, `getBufferedPosition()`, and a package-private `VideoManager mVideoManager` plus `hasInitializedVideoManager()`. There is no public getter for the `VideoManager`. |
| Player | `VideoManager.java` builds a Media3 `ExoPlayer` in the public field `mExoPlayer` with the default `DefaultBandwidthMeter` singleton (to be confirmed in STEP-03 by checking `configureExoplayerBuilder` does not set a custom meter) and adds `EventLogger` only when debugging. |
| Stream decision | `ui/playback/PlaybackManager.kt` `createStreamInfo()` sets `PlayMethod.DIRECT_PLAY`, `DIRECT_STREAM` or `TRANSCODE`. For the latter two `mediaUrl` is `api.createUrl(source.transcodingUrl)`. Jellyfin servers include a `TranscodeReasons=` query parameter (comma-separated enum names such as `ContainerNotSupported`) and `VideoBitrate=`/`AudioBitrate=` in transcoding URLs; no code in the app reads them today (no `TranscodeReason` references in `app/src`). |
| Preferences | `preference/UserPreferences.kt` is a SharedPreferences-backed store using `booleanPreference("key", default)` / `enumPreference(...)`. `SettingsPlaybackScreen.kt` lists `ListButton` items; boolean toggles elsewhere (`SettingsPlaybackAdvancedScreen.kt`) use `rememberPreference(userPreferences, ...)` with `trailingContent = { Checkbox(checked = x) }` and `onClick = { x = !x }`. |
| Strings | `res/values/strings.xml` only holds the default locale in source form; existing helpers `bitrate_mbit` ("%1$,.0f Mbit/s") have no decimals and do not match "8.2 Mbps", so new patterns are added. Existing `playback_info_*` strings belong to the new-player overlay and are left untouched. |
| Tests | `app/src/test/kotlin` uses Kotest `FunSpec` with mockk on JUnit Platform (`ui/playback/VideoSpeedControllerTests.kt`, `util/TimeUtilsTests.kt`). |

## 3. Proposed change overview

```mermaid
flowchart LR
    K["INFO key in keyListener"] --> C["PlaybackStatsController"]
    A["PlaybackStatsAction in options row"] --> C
    P["UserPreferences playbackStatsOverlayEnabled"] --> C
    C -->|"visible: start 1s loop"| R["PlayerSnapshotReader"]
    R --> E["ExoPlayer tracks, buffer, counters, bandwidth"]
    R --> PC["PlaybackController stream info, position, audio index"]
    R --> I["PlaybackStatsInterpreter"]
    I --> F["PlaybackStatsFormatter"]
    F --> U["StateFlow of PlaybackStatsUiModel"]
    U --> V["PlaybackStatsOverlayView in vlc_player_interface.xml"]
```

The end state splits the feature along a testability line. Pure Kotlin classes in a new package `org.jellyfin.androidtv.ui.playback.stats` do all interpretation and formatting (`PlaybackStatsInterpreter`, `TranscodeReasons`, `PlaybackStatsFormatter`, a `StatsTextProvider` abstraction over string resources) and are covered by unit tests. A thin Android-bound layer (`PlayerSnapshotReader`, `PlaybackStatsController`, `PlaybackStatsOverlayView`) reads live state and renders. The controller owns the visible flag and a sampling coroutine that exists only while the panel is visible.

| ID | Decision | Rationale |
| --- | --- | --- |
| DEC-01 | Support only the default (legacy) player; leave the new-player `PlaybackInfoOverlay` untouched. | The legacy player is the default (`playbackRewriteVideoEnabled` = false); the new player is opt-in and has a different architecture. Extending it is a separate follow-up. |
| DEC-02 | Shortcut is `KeyEvent.KEYCODE_INFO`, handled at the very top of `keyListener` for `ACTION_DOWN` (consumed, before `setShouldShowOverlay`), so toggling does not raise the transport controls. The options-row action is the discoverable path for remotes without an INFO key. | INFO is the conventional TV remote "information" key and is unused in the player today (`MENU`/`BUTTON_Y` open the Live TV guide, `MEDIA_*` and DPAD are used for playback). |
| DEC-03 | The setting is "show automatically for every video". It only sets the initial visibility when a player session starts. The INFO/action toggle is session-transient and does not write the preference. | Matches verification step 5 ("turn the overlay off, leave, replay, confirm the saved setting is respected") and avoids surprising persistence from an accidental key press. |
| DEC-04 | Poll ExoPlayer on demand (selected formats from `player.currentTracks`, `getTotalBufferedDuration()`, `getVideoDecoderCounters()` dropped buffer count, `DefaultBandwidthMeter.getSingletonInstance(context).bitrateEstimate`); do not register permanent `AnalyticsListener`s. | Guarantees zero background work while hidden (AC-07) and total dropped frames without having been subscribed from the start. If `getVideoDecoderCounters()` is unavailable in the pinned Media3 version, STEP-03 falls back to an `AnalyticsListener` registered only while visible and documents that the count is "since shown". |
| DEC-05 | Transcode reason is parsed from the `TranscodeReasons` query parameter of `StreamInfo.mediaUrl` and mapped to about ten grouped plain-language strings (container, video codec, audio codec, subtitles, video format/profile/resolution, audio format, bitrate limit, unknown stream info, direct-play error, other). Unknown tokens map to a generic string; an absent parameter shows a dash. | The app has no other source of reasons on the client; grouping keeps the translation burden bounded. The parameter name is verified against a real server in VAL-04. |
| DEC-06 | Current/displayed values prefer what the player is actually decoding when the method is TRANSCODE; for direct play/stream they prefer the server-reported source `MediaStream` and fall back to the player's selected `Format`. Source resolution/bitrate always come from the source `MediaSourceInfo`. | Lets users compare against the server's reported media info (verification step 2) while still revealing downscaling and transcode targets. |
| DEC-07 | Layout is two columns of cards at 18sp (Playback + Video left, Audio + Performance right), top-end aligned below the clock, non-focusable, background `popup_menu_background` at alpha 0.7. | About 20 lines in a single column would not fit a 540dp-high TV window at couch-readable size; this keeps it in a corner. Exact fit is verified on an emulator (RISK-02). |

## 4. Execution steps

### STEP-01 Add stats model, interpreter, formatter and strings

Owner: CodeWritingAgent. Container: app. Depends on: none. ✅ Status: complete.

**Objective:** Provide pure, unit-testable logic that turns raw server and player data into display-ready text.

**Definition of done:** The package `org.jellyfin.androidtv.ui.playback.stats` compiles with `PlaybackStatsInterpreter` producing a `PlaybackStats` and `PlaybackStatsFormatter` producing a `PlaybackStatsUiModel` of labelled sections, with all text coming from string resources through `StatsTextProvider`.

**Technical approach:** Raw inputs are a small value class `PlayerSnapshot` (all fields nullable, `Format.NO_VALUE` sentinels already converted to null by the reader) and the existing SDK/app types: `PlayMethod`, `MediaSourceInfo`, `MediaStream`, and the stream URL. The interpreter picks the source video stream and the selected audio stream (by `MediaStream.index == audioStreamIndex`), applies DEC-06, treats zero or negative numbers as unavailable, and parses reasons (DEC-05). The formatter never throws: every null becomes the dash string. Number formatting uses the default `Locale` through `String.format` patterns held in resources. The SDK's video range field name on `MediaStream` in `jellyfin-sdk` 1.8.12 (`videoRangeType` vs `videoRange`) must be checked when writing the mapper.

| File/component and symbol | Concrete change or resulting code shape | Integration/compatibility impact | Acceptance/validation |
| --- | --- | --- | --- |
| `ui/playback/stats/PlaybackStats.kt` (new) | `data class PlaybackStats(playback: PlaybackSection, video: VideoSection, audio: AudioSection, performance: PerformanceSection)`. `PlaybackSection(method: PlayMethod?, transcodeReasons: List<String>, container: String?)`; `VideoSection(sourceWidth, sourceHeight, displayWidth, displayHeight: Int?, codec: String?, frameRate: Float?, currentBitrate: Int?, sourceBitrate: Int?, rangeType: String?)`; `AudioSection(codec: String?, channels: Int?, channelLayout: String?, sampleRate: Int?, bitrate: Int?, language: String?)`; `PerformanceSection(bufferedAheadMs: Long?, droppedFrames: Int?, positionMs: Long?, durationMs: Long?, bandwidthBps: Long?)`. `data class PlayerSnapshot(...)` with nullable raw player values and the player-side video/audio codec, size, bitrate, sample rate, channel count. | Pure Kotlin, no Android types, so it is JVM-unit-testable. | AC-02 / VAL-01 |
| `ui/playback/stats/PlaybackStatsInterpreter.kt` (new) | `object PlaybackStatsInterpreter { fun interpret(playMethod: PlayMethod?, mediaUrl: String?, container: String?, mediaSource: MediaSourceInfo?, audioStreamIndex: Int?, snapshot: PlayerSnapshot?, positionMs: Long?, durationMs: Long?): PlaybackStats }`. Implements DEC-06, maps MIME types (`video/avc`, `video/hevc`, `audio/ac3`, ...) to display names, normalises `<= 0` to null. | New code; reads existing `MediaSourceInfo`/`MediaStream` fields without changing them. | AC-02, AC-03, AC-04 / VAL-01 |
| `ui/playback/stats/TranscodeReasons.kt` (new) | `object TranscodeReasons { fun parse(mediaUrl: String?): List<String>; @StringRes fun labelFor(token: String): Int }` reading the `TranscodeReasons` query parameter via `android.net.Uri`-free parsing (split on `?`/`&`/`,`, URL-decoded) so it stays JVM-testable; grouped mapping per DEC-05. | None. | AC-04 / VAL-01 |
| `ui/playback/stats/StatsTextProvider.kt` (new) | `interface StatsTextProvider { fun get(@StringRes id: Int, vararg args: Any): String }` plus `class ResourcesStatsTextProvider(private val resources: Resources)`. | Lets tests supply a fake without Robolectric. | AC-08 / VAL-01 |
| `ui/playback/stats/PlaybackStatsFormatter.kt` (new) | `class PlaybackStatsFormatter(private val text: StatsTextProvider) { fun format(stats: PlaybackStats?): PlaybackStatsUiModel }` returning `PlaybackStatsUiModel(sections: List<Section(titleRes-resolved title, rows: List<Row(label, value)>)>)`. Rules: bitrate >= 1,000,000 -> "8.2 Mbps" (one decimal), otherwise "640 kbps"; resolution "1920x1080", and "3840x2160 -> 1920x1080" via a pattern string when source differs from displayed; frame rate whole number or two decimals plus "fps"; sample rate "48 kHz"/"44.1 kHz"; position/duration "mm:ss" or "h:mm:ss"; buffered "12 s"; dropped frames integer; bandwidth through the bitrate rule. Null input yields all dashes. | None. | AC-02, AC-03 / VAL-01 |
| `app/src/main/res/values/strings.xml` | Add section titles (`playback_stats_section_playback`, `_video`, `_audio`, `_performance`), row labels, method names (`playback_stats_method_direct_play`, `_direct_stream`, `_transcode`), unit patterns (`playback_stats_mbps` = "%1$.1f Mbps", `playback_stats_kbps` = "%1$.0f kbps", `playback_stats_resolution` = "%1$dx%2$d", `playback_stats_resolution_scaled` = "%1$dx%2$d -> %3$dx%4$d", fps, kHz, seconds), the grouped reason strings, `lbl_playback_stats` ("Playback stats"), and `playback_stats_unavailable` marked `translatable="false"` with an en dash. Existing `playback_info_*` and `bitrate_*` strings are not modified. | Other locales fall back to English until translated via the project's translation workflow. | AC-08 / VAL-01 |

#### Implementation Tracker

- [x] `PlaybackStats.kt` data classes and `PlayerSnapshot` added (AC-02 — all required fields present).
- [x] `TranscodeReasons.parse` and `labelFor` implemented with grouped mapping (DEC-05 — reason source and grouping).
- [x] `PlaybackStatsInterpreter.interpret` implemented with DEC-06 precedence and NO_VALUE normalisation.
- [x] `StatsTextProvider` and `ResourcesStatsTextProvider` added.
- [x] `PlaybackStatsFormatter.format` implemented; null data yields dashes (AC-03 — no errors for missing values).
- [x] New strings added to `strings.xml`, none hard-coded in Kotlin (AC-08).

### STEP-02 Add the persisted auto-show preference and Playback settings entry

Owner: CodeWritingAgent. Container: app. Depends on: STEP-01. ✅ Status: complete.

**Objective:** Let the user choose whether the panel appears automatically and remember it.

**Definition of done:** Settings > Playback shows a "Playback stats overlay" checkbox, default unchecked, whose value is read through `UserPreferences.playbackStatsOverlayEnabled` and survives an app restart.

**Technical approach:** Follow the existing boolean toggle pattern (`rememberPreference` + `ListButton` + `Checkbox`). The preference lives in `UserPreferences` (app-wide SharedPreferences) like the other player options. It is sequenced after STEP-01 only to avoid concurrent edits to `strings.xml`.

| File/component and symbol | Concrete change or resulting code shape | Integration/compatibility impact | Acceptance/validation |
| --- | --- | --- | --- |
| `preference/UserPreferences.kt` (Playback - Video block) | `var playbackStatsOverlayEnabled = booleanPreference("playback_stats_overlay_enabled", false)` with a KDoc line "Show the playback stats overlay automatically when video playback starts." | New key with a default; no migration needed. | AC-05 / VAL-05 |
| `ui/settings/screen/playback/SettingsPlaybackScreen.kt` | New `item { var enabled by rememberPreference(userPreferences, UserPreferences.playbackStatsOverlayEnabled); ListButton(leadingContent = { Icon(painterResource(R.drawable.ic_info), contentDescription = null) }, headingContent = { Text(stringResource(R.string.pref_playback_stats_overlay)) }, captionContent = { Text(stringResource(R.string.pref_playback_stats_overlay_description)) }, trailingContent = { Checkbox(checked = enabled) }, onClick = { enabled = !enabled }, modifier = Modifier.focusKey("playback_stats_overlay")) }` placed before the "Advanced" item; add the `Checkbox` import used by `SettingsPlaybackAdvancedScreen.kt`. | Uses existing composables only; `ic_info` already exists in `res/drawable`. | AC-05 / VAL-05 |
| `app/src/main/res/values/strings.xml` | Add `pref_playback_stats_overlay` ("Playback stats overlay") and `pref_playback_stats_overlay_description` ("Show playback details automatically for every video"). | Default locale only. | AC-08 |

#### Implementation Tracker

- [x] `UserPreferences.playbackStatsOverlayEnabled` added, default false.
- [x] Settings item with checkbox added to `SettingsPlaybackScreen` (AC-05).
- [x] Two preference strings added.

### STEP-03 Add the on-demand stats sampler and controller

Owner: CodeWritingAgent. Container: app. Depends on: STEP-01. ✅ Status: complete.

**Objective:** Produce a once-per-second stream of formatted stats that runs only while the panel is visible.

**Definition of done:** `PlaybackStatsController` exposes `visible` and `uiModel` flows; setting visible starts exactly one sampling job, hiding or releasing cancels it, and a sample reads live data from `PlaybackController` and ExoPlayer.

**Technical approach:** `PlaybackStatsController(scope: CoroutineScope, reader: PlayerSnapshotReader, formatter: PlaybackStatsFormatter)` holds `MutableStateFlow<Boolean> visible` and `MutableStateFlow<PlaybackStatsUiModel?> uiModel`. `setVisible(true)` samples immediately (so pause/seek/audio changes show without waiting) and launches `while (isActive) { delay(1_000); sample() }` on the main-dispatcher lifecycle scope (ExoPlayer must be accessed on its application thread); `setVisible(false)` and `release()` cancel the job and clear the model. The reader is the only class touching ExoPlayer and `PlaybackController`, which keeps the controller trivially testable with a fake reader if a test is added later (DEC-04 — polling instead of listeners).

| File/component and symbol | Concrete change or resulting code shape | Integration/compatibility impact | Acceptance/validation |
| --- | --- | --- | --- |
| `ui/playback/PlaybackController.java` | Add `public @Nullable VideoManager getVideoManager() { return mVideoManager; }` next to `hasInitializedVideoManager()`. | Additive getter; no behaviour change. | AC-03 |
| `ui/playback/stats/PlayerSnapshotReader.kt` (new) | `class PlayerSnapshotReader(private val context: Context, private val playbackController: PlaybackController) { fun read(): Pair<PlayerSnapshot?, Inputs> }` which: gets `playbackController.videoManager?.mExoPlayer`; from `player.currentTracks.groups` takes the selected video and audio `Format` (width, height, bitrate, frameRate, sampleMimeType, channelCount, sampleRate); `player.totalBufferedDuration`; `player.videoDecoderCounters?.also { it.ensureUpdated() }?.droppedBufferCount`; `DefaultBandwidthMeter.getSingletonInstance(context).bitrateEstimate`; and from the controller `currentStreamInfo`, `currentMediaSource`, `audioStreamIndex`, `currentPosition`, `duration`. Converts `Format.NO_VALUE` and `C.RATE_UNSET` sentinels to null and calls `PlaybackStatsInterpreter.interpret` then `formatter.format`. | Read-only access; runs only when sampled. Confirms in this step that `configureExoplayerBuilder` does not install a custom `BandwidthMeter`; if it does, read that instance instead. | AC-03 |
| `ui/playback/stats/PlaybackStatsController.kt` (new) | Class per the approach above with `toggle()`, `setVisible(Boolean)`, `release()`; no static state. | Created by the fragment (STEP-04); no other dependents. | AC-07 / VAL-06 |

#### Implementation Tracker

- [x] `PlaybackController.getVideoManager()` getter added.
- [x] `PlayerSnapshotReader.read()` built from tracks, buffer, decoder counters, bandwidth meter and controller state (DEC-04).
- [x] `PlaybackStatsController` with single cancellable 1 s sampling job and immediate first sample (AC-03, AC-07).
- [x] Confirm `VideoManager.configureExoplayerBuilder` meter usage and record result in the PR notes (no custom meter; default singleton is used).

### STEP-04 Render the overlay and wire the INFO shortcut and options-row action

Owner: CodeWritingAgent. Container: app. Depends on: STEP-02, STEP-03. ✅ Status: complete.

**Objective:** Make the feature usable in the player without disturbing existing controls.

**Definition of done:** INFO and the "Playback stats" action toggle the panel in the player, the panel is auto-shown at session start when the preference is on, and sampling stops on hide, `onStop` and `onDestroyView`.

**Technical approach:** Add `PlaybackStatsOverlayView` as an `AbstractComposeView` following `SkipOverlayView` conventions: it exposes `fun bind(controller)` or collects the controller flows, draws nothing while hidden, and renders the two-column card layout (DEC-07) using `Text` from `ui.base`, 18sp, white text, with `Modifier` that does not request focus. In the fragment, build the controller in `onViewCreated` (after `binding` exists) with `viewLifecycleOwner.lifecycleScope`, set initial visibility from `userPreferences[UserPreferences.playbackStatsOverlayEnabled]` once playback has started (the first `onPrepared`-driven refresh path already used for `leanbackOverlayFragment.mediaInfoChanged()`; if no better hook exists, apply at `onViewCreated` since sampling reads null-safe data). In `keyListener` add the INFO branch at the top (DEC-02). The options-row action follows `ZoomAction` but has no popup: `handleClickAction` calls `playbackController.fragment.toggleStats()`.

| File/component and symbol | Concrete change or resulting code shape | Integration/compatibility impact | Acceptance/validation |
| --- | --- | --- | --- |
| `ui/playback/stats/PlaybackStatsOverlayView.kt` (new) | `class PlaybackStatsOverlayView @JvmOverloads constructor(context, attrs, defStyle) : AbstractComposeView(...)` with `var controller: PlaybackStatsController?` backing a `MutableStateFlow`; `Content()` collects `visible` and `uiModel`, renders `AnimatedVisibility` card pair with `RoundedCornerShape(6.dp)`, `popup_menu_background` alpha 0.7, 18sp text, section headers in a bolder weight. | Non-focusable, non-clickable; does not alter touch or key routing. | AC-01, AC-06, AC-08 / VAL-03 |
| `res/layout/vlc_player_interface.xml` | Add `<org.jellyfin.androidtv.ui.playback.stats.PlaybackStatsOverlayView android:id="@+id/playback_stats_overlay" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="top\|end" android:layout_marginTop="72dp" android:layout_marginEnd="48dp" android:focusable="false" android:clickable="false" />` before `skip_overlay`. | `VlcPlayerInterfaceBinding.playbackStatsOverlay` generated; layout is also used for Live TV, where most values show dashes. | AC-01, AC-06 |
| `ui/playback/CustomPlaybackOverlayFragment.java` | New field `PlaybackStatsController playbackStatsController`; build it in `onViewCreated`; `public void togglePlaybackStats()`; in `keyListener.onKey`, first inside the `ACTION_DOWN` block (before `setShouldShowOverlay`): `if (keyCode == KeyEvent.KEYCODE_INFO) { togglePlaybackStats(); return true; }`; call `playbackStatsController.release()` in `onStop` (next to the existing `setOnKeyInterceptListener(null)`) and in `onDestroyView` before `binding = null`. | Every other key path is unchanged, so seek bar, play/pause and Back are unaffected (AC-06). Keep a null-check on `binding` as the fragment already does elsewhere. | AC-01, AC-06, AC-07 / VAL-03, VAL-06 |
| `ui/playback/overlay/action/PlaybackStatsAction.kt` (new) | `class PlaybackStatsAction(context, glue) : CustomAction(context, glue)` with `initializeWithIcon(R.drawable.ic_info)` and `handleClickAction(...)` invoking the fragment toggle (no popup, so no `setFading(false)` handling). | Mirrors `ZoomAction` structure. | AC-01 / VAL-03 |
| `ui/playback/overlay/CustomPlaybackTransportControlGlue.java` | Field `playbackStatsAction`; construct in `initActions()` with `setLabels(new String[]{context.getString(R.string.lbl_playback_stats)})`; in `addMediaActions()` add it to `secondaryActionsAdapter` immediately after `zoomAction`. | Appends one icon to the secondary row; existing actions keep order. | AC-01 / VAL-03 |

Recovery: all edits are additive; reverting the fragment, glue and layout changes restores prior behaviour while STEP-01..03 remain unused code.

#### Implementation Tracker

- [x] `PlaybackStatsOverlayView.kt` created and non-focusable (AC-06).
- [x] View added to `vlc_player_interface.xml` at top-end below the clock (DEC-07).
- [x] Controller created and bound in `CustomPlaybackOverlayFragment.onViewCreated`; initial visibility from the preference applied in `onActivityCreated` after `play()` (DEC-03).
- [x] INFO branch added at the top of `keyListener` (DEC-02).
- [x] `release()` called on `onStop` and `onDestroyView` (AC-07).
- [x] `PlaybackStatsAction` added and registered in the secondary actions row after Zoom (AC-01).
- [x] Panel does not intercept DPAD, Enter, Back or media keys by construction (non-focusable, non-clickable view; only INFO is consumed). Manual regression pass remains in STEP-06 (continuation: verify on emulator).

### STEP-05 Add unit tests for stats interpretation and formatting

Owner: TestCodeWritingAgent. Container: app. Depends on: STEP-01. ✅ Status: complete.

**Objective:** Lock the interpretation and formatting behaviour for normal, missing and transcode data.

**Definition of done:** The suites below exist under `app/src/test/kotlin/ui/playback/stats/`, use Kotest `FunSpec` like the neighbouring tests, and pass.

**Technical approach:** Use a `FakeStatsTextProvider` returning deterministic English patterns keyed by resource id so no Android runtime is needed. Construct SDK `MediaSourceInfo`/`MediaStream` objects directly (they are plain data classes) rather than mocking.

| File/component and symbol | Concrete change or resulting code shape | Integration/compatibility impact | Acceptance/validation |
| --- | --- | --- | --- |
| `ui/playback/stats/PlaybackStatsInterpreterTests.kt` (new) | Cases: direct play with a full video+audio source and full snapshot (all fields populated, source = displayed, no reasons); direct stream; transcode where the URL carries `TranscodeReasons=ContainerBitrateExceedsLimit` and the player reports a lower resolution (displayed differs from source, method TRANSCODE, reason list parsed); missing data (null snapshot, null media source, `Format.NO_VALUE` = -1 sentinels, zero bitrate) yields null fields; selected audio index picks the matching `MediaStream`. | Pure functions. | AC-02, AC-03, AC-04 / VAL-01 |
| `ui/playback/stats/PlaybackStatsFormatterTests.kt` (new) | Cases: 8_200_000 -> "8.2 Mbps"; 640_000 -> "640 kbps"; 1920x1080 -> "1920x1080"; scaled resolution pattern; frame rate 23.976 vs 24; position 3_723_000 ms -> "1:02:03"; position 65_000 -> "1:05"; all-null `PlaybackStats` -> every row value equals the dash and no value contains "null"; null `PlaybackStats?` input -> dashes. | Uses the fake text provider. | AC-02, AC-03, AC-08 / VAL-01 |
| `ui/playback/stats/TranscodeReasonsTests.kt` (new) | Cases: multiple comma-separated reasons; URL-encoded separators; absent parameter -> empty list; unknown token -> generic label id; known tokens map to the expected grouped label ids. | Pure. | AC-04 / VAL-01 |

#### Implementation Tracker

- [x] `FakeStatsTextProvider` helper and `PlaybackStatsInterpreterTests` (normal, missing, transcode).
- [x] `PlaybackStatsFormatterTests` (units, resolution, durations, dash behaviour).
- [x] `TranscodeReasonsTests`.
- [x] `./gradlew :app:testDebugUnitTest --tests 'org.jellyfin.androidtv.ui.playback.stats.*'` passes (VAL-01).

### STEP-06 Run build, lint, unit tests and the manual verification scenario

Owner: TestExecutionAgent. Container: app. Depends on: STEP-04, STEP-05. 🔄 Status: in_progress (automated checks pass; manual device/server checks blocked).

**Objective:** Prove the acceptance criteria end to end.

**Definition of done:** Build, unit tests and lint pass, and the five-step scenario from the request is executed with recorded observations.

**Technical approach:** Run `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug` (lint is configured with `abortOnError = false`, so inspect the report for new findings in touched files) and detekt/ktlint tasks if present. Then, on an Android TV emulator or device against one Jellyfin account and one video: (1) press INFO (`adb shell input keyevent KEYCODE_INFO`) and confirm filled-in values; (2) compare container, codecs, resolution, frame rate, bitrate, audio channels/sample rate/language and dynamic range with the server's media info for the item; (3) pause and seek and watch position and buffered values change, switch audio track and watch the Audio group change; (4) lower Max streaming bitrate in Settings > Playback > Advanced, replay, confirm Transcode plus a reason matching the server's session; (5) enable the setting, toggle off, leave, replay, force-stop and relaunch. Also confirm seek, play/pause, options row and Back behave as before with the panel visible, and that the panel stops updating after hide (VAL-06).

#### Implementation Tracker

- [x] Build, unit tests and lint results recorded (VAL-02): `:app:assembleDebug`, full `:app:testDebugUnitTest` (120 tests, 0 failures/skipped) and `:app:lintDebug` succeed; no detekt/ktlint tasks exist.
- [ ] Manual scenarios 1-5 executed and recorded (VAL-03, VAL-04, VAL-05). Blocked: no adb, emulator/device or Jellyfin server in this environment. Continuation: on a machine with an Android TV emulator/device and a server, install `app/build/outputs/apk/debug`, run scenarios 1-5 from the technical approach above.
- [ ] Controls regression pass with panel visible (AC-06). Blocked (needs device); continuation as above.
- [ ] Hidden-state sampling check (AC-07 / VAL-06). Code-level check only not yet recorded; runtime log/counter check needs a device.

## 7. Acceptance and verification matrix

| Acceptance ID | Observable result | Validation ID | Method or command | Expected evidence |
| --- | --- | --- | --- | --- |
| AC-01 | INFO and the options action toggle the panel in the top-right corner | VAL-03 | Emulator, `adb shell input keyevent KEYCODE_INFO`, select the Playback stats icon | Screenshots of shown and hidden states |
| AC-02 | All four groups with the specified fields | VAL-01, VAL-03 | Unit tests; compare with the server's media info | Passing tests; matching values |
| AC-03 | 1 s refresh, reacts to pause, seek, audio change; dashes and friendly formats | VAL-01, VAL-03 | Unit tests; manual pause/seek | Position and buffered values change; no "null" text |
| AC-04 | Transcode and plain-language reason after lowering max bitrate | VAL-01, VAL-04 | Unit test of URL parsing; manual run | Transcode with reason shown, matching the server session |
| AC-05 | Setting default off, persisted across videos and restarts | VAL-05 | Manual scenario 5 | Checkbox state and initial visibility as expected |
| AC-06 | Seek bar, play/pause, Back unchanged while the panel shows | VAL-03 | Manual regression pass | Controls behave as before |
| AC-07 | No sampling while hidden or after the player closes | VAL-06 | Code inspection and log counter | Job cancelled on hide, `onStop`, `onDestroyView` |
| AC-08 | All text from resources | VAL-01, VAL-02 | Unit tests with fake provider; lint hard-coded-text review | No literals in the stats package |
| AC-09 | Tests for normal, missing and transcode cases | VAL-01 | `./gradlew :app:testDebugUnitTest --tests 'org.jellyfin.androidtv.ui.playback.stats.*'` | All green |
| AC-10 | Build, existing tests and lint unaffected | VAL-02 | `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug` (+ detekt if present) | Success; no new lint findings in touched files |

## 8. Risks and open decisions

| Risk ID | Concrete failure mode | Mitigation or recovery | Affected steps |
| --- | --- | --- | --- |
| RISK-01 | The remote or device has no INFO key, or the server omits `TranscodeReasons` from the URL, leaving the reason as a dash. | Options-row action is the always-available entry point; the reason falls back to a dash, and VAL-04 checks real server behaviour. | STEP-01, STEP-04, STEP-06 |
| RISK-02 | The two-column panel overlaps the title or clock, or is too tall on 720p TV windows. | Verify on emulator; reduce to one column of the most important rows or shrink margins while keeping at least 16sp. | STEP-04, STEP-06 |
| RISK-03 | `getVideoDecoderCounters()` or the default bandwidth meter is unavailable or deprecated in the pinned Media3 version, or a custom meter is used. | Fallback in DEC-04 (listener registered only while visible, documenting "since shown"); confirm in STEP-03. | STEP-03 |
| RISK-04 | Jellyfin SDK 1.8.12 field names for range type, channel layout or frame rate differ from assumptions. | Check the SDK `MediaStream` class while writing the interpreter; map to the available fields and keep dashes for absent ones. | STEP-01 |
| RISK-05 | Handling INFO before `setShouldShowOverlay` or on ACTION_UP/long-press produces double toggles. | Handle on `ACTION_DOWN` only with `event.repeatCount == 0` and consume; the existing `onKey` ACTION_UP delegation falls through unchanged. | STEP-04 |
| RISK-06 | Sampling ExoPlayer off the main thread throws. | Sampler runs on the lifecycle scope's main dispatcher; no `Dispatchers.IO` use. | STEP-03 |

| Open decision | Owner | Impact if unresolved | Required before |
| --- | --- | --- | --- |
| Extend the feature to the opt-in new player later (its `PlaybackInfoOverlay` is separate) | Product owner | None for this plan; out of scope per DEC-01 | Not blocking |
| Add translated strings for non-English locales | Translation workflow | English fallback appears in other locales | Not blocking |

## 9. Execution record

| Record | Current state |
| --- | --- |
| Progress | STEP-01 to STEP-05 complete; STEP-06 in progress: automated verification passed, manual device/server verification blocked (no adb/emulator/server) |
| STEP-06 notes | 2026-11-26: `./gradlew --offline :app:assembleDebug :app:testDebugUnitTest` OK (120 tests, 0 failed, 0 skipped; includes 28 stats tests). Offline `lintDebug` failed (lint-gradle 32.5.1 not cached); rerun online `./gradlew :app:lintDebug` BUILD SUCCESSFUL (49 errors/317 warnings in report, all pre-existing locations; none in `ui/playback/stats`). STEP-05 status was stale in the saved plan and has been synchronized. |
| STEP-03/04 notes | 2026-11-26: STEP-03 verified present (getter, reader, controller). STEP-04 added `PlaybackStatsOverlayView`, `PlaybackStatsControllerFactory.kt` (Java-callable factory plus initial-visibility helper), `PlaybackStatsAction`, layout view, glue registration and fragment wiring (INFO on ACTION_DOWN repeat 0, `togglePlaybackStats()`, release on onStop/onDestroyView). `compileDebugKotlin` and `compileDebugJavaWithJavac` pass. Tests and lint not yet run. |
| Discoveries/deviations | STEP-01: SDK 1.8.12 `MediaStream` has `videoRangeType` (used via `serialName`), `channelLayout`, `realFrameRate`/`averageFrameRate`. `PlayerSnapshot` has the raw player fields; `PlaybackStatsInterpreter.interpret` takes the signature from the plan. `PlaybackStatsUiModel`/`StatsSection`/`StatsRow` live in `PlaybackStatsFormatter.kt`. `lbl_playback_stats` string already added for STEP-04. Not yet added: `pref_playback_stats_overlay*` strings (STEP-02). |
| Validation evidence | VAL-01/VAL-02 pass (see STEP-06 notes). VAL-03/04/05/06 runtime checks not executed. |
| Outcomes | Pending manual verification |
