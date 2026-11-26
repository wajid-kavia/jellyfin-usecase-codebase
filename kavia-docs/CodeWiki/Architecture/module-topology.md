[CodeWiki](../index.md) / [Architecture](index.md)

# Module Topology

Sources: `settings.gradle.kts`, `gradle/libs.versions.toml`, `app/build.gradle.kts`, `buildSrc/`.

## Modules

| Module | Role | Notable contents |
|---|---|---|
| `:app` | Android TV application, namespace and applicationId `org.jellyfin.androidtv` | UI, DI, auth, data, integrations |
| `:design` | Design tokens (`org.jellyfin.design`) | `Tokens` object exposing `Color`, `Radius`, `Space`, `Typography` token sets |
| `:preference` | Typed preference store library | `Preference`, `PreferenceEnum`, `PreferenceStore`, `SharedPreferenceStore`, `AsyncPreferenceStore`, migration helpers |
| `:playback:core` | Playback abstractions | `PlaybackManager`, `PlayerState`, backend, queue, media stream, timed-event, element model |
| `:playback:jellyfin` | Jellyfin-specific playback services | Stream resolver, play session, lyrics, media segments, queue suppliers |
| `:playback:media3:exoplayer` | ExoPlayer backend | `ExoPlayerBackend`, format and decoder support mapping |
| `:playback:media3:session` | Media3 session and notification | `MediaSessionService`, `MediaSessionPlayer`, `AndroidMediaService` |

`buildSrc` provides `Properties.kt` and `VersionUtils.kt` for build logic. The `TYPESAFE_PROJECT_ACCESSORS` feature preview is enabled.

## Module graph

```mermaid
graph TD
  app[":app"] --> design[":design"]
  app --> preference[":preference"]
  app --> core[":playback:core"]
  app --> jf[":playback:jellyfin"]
  app --> exo[":playback:media3:exoplayer"]
  app --> sess[":playback:media3:session"]
  jf --> core
  exo --> core
  sess --> core
```

The edges from `:app` to every module are verified from the `PlaybackModule`, which imports and installs the exoplayer, session and jellyfin plugins. Edges between other modules follow the plugin design in `playback/core` and are not exhaustively checked against each `build.gradle.kts`.

## Key dependencies

Versions come from `libs.versions.toml`: Kotlin 2.4.21, Android Gradle Plugin 9.5.1, Jellyfin SDK 1.8.12, Media3 1.11.1 (with Jellyfin's FFmpeg decoder and libass), Koin 4.2.2, Coil 3.6.3, Navigation3 1.1.7, Leanback 1.2.0, WorkManager 2.11.2, ACRA 5.14.2, Markwon, AboutLibraries, detekt 1.23.8, kotest and mockk for tests.

## Server repositories

The SDK is resolved from Maven Central, Google and optionally Sonatype snapshots and `mavenLocal` for `org.jellyfin.sdk` snapshot versions.
