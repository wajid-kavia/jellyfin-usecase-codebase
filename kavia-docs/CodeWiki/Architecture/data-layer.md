[CodeWiki](../index.md) / [Architecture](index.md)

# Data Layer and Integrations

Sources: `data/*`, `util/apiclient`, `util/sdk`, `integration/*`, `di/AppModule.kt`.

## Server access

All server access goes through the Jellyfin SDK `ApiClient`. A single shared instance is configured by the session layer. HTTP clients come from a shared `OkHttpFactory` which is also used by Coil, sockets and playback data sources. Playback disables the request timeout to avoid Live TV problems (`PlaybackModule`).

## Repositories and services

| Component | Responsibility |
|---|---|
| `ItemRepository` | Item queries |
| `ItemMutationRepository` | Item changes such as favorites and watched state (name-based; behavior not read in detail) |
| `UserViewsRepository` | User library views |
| `NotificationsRepository` | App notifications |
| `CustomMessageRepository` | Custom messages |
| `ExternalAppRepository` | External player discovery |
| `DataRefreshService` | Refresh signalling between screens |
| `BackgroundService` | Backdrop images |
| `SocketHandler` | Server WebSocket handling, bound to the process lifecycle |
| `data/querying` | Request wrappers: additional parts, series timers, specials, trailers, user views |
| `util/sdk`, `util/apiclient` | SDK extensions, image helpers, reporting helper |

## Platform integrations

- `LeanbackChannelWorker` (WorkManager) updates launcher channels; it is enqueued at startup and when `MainActivity` stops.
- `MediaContentProvider` and `ImageProvider` are content providers registered in the manifest; the app also holds the `WRITE_EPG_DATA` permission.
- `util/profile` builds the Jellyfin `DeviceProfile` from codec capability tests (AVC, HEVC, AV1) and known defects.
- `util/speech` wraps the speech recognizer used for voice search (`RECORD_AUDIO` is declared).
