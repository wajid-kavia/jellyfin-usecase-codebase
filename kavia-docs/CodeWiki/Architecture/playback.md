[CodeWiki](../index.md) / [Architecture](index.md)

# Playback Subsystem

Sources: `playback/**`, `di/PlaybackModule.kt`, `ui/playback/*`, `ui/player/*`.

## Core

`PlaybackManager` (in `:playback:core`) holds a `PlayerBackend`, a list of `PlayerService` instances, options and a `PlayerState`. Services are initialized with the manager, state and a coroutine job, and can be added or removed at runtime. Other core packages: `queue` (queue, entries, suppliers, ordering such as default, random and shuffle), `mediastream` (resolver, conversion methods, media type), `backend`, `timedevent`, `element` (typed element container), `model` (play state, repeat mode, playback order, video size) and `ui` (surface and subtitle views).

## Plugin model

A `PlaybackPlugin` installs into an `InstallContext` that can provide a `PlayerBackend`, a `PlayerService` or a `MediaStreamResolver`.

| Plugin | Provides |
|---|---|
| `exoPlayerPlugin` | `ExoPlayerBackend` |
| `media3SessionPlugin` | `MediaSessionService` (notification channel `session`) |
| `jellyfinPlugin` | `JellyfinMediaStreamResolver`, `PlaySessionService`, `PlaySessionSocketService`, `LyricsPlayerService`, and `MediaSegmentService` when skip types are non-empty (the app passes `INTRO`) |

`PlaybackModule` wires user preferences into `ExoPlayerOptions` (FFmpeg preference, libass, debug logging, buffer lengths) and the default rewind and fast-forward amounts.

The ExoPlayer module maps Jellyfin stream metadata to Media3 formats (`support/*`, `mapping/*`) and reports play support (adaptive, decoder, format).

## Legacy and rewrite coexistence

The app module contains both the legacy stack (`PlaybackController.java`, `VideoManager.java`, `CustomPlaybackOverlayFragment.java`, `LegacyPlaybackManager`, `VideoQueueManager`) and the newer stack (`RewriteMediaManager`, `VideoPlayerFragment`, `PhotoPlayerFragment`, Compose player UI under `ui/player`). `Destinations` exposes both `videoPlayer` and `videoPlayerNew`. `MediaManager` is bound to `RewriteMediaManager`. Which video stack is used at runtime is decided by `PlaybackLauncher` (not analyzed in depth).

## Auxiliary playback UI

`ui/playback` includes the next-up, still-watching and segment skip screens, overlay actions, speed and quality controllers, and the external player activity.
