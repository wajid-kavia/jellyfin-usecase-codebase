[CodeWiki](../index.md) / [Architecture](index.md)

# UI Layer

Sources: `ui/*`, `design/`.

## Hybrid UI

The UI mixes legacy Leanback fragments (many in Java: `BrowseGridFragment`, `FullDetailsFragment`, `ItemListFragment`, `LiveTvGuideFragment`, `CustomPlaybackOverlayFragment`) with Jetpack Compose (`MainActivity` content, settings, search, photo and video player screens, screensaver). `MainActivity` sets `JellyfinTheme` content with `AppNavigationHost`, `InAppScreensaver` and settings overlays.

## Packages

| Package | Content |
|---|---|
| `ui/home` | `HomeFragment`, `HomeRowsFragment`, row types: views, latest, now playing, live TV, notifications, browse row definitions |
| `ui/browsing` | Grid, folder, genre, letter, collection, suggested movies, recordings, schedule fragments; `RowLoader` |
| `ui/itemdetail`, `ui/itemhandling` | Item details, item lists, music favorites, item launching |
| `ui/search` | `SearchFragment`, `SearchViewModel`, `SearchRepository`, composables |
| `ui/livetv` | Guide, `TvManager`, guide filters |
| `ui/settings` | Compose settings screens grouped by about, authentication, customization, home, library, license, livetv, playback, screensaver |
| `ui/startup` | Server selection, server add, login (credentials and Quick Connect) fragments and view models |
| `ui/screensaver`, `ui/background`, `ui/notification`, `ui/card`, `ui/base`, `ui/composable`, `ui/shared` | Shared building blocks |

## Design tokens

`:design` provides `Tokens.Color`, `Radius`, `Space` and `Typography`.

## Localization

`app/src/main/res` has dozens of `values-*` translation folders. Store listings are in `fastlane/metadata/android/<locale>`.
