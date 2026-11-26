---
artifact_type: implementation_plan
plan_id: plan-favorites-home-row
title: Favorites Home Row for Jellyfin Android TV
status: draft
revision: 1
approved_revision: null
approval:
  state: pending
execution:
  state: not_started
  executing_revision: null
risk_level: low
plan_depth: standard
source_specs: []
primary_references:
  - "User request: plan a real, immediately noticeable feature for this TV app (no mock buttons)"
other_references:
  - app/src/main/java/org/jellyfin/androidtv/constant/HomeSectionType.kt
  - app/src/main/java/org/jellyfin/androidtv/preference/UserSettingPreferences.kt
  - app/src/main/java/org/jellyfin/androidtv/ui/home/HomeRowsFragment.kt
  - app/src/main/java/org/jellyfin/androidtv/ui/home/HomeFragmentHelper.kt
  - app/src/main/java/org/jellyfin/androidtv/ui/home/HomeFragmentBrowseRowDefRow.kt
  - app/src/main/java/org/jellyfin/androidtv/ui/browsing/BrowsingUtils.kt
  - app/src/main/java/org/jellyfin/androidtv/ui/itemhandling/ItemRowAdapter.java
  - app/src/main/java/org/jellyfin/androidtv/ui/itemhandling/ItemRowAdapterHelper.kt
  - app/src/main/java/org/jellyfin/androidtv/ui/settings/screen/home/SettingsHomeSectionScreen.kt
  - app/src/main/res/values/strings.xml
dependencies: []
open_questions: []
acceptance_criteria:
  - id: AC-01
    text: "A 'Favorites' row appears on the home screen, under the default section layout, for a user with at least one favorited movie, series, episode or collection."
  - id: AC-02
    text: "The row contains only items the user has favorited, ordered most recently played first, then by name, and selecting a card opens the normal item details or playback flow."
  - id: AC-03
    text: "Favoriting or unfavoriting an item elsewhere in the app updates the row when the user returns home, including when the row was previously hidden because it was empty."
  - id: AC-04
    text: "Users can place, move or remove the Favorites row through Settings > Home sections, and the choice persists in the server-side display preferences."
  - id: AC-05
    text: "Users with no favorites see no empty row and no crash, and existing users' other home sections are unchanged."
validation_strategy:
  - id: VAL-01
    validates: [AC-02, AC-05]
    method: "Unit tests for HomeFragmentHelper.loadFavorites query shape and HomeSectionType serialization (./gradlew :app:testDebugUnitTest)"
  - id: VAL-02
    validates: [AC-01, AC-02, AC-03, AC-05]
    method: "Manual run on an Android TV emulator against a Jellyfin server with and without favorites"
  - id: VAL-03
    validates: [AC-04]
    method: "Manual: change Home section slot in settings, restart the app, confirm placement persists; confirm removal via 'None'"
  - id: VAL-04
    validates: [AC-01, AC-02, AC-03, AC-04, AC-05]
    method: "./gradlew :app:assembleDebug :app:lintDebug and ktlint/detekt tasks configured in the repo succeed"
steps:
  - id: STEP-01
    title: Add the Favorites home section type, query, strings and default slot
    agent: CodeWritingAgent
    container: all
    depends_on: []
    acceptance: [AC-01, AC-02, AC-04, AC-05]
    validation: [VAL-01, VAL-04]
    recovery: "Revert the touched files with git checkout; changes are additive and independent of server data."
    status: to_do
  - id: STEP-02
    title: Render the row on the home screen and restore it after the first favorite is added
    agent: CodeWritingAgent
    container: all
    depends_on: [STEP-01]
    acceptance: [AC-01, AC-03, AC-05]
    validation: [VAL-02, VAL-04]
    recovery: "Revert HomeRowsFragment.kt; the row falls back to the STEP-01 behaviour (shown at load only)."
    status: to_do
  - id: STEP-03
    title: Add unit tests for the section type and favorites request
    agent: TestCodeWritingAgent
    container: all
    depends_on: [STEP-01]
    acceptance: [AC-02, AC-05]
    validation: [VAL-01]
    recovery: not_applicable
    status: to_do
  - id: STEP-04
    title: Verify on emulator and run build, lint and unit tests
    agent: TestExecutionAgent
    container: all
    depends_on: [STEP-02, STEP-03]
    acceptance: [AC-01, AC-02, AC-03, AC-04, AC-05]
    validation: [VAL-01, VAL-02, VAL-03, VAL-04]
    recovery: "Report failures to CodeWritingAgent with logs; no state to clean up."
    status: to_do
revision_history: []
---

[CodeWiki](../../index.md) / [Artifacts](../index.md) / [Plans](index.md)

# Favorites Home Row for Jellyfin Android TV

## 1. Outcome and boundaries

The home screen gains a **Favorites** row that surfaces everything the user has hearted (movies, series, episodes, collections) on the first screen they see, with no navigation into a library. Today favorites exist only as per-library rows in `BrowseViewFragment` and as a filter in `BrowseGridFragment`, so a user must open a library to reach them. This feature makes them a first-class, configurable home section in the same way as Continue Watching and Next Up.

Included: a new `HomeSectionType`, a cross-library favorites query, row rendering and refresh, a default placement, settings integration through the existing Home sections screen, localized label, and unit tests.

Non-goals: a new favorites screen, music or live TV favorites (music favorites already have `FAVSONGS` and a library row), changes to how items are favorited, new server APIs, and changes to the preference storage mechanism.

Invariants: existing home sections keep their order and behavior; the row is hidden rather than shown empty; the `serializedName` namespace stays compatible with jellyfin-web's home sections (the enum is documented as synced with it).

## 2. Current architecture

| Concern | Verified current state |
| --- | --- |
| Section catalog | `constant/HomeSectionType.kt` enum implementing `PreferenceEnum` (`serializedName`, `nameRes`). Values: LATEST_MEDIA, LIBRARY_TILES_SMALL, LIBRARY_BUTTONS, RESUME, RESUME_AUDIO, RESUME_BOOK, ACTIVE_RECORDINGS, NEXT_UP, LIVE_TV, NONE. |
| Section slots and persistence | `preference/UserSettingPreferences.kt` defines `homesection0..9` via `enumPreference`, stored in the server's display preferences (`DisplayPreferencesStore`, id `usersettings`). Defaults: slot 0 LIBRARY_TILES_SMALL, 1 RESUME, 2 RESUME_AUDIO, 3 RESUME_BOOK, 4 LIVE_TV, 5 NEXT_UP, 6 LATEST_MEDIA, 7, 8, 9 NONE. `activeHomesections` drops NONE. `DisplayPreferencesStore` matches a stored string against `serializedName` or enum `name`. |
| Row construction | `HomeRowsFragment.onCreate` iterates `activeHomesections` in an exhaustive `when` and calls `HomeFragmentHelper` methods, then `row.addToRowsAdapter(...)` after the notifications and now-playing rows. |
| Query rows | `HomeFragmentHelper` builds a `BrowseRowDef` (for example `loadResume`, `loadNextUp`) wrapped by `HomeFragmentBrowseRowDefRow`, which creates an `ItemRowAdapter`. The generic `GetItemsRequest` constructor uses `QueryType.Items` and honours `ChangeTriggerType` re-retrieve triggers. |
| Favorites data | `BrowsingUtils.createFavoriteItemsRequest(parentId, itemType)` builds a `GetItemsRequest` with `ItemFilter.IS_FAVORITE`, sorted by `DATE_PLAYED` desc then `SORT_NAME`, but requires a `parentId` and a single type. `ChangeTriggerType.FavoriteUpdate` is already handled in `ItemRowAdapter.ReRetrieveIfNeeded` via `DataRefreshService.lastFavoriteUpdate`, which is set by `FullDetailsFragmentHelper`, `ItemListFragment`, `CustomPlaybackOverlayFragmentHelper`, `LiveProgramDetailPopup` and `LiveTvGuideFragmentHelper`. |
| Empty handling | `ItemRowAdapterHelper.retrieveItems` calls `removeRow()` when `itemsLoaded == 0`, which removes the `ListRow` from the parent adapter. A removed row is not re-added by `ReRetrieveIfNeeded`, because that only iterates rows still in the adapter. |
| Settings UI | `ui/settings/screen/home/SettingsHomeSectionScreen.kt` lists `HomeSectionType.entries` as radio buttons using `entry.nameRes`, so a new enum value appears automatically. |
| Tests | `app/src/test/kotlin` has `ui/playback`, `ui/livetv`, `util` suites; `preference` module has `PreferenceStoreTests.kt`. |

## 3. Proposed change overview

```mermaid
flowchart LR
    A["Settings: Home section slot"] --> B["HomeSectionType.FAVORITES"]
    B --> C["HomeRowsFragment when-branch"]
    C --> D["HomeFragmentHelper.loadFavorites"]
    D --> E["BrowsingUtils.createHomeFavoritesRequest"]
    E --> F["ItemRowAdapter Items query"]
    G["DataRefreshService.lastFavoriteUpdate"] --> F
    G --> H["HomeRowsFragment.onResume restores removed row"]
```

The end state reuses the existing row pipeline rather than adding a new presenter or screen. A new `FAVORITES("favorites")` section type is added, mapped to a new user-wide favorites request (no `parentId`, recursive, mixed video item kinds). It is placed in the previously empty `homesection7` slot by default, so existing users who never customized slot 7 see it immediately while their other sections are untouched. The one behavioral gap in the existing pipeline, a row removed because it was empty never returning, is closed in `HomeRowsFragment` so that favoriting the first item and going home shows the row.

Decisions:

| ID | Decision | Rationale |
| --- | --- | --- |
| DEC-01 | Item kinds are MOVIE, SERIES, EPISODE, BOX_SET; music and Live TV excluded. | Music has its own favorites flow and cards; keeps the row a uniform video poster row. |
| DEC-02 | Default slot is `homesection7` (currently NONE), not an earlier slot. | Visible by default without reordering or overriding any user-configured sections. |
| DEC-03 | Use the generic `QueryType.Items` path with triggers `LibraryUpdated` and `FavoriteUpdate`, limit 50 in one chunk. | No new adapter code; trigger plumbing already exists. |
| DEC-04 | Restore a hidden row from `HomeRowsFragment.onResume` instead of changing `ItemRowAdapter.removeRow` semantics. | `removeRow` is shared by every row type; localized change keeps the blast radius small. |
| DEC-05 | Serialized name is `"favorites"`. | Short and descriptive; unknown values from other clients fall back safely since `DisplayPreferencesStore` only matches known names and then uses the preference default. |

## 4. Execution steps

### STEP-01 Add the Favorites section type, query, strings and default slot

Owner: CodeWritingAgent. Container: all (single Android app module `app`). Depends on: none. Status: to_do.

**Objective:** Make FAVORITES a selectable, persisted home section backed by a real server query.

**Definition of done:** `HomeSectionType.FAVORITES` exists with a localized label and appears in the Home section picker; `HomeFragmentHelper.loadFavorites()` returns a row backed by an `IS_FAVORITE` request; slot 7 defaults to FAVORITES.

**Technical approach:** Follow the existing pattern for Resume and Next Up: the enum supplies the label, `BrowsingUtils` supplies the request, and `HomeFragmentHelper` wraps it in a `BrowseRowDef` with `ChangeTriggerType` re-retrieve triggers (DEC-03 — generic Items path). The request mirrors `createFavoriteItemsRequest` but drops `parentId`, keeps `recursive = true`, and uses `enableTotalRecordCount = false` as the other home rows do.

| File/component and symbol | Concrete change or resulting code shape | Integration/compatibility impact | Acceptance/validation |
| --- | --- | --- | --- |
| `constant/HomeSectionType.kt` | Add `FAVORITES("favorites", R.string.home_section_favorites)` before `NONE`. | `SettingsHomeSectionScreen` lists it automatically; `HomeRowsFragment` `when` becomes non-exhaustive until STEP-02 (done in the same change set to keep the build green). | AC-04 / VAL-03 |
| `ui/browsing/BrowsingUtils.kt` | Add `fun createHomeFavoritesRequest() = GetItemsRequest(fields = ItemRepository.browseFields, includeItemTypes = setOf(MOVIE, SERIES, EPISODE, BOX_SET), recursive = true, imageTypeLimit = 1, enableTotalRecordCount = false, filters = setOf(ItemFilter.IS_FAVORITE), sortBy = setOf(DATE_PLAYED, SORT_NAME), sortOrder = setOf(DESCENDING, ASCENDING), limit = 50)`. | Existing `createFavoriteItemsRequest` is unchanged (still used by `BrowseViewFragment`). `ItemRepository.browseFields` is already used by Resume and Next Up. | AC-02 / VAL-01 |
| `ui/home/HomeFragmentHelper.kt` | Add `fun loadFavorites(): HomeFragmentRow = HomeFragmentBrowseRowDefRow(BrowseRowDef(context.getString(R.string.lbl_favorites), BrowsingUtils.createHomeFavoritesRequest(), 0, false, true, arrayOf(ChangeTriggerType.LibraryUpdated, ChangeTriggerType.FavoriteUpdate)))`. | Reuses existing `lbl_favorites` string ("Favorites") for the row header; `staticHeight = true` for uniform poster height. | AC-01, AC-02 / VAL-01 |
| `preference/UserSettingPreferences.kt` | Change `homesection7` default from `HomeSectionType.NONE` to `HomeSectionType.FAVORITES`. | Applies only where the server has no stored value for slot 7; users who set it keep their choice. | AC-01, AC-05 / VAL-02 |
| `app/src/main/res/values/strings.xml` | Add `<string name="home_section_favorites">Favorites</string>` next to the other `home_section_*` strings. | Other locales fall back to English until translated through the project's translation workflow. | AC-04 / VAL-03 |

#### Implementation Tracker

- [ ] `HomeSectionType.FAVORITES` added with `serializedName = "favorites"` (DEC-05 — serialized name).
- [ ] `BrowsingUtils.createHomeFavoritesRequest()` added (DEC-01 — item kinds).
- [ ] `HomeFragmentHelper.loadFavorites()` added (DEC-03 — triggers).
- [ ] `homesection7` default set to FAVORITES (DEC-02 — default slot).
- [ ] `home_section_favorites` string added to `strings.xml`.

### STEP-02 Render the row and restore it after the first favorite is added

Owner: CodeWritingAgent. Container: all. Depends on: STEP-01. Status: to_do.

**Objective:** Show the row on the home screen and make it reappear if it was hidden for lack of favorites.

**Definition of done:** With favorites present the row renders on first load; after favoriting the first item from a details screen and returning home, the row appears without restarting the app.

**Technical approach:** Add the `FAVORITES` branch to the `when (section)` in `HomeRowsFragment.onCreate`. For DEC-04 (restore hidden row), record the favorites section's position among the loaded `rows` and the time of the last load. In `onResume` (the existing refresh path that already calls `ReRetrieveIfNeeded` on rows), if FAVORITES is an active section, no row with the Favorites adapter is present, and `dataRefreshService.lastFavoriteUpdate` is after the recorded load time, build `helper.loadFavorites()` and add it with `addToRowsAdapter` then move it to the recorded position clamped to the adapter size (so it lands after the notifications and now-playing rows consistently). A row hidden because the server returned zero items removes itself again, so no empty row is ever shown (AC-05).

| File/component and symbol | Concrete change or resulting code shape | Integration/compatibility impact | Acceptance/validation |
| --- | --- | --- | --- |
| `ui/home/HomeRowsFragment.kt` `onCreate` `when (section)` | Add `HomeSectionType.FAVORITES -> rows.add(helper.loadFavorites())`; track the index of the favorites section in `rows`. | Keeps the `when` exhaustive after STEP-01. | AC-01 / VAL-02 |
| `ui/home/HomeRowsFragment.kt` `onResume` | After the existing re-retrieve logic, add the conditional restore described above, guarded by `userSettingPreferences.activeHomesections.contains(FAVORITES)`. | Uses existing `dataRefreshService` and `lastFullRetrieve` semantics; no change to `ItemRowAdapter` or other rows. | AC-03 / VAL-02 |

Recovery: the restore logic is isolated to `HomeRowsFragment`; reverting it leaves the STEP-01 row working at load time.

#### Implementation Tracker

- [ ] FAVORITES branch added to `HomeRowsFragment.onCreate` section `when`.
- [ ] Favorites row index and load timestamp tracked in `HomeRowsFragment`.
- [ ] `onResume` restore added, guarded by active-section check and `lastFavoriteUpdate` comparison (DEC-04 — localized restore).
- [ ] Verify that an empty result still removes the row via `retrieveItems` without crash (AC-05 — no empty row).

### STEP-03 Add unit tests

Owner: TestCodeWritingAgent. Container: all. Depends on: STEP-01. Status: to_do.

**Objective:** Lock in the request shape and the enum's persisted name.

**Definition of done:** New unit tests pass under `./gradlew :app:testDebugUnitTest` and fail if the filter, item kinds, or serialized name change.

**Technical approach:** Place tests under `app/src/test/kotlin/ui/home/` and `app/src/test/kotlin/preference/`, using the same JUnit/assertion style as the existing suites in `app/src/test/kotlin/ui/playback` and `ui/livetv` (framework to be matched from those files; not re-derived here).

| File/component and symbol | Concrete change or resulting code shape | Integration/compatibility impact | Acceptance/validation |
| --- | --- | --- | --- |
| `app/src/test/kotlin/ui/home/HomeFavoritesRequestTests.kt` (new) | Assert `BrowsingUtils.createHomeFavoritesRequest()` has `IS_FAVORITE` filter, `recursive == true`, null `parentId`, the four item kinds, and DATE_PLAYED-then-SORT_NAME ordering. | Pure function; no Android dependencies expected. | AC-02 / VAL-01 |
| `app/src/test/kotlin/preference/HomeSectionTypeTests.kt` (new) | Assert `HomeSectionType.FAVORITES.serializedName == "favorites"`, all `serializedName` values are unique, and `FAVORITES` is not filtered out by `activeHomesections` logic. | Guards jellyfin-web naming compatibility. | AC-05 / VAL-01 |

#### Implementation Tracker

- [ ] `HomeFavoritesRequestTests` added (AC-02 — query content).
- [ ] `HomeSectionTypeTests` added (AC-05 — stable preference names).
- [ ] Tests pass locally.

### STEP-04 Verify on emulator, build, lint

Owner: TestExecutionAgent. Container: all. Depends on: STEP-02, STEP-03. Status: to_do.

**Objective:** Prove the behavior end to end.

**Definition of done:** Build, lint and unit tests pass and the manual scenarios below behave as stated.

**Technical approach:** Run an Android TV emulator against a Jellyfin server with test data.

Manual scenarios: (1) user with favorites sees the Favorites row at its slot, ordered as specified; (2) user with none sees no row; (3) favorite an item from the details screen, go back, row appears; unfavorite the last one, row disappears on next refresh; (4) in Settings > Home sections, move Favorites to slot 2, restart, placement persists; set to None, row gone; (5) another user without custom slot 7 sees the new default while their other sections are unchanged.

#### Implementation Tracker

- [ ] `./gradlew :app:testDebugUnitTest` passes (VAL-01).
- [ ] `./gradlew :app:assembleDebug :app:lintDebug` and the repo's detekt/ktlint tasks pass (VAL-04).
- [ ] Manual scenarios 1-5 executed and recorded (VAL-02, VAL-03).

## 7. Acceptance and verification matrix

| Acceptance ID | Observable result | Validation ID | Method or command | Expected evidence |
| --- | --- | --- | --- | --- |
| AC-01 | Favorites row visible with default layout | VAL-02 | Emulator scenario 1 and 5 | Screenshot of home with the row |
| AC-02 | Only favorites, ordered, cards open normally | VAL-01, VAL-02 | Unit test on request; emulator selection of a card | Passing tests; details opens |
| AC-03 | Row updates after favorite changes, including from empty | VAL-02 | Emulator scenario 3 | Row appears and disappears as expected |
| AC-04 | Placement configurable and persisted | VAL-03 | Emulator scenario 4 | Placement survives restart |
| AC-05 | No empty row, no crash, other sections unchanged | VAL-01, VAL-02 | Unit tests; emulator scenarios 2 and 5 | Passing tests; no row, no crash log |

## 8. Risks and open decisions

| Risk ID | Concrete failure mode | Mitigation or recovery | Affected steps |
| --- | --- | --- | --- |
| RISK-01 | Mixed Movie, Series, Episode cards render at inconsistent heights in a static-height row. | Verify visually in STEP-04; if needed, use `staticHeight = false` or limit kinds. | STEP-01, STEP-04 |
| RISK-02 | Restore logic inserts the row at the wrong position when other rows were also removed. | Clamp index to adapter size; acceptable cosmetic deviation documented in the PR. | STEP-02 |
| RISK-03 | The new default in slot 7 surprises users who relied on slot 7 being empty. | Easy removal via Settings > Home sections; row hides itself with no favorites. | STEP-01 |

| Open decision | Owner | Impact if unresolved | Required before |
| --- | --- | --- | --- |
| None blocking | n/a | n/a | n/a |

## 9. Execution record

| Record | Current state |
| --- | --- |
| Progress | Not started; resume at STEP-01 |
| Discoveries/deviations | None beyond planning evidence |
| Validation evidence | None |
| Outcomes | Pending |
