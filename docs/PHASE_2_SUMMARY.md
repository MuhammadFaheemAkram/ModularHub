# Phase 2 — Shared Infrastructure

## Phase Goal

Build the reusable data and domain foundation behind the Phase 1 navigation shell. Keep external data sources replaceable, make Room the observable source of truth, retain an Android-free domain module, and wire all concrete ownership through Hilt without connecting unfinished feature screens.

## What Was Implemented

- Added `DataResult`, dispatcher qualifiers, and coroutine dependencies to `:core:common`.
- Added `ArticlesApiService`, `ArticleDto`, deterministic fake content, simulated latency, and optional failure behavior to `:core:network`.
- Added Room entities, relationship metadata, reactive DAOs, `AppDatabase`, database-model mapping, and an exported version-1 schema to `:core:database`.
- Added a preference DataStore source for dark mode, dynamic color, and first-launch state to `:core:datastore`.
- Added Android-free `ArticlesRepository`, `BookmarksRepository`, and `SettingsRepository` contracts.
- Added all six planned domain use cases with constructor injection.
- Added feature-owned repository implementations under each feature's `data/` package.
- Added Hilt `DatabaseModule`, `NetworkModule`, `DataStoreModule`, `DispatcherModule`, and `RepositoryModule` at the app composition root.
- Added reusable fake repositories, model fixtures, and a main-dispatcher rule in `:core:testing`.
- Added focused fake API, repository, use-case, coroutine, and Flow tests.

## Android Concepts Demonstrated

- Repository pattern and dependency inversion
- Room entities, foreign keys, DAOs, transactions, Flow queries, and schema export
- Preference DataStore with typed keys and transactional edits
- Coroutines with injected dispatchers and cancellation preservation
- Cold Flow contracts and Turbine testing
- Hilt modules, qualifiers, singleton ownership, and graph composition
- KSP code generation for Room and Dagger factories
- Fake network boundaries for deterministic offline development
- Feature-owned data implementations without feature-to-feature dependencies

## Data Flow

Articles use an offline-first read path:

```text
RefreshArticlesUseCase
  -> ArticlesRepository
  -> FakeArticlesApiService
  -> ArticleDao.upsertArticles()
  -> Room articles table
  -> ArticleDao Flow
  -> repository mapping
  -> ObserveArticlesUseCase
```

Bookmarks remain attached to the same Room source of truth:

```text
ToggleBookmarkUseCase
  -> BookmarksRepository
  -> BookmarkDao transactional toggle
  -> bookmarks table changes
  -> Room invalidates article/bookmark queries
  -> updated Flow emissions
```

Settings use a separate preference stream:

```text
UpdateDarkModeUseCase
  -> SettingsRepository
  -> SettingsDataSource
  -> Preferences DataStore
  -> UserSettings Flow
  -> ObserveSettingsUseCase
```

No Compose screen consumes these streams yet; presentation integration belongs to the relevant feature phases.

## Important Files Added

- `core/common/.../DataResult.kt`
- `core/common/.../Dispatchers.kt`
- `core/network/.../ArticlesApiService.kt`
- `core/network/.../FakeArticlesApiService.kt`
- `core/database/.../AppDatabase.kt`
- `core/database/.../ArticleDao.kt`
- `core/database/.../BookmarkDao.kt`
- `core/database/schemas/.../1.json`
- `core/datastore/.../PreferencesSettingsDataSource.kt`
- `domain/.../repository/` repository contracts
- `domain/.../usecase/` domain use cases
- `feature/*/.../data/` repository implementations
- `app/.../di/` Hilt ownership modules
- `core/testing/.../FakeRepositories.kt`
- `core/testing/.../MainDispatcherRule.kt`

## Important Classes Added

- `DataResult`, `ModularDispatcher`, and `DispatcherQualifier`
- `ArticlesApiService`, `FakeArticlesApiService`, and `ArticleDto`
- `ArticleEntity`, `BookmarkEntity`, `ArticleWithBookmark`, and `AppDatabase`
- `ArticleDao` and `BookmarkDao`
- `SettingsDataSource` and `PreferencesSettingsDataSource`
- `ArticlesRepository`, `BookmarksRepository`, and `SettingsRepository`
- `ObserveArticlesUseCase`, `RefreshArticlesUseCase`, `ToggleBookmarkUseCase`, `ObserveBookmarksUseCase`, `ObserveSettingsUseCase`, and `UpdateDarkModeUseCase`
- `DefaultArticlesRepository`, `DefaultBookmarksRepository`, and `DefaultSettingsRepository`
- `DatabaseModule`, `NetworkModule`, `DataStoreModule`, `DispatcherModule`, and `RepositoryModule`
- `FakeArticlesRepository`, `FakeBookmarksRepository`, `FakeSettingsRepository`, and `MainDispatcherRule`

## Folder Structure Changes

```text
app/src/main/.../di/
├── DatabaseModule.kt
├── DataStoreModule.kt
├── DispatcherModule.kt
├── NetworkModule.kt
└── RepositoryModule.kt

core/
├── common/src/main/.../
├── database/
│   ├── schemas/
│   └── src/main/.../
├── datastore/src/main/.../
├── network/src/{main,test}/.../
└── testing/src/main/.../

domain/src/{main,test}/.../

feature/
├── articles/src/{main,test}/.../data/
├── bookmarks/src/{main,test}/.../data/
└── settings/src/{main,test}/.../data/
```

## Interview Notes

- A repository contract belongs inward, while its implementation belongs near the data sources and feature ownership it coordinates.
- Room is the read source of truth: network refreshes write to the database instead of pushing ephemeral API values directly to UI.
- A Hilt module at the composition root can bind implementations without making domain code Android-aware.
- Dispatcher injection makes threading policy explicit and repository tests deterministic.
- Catching `Throwable` around I/O must preserve `CancellationException`; otherwise coroutine cancellation becomes an application error.
- Exported Room schemas are reviewable architecture artifacts and are required for reliable future migration testing.
- DataStore exposes one coherent preference stream instead of scattering synchronous preference reads across UI code.

## Learning Checklist

- [x] Trace an article refresh from API DTO to Room entity to domain model.
- [x] Explain why repository interfaces are in the Android-free `:domain` module.
- [x] Explain why the feature repository implementations do not create feature-to-feature dependencies.
- [x] Identify the owner and lifetime of every Hilt-provided dependency.
- [x] Verify Room queries expose `Flow` and bookmark toggling is transactional.
- [x] Verify DataStore stores all three planned settings.
- [x] Test success and error paths in the fake API and articles repository.
- [x] Test use-case and settings Flow emissions with Turbine.
- [x] Build the app and all modules successfully.

## Future Improvements

- Add the Articles ViewModel, immutable UI state, search, refresh behavior, and lifecycle-aware Compose collection in Phase 3.
- Add in-memory Room instrumentation tests and the full bookmark presentation flow in Phase 4.
- Connect DataStore settings to the app theme and add persistence tests in Phase 5.
- Add migrations when the Room schema version changes.
- Replace the fake API with a real transport behind the unchanged `ArticlesApiService` contract if the showcase expands.
- Move shared DI wiring into dedicated data modules if the application grows beyond the current feature count.
- Document the complete dependency graph and CI test matrix in Phase 6.
