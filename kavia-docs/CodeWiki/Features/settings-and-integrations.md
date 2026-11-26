[CodeWiki](../index.md) / [Features](index.md)

# Settings and Integrations (AREA-SYS)

| ID | Feature | Capabilities | Evidence |
|---|---|---|---|
| FEAT-SET | Settings | Main, authentication, customization, home, libraries, live TV, playback, screensaver, about, licenses, telemetry, developer | `ui/settings/screen/*` |
| FEAT-SET-PLAYBACK | Playback settings | Player choice, codecs, HDR override, bitstream audio, buffer length, max bitrate, refresh rate switching, prerolls, inactivity prompt, media segments | `settings/screen/playback/*` |
| FEAT-SAVER | Screensaver | System Dream and in-app screensaver, timeout, age rating filter | `integration/dream/*`, `InAppScreensaver`, `settings/screen/screensaver/*` |
| FEAT-LEANBACK | Launcher integration | Leanback launcher channels, content provider, image provider | `LeanbackChannelWorker`, `MediaContentProvider`, `ImageProvider` |
| FEAT-TELEMETRY | Crash and telemetry reporting | User-controllable telemetry settings | `TelemetryService`, `SettingsTelemetryScreen` |
| FEAT-L10N | Localization | Many translated resource sets | `app/src/main/res/values-*` |
