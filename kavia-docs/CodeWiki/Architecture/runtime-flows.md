[CodeWiki](../index.md) / [Architecture](index.md)

# Runtime Flows and Delivery

## Startup to home

```mermaid
sequenceDiagram
  participant P as Process
  participant S as SessionInitializer
  participant A as StartupActivity
  participant N as NavigationRepository
  participant M as MainActivity
  P->>S: androidx.startup (Log, Koin, Session)
  S->>S: restoreSession
  A->>A: request network permissions
  A->>A: wait for session READY
  alt session exists
    A->>A: wait for current user
    A->>N: reset(destination)
  else no session
    A->>A: show server or server selection
  end
  A->>M: start MainActivity
  M->>M: Compose nav host shows destination (home by default)
```

## Play an item

Item handling resolves a playback request, the Jellyfin plugin's stream resolver chooses direct play or conversion using the device profile, and the ExoPlayer backend plays it while the Jellyfin plugin reports the play session. The Media3 session service publishes the media session. Entry points and class-level detail are in [Playback](playback.md). The end-to-end handoff from `ItemLauncher` to `PlaybackLauncher` was not traced.

## CI and delivery

`.github/workflows`: `app-build` (runs `./gradlew assembleDebug`, uploads APKs), `app-lint`, `app-test`, `app-publish`, `gradlew-validate`, plus repository maintenance workflows (merge conflict, stale, triage). `renovate.json` manages dependency updates. Distribution targets named in the README: Google Play, Amazon Appstore, F-Droid.
