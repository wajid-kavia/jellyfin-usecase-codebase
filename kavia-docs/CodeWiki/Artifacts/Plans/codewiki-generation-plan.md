---
artifact_type: codewiki_generation_plan
plan_id: plan-codewiki-generation-jellyfin-androidtv
title: CodeWiki Generation Plan for jellyfin-androidtv
status: draft
revision: 1
planes: [architecture, features, user_stories]
---

[CodeWiki](../../index.md) / [Artifacts](../index.md) / [Plans](index.md)

# CodeWiki Generation Plan for jellyfin-androidtv

## Purpose and Scope

This plan defines the bounded stages for generating an end-to-end CodeWiki for the jellyfin-androidtv repository, an Android TV client for Jellyfin. The requested planes are Architecture, Features and User Stories. All output lives under `kavia-docs/CodeWiki/`. Each stage writes only inside its own plane, except for the final integration stage, which owns the unified index and cross-plane link validation.

## Repository Findings

The repository has no agent guidance files. The only existing CodeWiki artifact is `kavia-docs/CodeWiki/Artifacts/Plans/favorites-home-row-implementation-plan.md`, which is a forward-looking plan and stays untouched. No CodeWiki index pages exist yet, and `DocumentManager_get_documents` returned no prior documents. Every stage therefore generates content from scratch and creates the index pages it needs.

The Gradle build (`settings.gradle.kts`) includes these modules:

- `:app`, the Android TV application.
- `:design`, which holds design tokens (`Tokens.kt` and the color, radius, space and typography token files).
- `:preference`, a preference store library with migrations (`PreferenceStore.kt`, `SharedPreferenceStore.kt`, `AsyncPreferenceStore.kt`).
- `:playback:core`, which holds the playback manager, queue, media stream, backend and timed-event abstractions.
- `:playback:jellyfin`, which holds the Jellyfin integration for playback: queue suppliers, the media stream resolver, play sessions, lyrics and media segments.
- `:playback:media3:exoplayer`, which holds the ExoPlayer backend and its format and decoder support mapping.
- `:playback:media3:session`, which holds the Media3 media session service.

Other top-level material is `buildSrc` (version utilities), `gradle/libs.versions.toml`, `fastlane/metadata` (store listings in many locales), `detekt.yaml`, `android-lint.xml` and `.github`-style tooling configuration.

The `app` module's main source set is rooted at `app/src/main/java/org/jellyfin/androidtv`. Its packages and approximate Kotlin file counts are:

| Package | Files | Notes |
|---|---|---|
| `auth` (`model`, `repository`, `store`) | 16 | Server and user authentication, account storage |
| `data` (`compat`, `eventhandling`, `model`, `querying`, `repository`, `service`) | 21 | Data models, repositories, queries, event handling |
| `di` | 7 | Koin dependency injection modules |
| `integration` (`dream`, `provider`, `LeanbackChannelWorker`, `MediaContentProvider`) | 15 | Daydream/screensaver, launcher channels, content provider |
| `preference` (`constant`, `store`) | not counted | User and system preferences |
| `telemetry` | not counted | Crash and telemetry reporting |
| `ui/home` | 10 | Home screen rows |
| `ui/browsing` | 19 | Library browsing and grids |
| `ui/itemdetail`, `ui/itemhandling` | 14 | Item detail screens and item action handling |
| `ui/livetv` | 3 | Live TV guide, recordings |
| `ui/navigation` | 9 | Navigation routing |
| `ui/playback`, `ui/player` | 79 | Playback UI, overlays, video and audio player screens |
| `ui/search` | 7 | Search |
| `ui/settings` | 75 | Compose settings screens by area (about, authentication, customization, home, library, livetv, playback, screensaver, license) |
| `ui/startup` | 13 | Startup, server selection, login |
| `ui/base`, `ui/composable`, `ui/presentation`, `ui/shared`, `ui/card` | about 60 | Shared UI building blocks |
| `util` (`apiclient`, `coil`, `profile`, `sdk`, `speech`) | not counted | Utilities, device profiles, image loading |

Tests live in `app/src/test` and `preference/src/test`.

## Stage Sequence

The stages run in this order. Features must exist with stable identifiers before User Stories traceability is created.

| Stage | Plane | Skill | Output root | Depends on |
|---|---|---|---|---|
| S1 | Architecture | `codewiki` (specialized Architecture skill, if selected by orchestration) | `kavia-docs/CodeWiki/Architecture/` | none |
| S2 | Features | `codewiki` (specialized Features skill, if selected by orchestration) | `kavia-docs/CodeWiki/Features/` | none (S1 helps but is not required) |
| S3 | User Stories | `codewiki_user_stories` | `kavia-docs/CodeWiki/UserStories/` | S2 |
| S4 | Integration and validation | `codewiki` | `kavia-docs/CodeWiki/index.md` and the plane indexes | S1, S2, S3 |

### Stage S1: Architecture

This stage documents the current architecture as extracted from the repository. It is split into bounded passes so that each pass reads a limited set of sources.

1. **Build and module topology.** Read `settings.gradle.kts`, the `build.gradle.kts` files, `gradle/libs.versions.toml` and `buildSrc`. Cover the module graph, key dependencies (Jellyfin SDK, Media3, Koin, Coil, Compose) and build configuration.
2. **App container and startup.** Cover the application class, `MainActivity`, `di` modules, `ui/startup`, `auth` and session handling, and the navigation package.
3. **Data layer.** Cover the `data` and `util/apiclient` packages, repositories, querying, event handling and the Leanback channel and content provider integration.
4. **Playback subsystem.** Cover `:playback:core`, `:playback:jellyfin`, `:playback:media3:*`, `ui/playback` and `ui/player`. Include the plugin and element model, the queue, the media stream resolution flow, and the ExoPlayer backend.
5. **UI layer.** Cover the home, browsing, item detail, search, live TV, settings and shared UI packages, the Compose and legacy view split, and the `:design` tokens.
6. **Preferences, telemetry and integrations.** Cover `:preference`, `preference` in `app`, `telemetry`, and the `integration/dream` screensaver.
7. **Cross-cutting views.** Cover the dependency view, runtime flows (startup to home, play an item), and deployment and packaging, including fastlane metadata. Close with the Architecture `index.md`.

Mermaid diagrams are expected for the module graph and for the key runtime flows. Pages should be written as paragraphs and tables, and every claim must be backed by files that were read.

### Stage S2: Features

This stage builds the feature hierarchy of Areas, Features, Capabilities and Behaviors with stable identifiers. The planned Areas, each to be confirmed against the code, are:

- Authentication and server selection
- Home screen
- Library browsing
- Item details
- Search
- Playback (video, audio, queue, subtitles and tracks, media segments, lyrics, transcoding and direct play)
- Live TV and recordings
- Settings and customization
- Screensaver and Daydream
- Launcher and Leanback integration
- Preferences and telemetry

The stage runs in three bounded passes: (a) the inventory of Areas and Features, (b) the Capabilities and Behaviors for the large areas (playback, settings, browsing), and (c) the remaining areas and the Features `index.md`. The existing `favorites-home-row-implementation-plan.md` is forward-looking and is not treated as current functionality.

### Stage S3: User Stories

This stage depends on the stable Feature identifiers from S2. It generates persona-driven user stories, for example a viewer, a family member with multiple users, a Live TV user and an administrator-style user who configures servers and settings. Each story carries traceability links to Features. Following `codewiki_user_stories`, the stage may write only the UserStories plane and the owned traceability backlink regions. It must not invent Feature entities. If a Feature is missing, the stage reports a gap.

### Stage S4: Integration and Validation

This stage creates or updates `kavia-docs/CodeWiki/index.md` and the Historical index and plane indexes. It also inspects breadcrumbs, relative links, stable identifiers and cross-plane references. It repairs only concrete defects and reports the rest.

## Conventions for All Stages

- Every page starts with a breadcrumb line of relative links to existing parent indexes, then a blank line and a single H1.
- Pages use H2 and H3 headings without skipping levels, and prefer full paragraphs.
- Each plane's `index.md` lists all generated pages.
- No secrets are published.
- Environment-variable names may be documented only when they are evidenced.
- Stage output reports changed files, sources, validation and gaps.

## Acceptance Criteria

- Architecture, Features and User Stories each have an `index.md` and content that covers all seven modules.
- Every User Story links to at least one existing Feature identifier.
- All links resolve and the unified index exposes all three planes.
- The plan file itself stays under `Artifacts/Plans/`.

## Revision History

| Revision | Change |
|---|---|
| 1 | Initial plan from repository inspection |
