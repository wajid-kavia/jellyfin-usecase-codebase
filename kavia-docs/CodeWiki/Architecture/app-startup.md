[CodeWiki](../index.md) / [Architecture](index.md)

# App Container and Startup

Sources: `AndroidManifest.xml`, `SessionInitializer.kt`, `di/*`, `ui/startup/StartupActivity.kt`, `ui/browsing/MainActivity.kt`, `ui/navigation/*`.

## Process initialization

The manifest registers `JellyfinApplication` and an `androidx.startup.InitializationProvider` with three initializers: `LogInitializer`, `KoinInitializer` and `SessionInitializer`. `SessionInitializer` depends on `KoinInitializer` and launches `SessionRepository.restoreSession(destroyOnly = false)` on the process lifecycle scope with `Dispatchers.IO`.

## Dependency injection

Koin modules live in `di/`: `AndroidModule`, `AppModule`, `AuthModule`, `PlaybackModule`, `PreferenceModule`, `UtilsModule`, started by `KoinInitializer`. `AppModule` creates the `JellyfinSdk` (client name "Jellyfin for Android TV", with " (debug)" in debug builds), a shared `OkHttpFactory`, an initially empty `ApiClient` whose values are set by `SessionRepository`, `SocketHandler`, the Coil `ImageLoader`, repositories (user, user views, notifications, item mutation, search, media segment, navigation, external app), the external player APIs (VLC, MX, MPV, Vimu and a default) and view models.

## Activities

| Activity | Role |
|---|---|
| `ui.startup.StartupActivity` | Launcher and Leanback launcher entry; handles `MAIN`, `SEARCH`, `VIEW`. Requests network permissions, waits for the session, otherwise shows server selection or the last server. |
| `ui.browsing.MainActivity` | Hosts the Compose navigation host, background, in-app screensaver and settings. Bounces to `StartupActivity` when no session or user exists. |
| `ui.playback.ExternalPlayerActivity` | Launches an external player app. |
| `integration.dream.LibraryDreamService` | Android Dream (screensaver) service. |

`StartupActivity.openNextActivity` resolves a destination from the intent (search query, user-view item, or item details), resets the `NavigationRepository`, re-enqueues `LeanbackChannelWorker` and updates the WebSocket session before starting `MainActivity`.

## Authentication and session

`auth/repository` has `AuthenticationRepository`, `ServerRepository` (declares the minimum server version), `ServerUserRepository`, `SessionRepository` and `UserRepository`. `auth/store` has `AuthenticationStore` and `AuthenticationPreferences`. `auth/model` includes `AuthenticateMethod`, `LoginState`, `QuickConnectState` and `ServerAdditionState`.

## Navigation

`NavigationRepository` is created with `Destinations.home` as the start. `Destinations` builds fragment destinations (home, search, browsing, details, live TV, playback). `ActivityDestinations`, `NavigationAction`, `router.kt` and `navigation/focus` complete the package. Several browsing destinations still pass the full item as JSON (marked with TODOs in the source).
