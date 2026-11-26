[CodeWiki](../index.md) / [Architecture](index.md)

# Preferences, Telemetry and Screensaver

Sources: `preference/`, `app/.../preference`, `telemetry/`, `integration/dream/`.

## `:preference` library

`PreferenceStore<ME, MV>` is an abstract store with typed `get`, `set`, `reset` and `delete` on `Preference<T>`, plus enum support through `PreferenceEnum`. Implementations: `SharedPreferenceStore` and `AsyncPreferenceStore`. `migration/` has `MigrationContext` and `MigrationEditor`. Covered by `PreferenceStoreTests`.

## App preferences

`UserPreferences`, `UserSettingPreferences`, `LibraryPreferences`, `LiveTvPreferences`, `SystemPreferences`, `TelemetryPreferences` and `PreferencesRepository`, plus `DisplayPreferencesStore`. `preference/constant` has enums for theme, audio behavior, AVC/HEVC levels, backdrop, bitstream, buffer length, clock, HDR, next-up, refresh-rate switching, still watching, user select, watched indicator and zoom mode.

## Telemetry

`TelemetryService` with `TelemetryPreferences`; ACRA is a dependency. Exactly what is reported is not documented here.

## Screensaver

Two paths: the system Dream `LibraryDreamService` (with `DreamViewModel`, `ScreensaverQueueElement`, Compose content) and the in-app `InAppScreensaver`, driven by an interaction tracker view model.
