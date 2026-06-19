# Architecture

## Purpose

ModularHub is an architecture showcase, not a complex product. Its small knowledge-hub domain provides enough behavior to demonstrate production patterns without allowing business requirements to obscure them.

The architecture optimizes for:

- explicit ownership and dependency direction;
- independently understandable features;
- reactive, lifecycle-safe state;
- replaceable infrastructure behind repository contracts;
- fast local tests with focused device coverage;
- a thin application composition root.

## System overview

```mermaid
flowchart TB
    subgraph Application
        app[":app\nNavigation · Hilt · root theme"]
    end

    subgraph Features
        home["Home"]
        articles["Articles + details"]
        bookmarks["Bookmarks"]
        settings["Settings"]
    end

    subgraph Domain
        usecases["Use cases"]
        repositories["Repository contracts"]
    end

    subgraph Infrastructure
        api["Fake Articles API"]
        room["Room database"]
        prefs["Preferences DataStore"]
    end

    app --> home & articles & bookmarks & settings
    articles --> usecases
    bookmarks --> usecases
    settings --> usecases
    usecases --> repositories
    repositories -. implemented by feature data layers .-> api & room & prefs
```

`:app` is the composition root. It knows feature navigation entry points, infrastructure providers, and concrete repository implementations because an executable application must assemble those pieces. It does not contain feature business logic.

## Layers and responsibilities

### Presentation

Each stateful feature follows the same shape:

```text
Navigation destination
  -> Route composable
  -> lifecycle-aware StateFlow collection
  -> stateless Screen composable
  -> user event callback
  -> ViewModel
```

ViewModels expose immutable UI-state data classes. Mutable flows and coroutine jobs remain private. Screens render state and emit intent; they do not call repositories or make persistence decisions.

### Domain

`:domain` owns repository interfaces and one-purpose use cases. It is a Kotlin/JVM module with no Android framework dependency. Domain contracts use shared models from `:core:model` and `Flow` for observable data.

Use cases provide stable, intention-revealing entry points such as:

- `ObserveArticlesUseCase`
- `RefreshArticlesUseCase`
- `ToggleBookmarkUseCase`
- `ObserveBookmarksUseCase`
- `ObserveSettingsUseCase`
- `UpdateDarkModeUseCase`

### Data and infrastructure

Concrete repositories live with the feature that owns the data behavior:

- `DefaultArticlesRepository` coordinates the fake API and Room.
- `DefaultBookmarksRepository` delegates bookmark operations to Room.
- `DefaultSettingsRepository` delegates settings operations to DataStore.

Shared infrastructure modules own implementation mechanisms, not product policy:

- `:core:network` defines the fake API and DTOs.
- `:core:database` defines Room entities, DAOs, relations, and mappers.
- `:core:datastore` defines preference storage.

Hilt bindings in `:app` connect repository contracts to these implementations.

## Reactive data flows

### Articles refresh

```mermaid
sequenceDiagram
    actor User
    participant UI as ArticlesScreen
    participant VM as ArticlesViewModel
    participant UC as RefreshArticlesUseCase
    participant Repo as ArticlesRepository
    participant API as FakeArticlesApiService
    participant DB as Room ArticleDao

    User->>UI: Open or retry
    UI->>VM: refresh intent
    VM->>UC: invoke()
    UC->>Repo: refreshArticles()
    Repo->>API: getArticles()
    API-->>Repo: DTO list or error
    Repo->>DB: upsert entities
    DB-->>VM: observed article Flow emits
    VM-->>UI: immutable ArticlesUiState
```

Room remains the source of truth. A refresh result reports operation status, while database observation supplies display content. Cached content can therefore remain visible when a later refresh fails.

### Bookmarks

```text
ArticleDetailsScreen
  -> ArticleDetailsViewModel
  -> ToggleBookmarkUseCase
  -> BookmarksRepository
  -> BookmarkDao transaction
  -> Room invalidates article/bookmark queries
  -> article details and bookmarks StateFlows update
```

Bookmarks are separate entities with a foreign key to articles. Article queries project bookmark state, avoiding a second mutable copy in presentation code.

### Settings and theme

```text
SettingsScreen switch
  -> SettingsViewModel
  -> update use case
  -> SettingsRepository
  -> PreferencesSettingsDataSource
  -> DataStore Flow<UserSettings>
  -> SettingsViewModel and MainActivityViewModel
  -> screen state and root ModularHubTheme update
```

The Activity and Settings feature do not depend on each other. They observe the same domain contract for different presentation responsibilities.

## Navigation

Feature modules expose navigation contracts such as `articlesScreen`, `bookmarksScreen`, and `settingsScreen`. Cross-feature navigation is expressed as callbacks:

- Articles emits an article identifier when details should open.
- Bookmarks emits an article identifier rather than navigating into Articles itself.
- Home emits intents to open top-level destinations.

`ModularHubNavHost` in `:app` maps those callbacks to routes. This keeps feature-to-feature knowledge out of feature modules.

## Dependency injection

Hilt ownership is split by infrastructure concern:

| Module | Provides |
|---|---|
| `NetworkModule` | `ArticlesApiService` |
| `DatabaseModule` | `AppDatabase`, `ArticleDao`, `BookmarkDao` |
| `DataStoreModule` | preference `DataStore`, `SettingsDataSource` |
| `DispatcherModule` | qualified coroutine dispatchers |
| `RepositoryModule` | repository interface → implementation bindings |

Constructor injection is used for ViewModels and use cases. Singleton scope is limited to shared infrastructure and repository instances.

## Concurrency and errors

- ViewModels launch work in `viewModelScope`.
- Repository I/O is moved through an injected, qualified I/O dispatcher where orchestration requires it.
- Cancellation is always rethrown rather than converted to a user-facing failure.
- Expected operation failures cross the Articles boundary as `DataResult`.
- Presentation converts failures into immutable error state and exposes explicit retry or dismiss events.
- Duplicate bookmark/settings actions are suppressed while the matching operation is active.

## Persistence

Room stores articles and bookmarks in a versioned database. The exported schema is committed under `core/database/schemas` to support future migration verification.

Preferences DataStore stores:

- dark mode;
- dynamic color;
- first-launch completion.

Backup rules explicitly include the Room database and DataStore directory because the sample stores no credentials or server-authoritative data.

## Architectural invariants

Changes should preserve these properties:

1. No feature module has a project dependency on another feature module.
2. Android framework APIs do not enter `:domain`, `:core:model`, `:core:common`, or `:core:network`.
3. Navigation route composition remains in `:app` or a feature's own navigation package.
4. Presentation depends on use cases, not DAOs, API services, or DataStore.
5. Repository implementations are the only layer coordinating multiple data sources.
6. Exposed UI state is immutable and collected with lifecycle awareness.
7. Shared UI primitives are owned by core UI/design modules rather than copied across features.

## Deliberate tradeoffs

- Repository implementations live in feature modules, so `:app` knows those implementations for Hilt binding. A larger product might split `:feature:x:data` into separate Gradle modules.
- A single shared `:domain` module keeps this teaching project navigable. At enterprise scale, domain contracts may be partitioned by capability.
- The fake API avoids Retrofit and backend concerns; replacing it requires a new `ArticlesApiService` implementation, not presentation changes.
- Binary dark mode is intentionally simple. A production preference commonly supports light, dark, and system modes.
- `:core:ui` remains a narrow extension point because the current features share design primitives but little screen-level UI.

These choices keep the module graph representative without manufacturing complexity solely to increase module count.
