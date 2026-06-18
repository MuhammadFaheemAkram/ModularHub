# ModularHub

ModularHub is a production-inspired Android architecture showcase wrapped in a deliberately small knowledge-hub app. Its purpose is to make module boundaries, dependency direction, build conventions, feature isolation, and test strategy easy to inspect without hiding them behind business complexity.

> Project status: **Phase 4 complete — Bookmarks feature.** Articles can be bookmarked from details, observed from Room, opened, and removed from a dedicated feature.

## Why modularization matters

As an Android codebase and its team grow, a single application module becomes expensive to understand, build, test, and change. ModularHub separates stable capabilities from independently owned features so that:

- dependencies remain explicit;
- feature code cannot casually reach into another feature;
- Android-free models and domain logic stay reusable and fast to test;
- shared UI has a single design-system owner;
- Gradle can configure, compile, and cache smaller units of work;
- each module has a narrow reason to change.

Modularization adds build configuration and boundary design work, so the project uses convention plugins and a version catalog to keep that cost visible and controlled.

## Module diagram

```mermaid
flowchart TD
    app[":app — composition root"]
    home[":feature:home"]
    articles[":feature:articles"]
    bookmarks[":feature:bookmarks"]
    settings[":feature:settings"]
    domain[":domain — Android-free contracts"]
    model[":core:model"]
    design[":core:designsystem"]
    ui[":core:ui"]
    common[":core:common"]
    network[":core:network"]
    database[":core:database"]
    datastore[":core:datastore"]
    testing[":core:testing"]

    app --> home & articles & bookmarks & settings
    app --> common & network & database & datastore & domain
    home --> design
    articles --> design & common & network & database & domain
    bookmarks --> design & database & domain
    settings --> design & datastore & domain
    ui --> design
    domain --> common & model
    database --> model
    datastore --> model
    testing --> domain & model
```

Feature data implementations depend on shared infrastructure and Android-free repository contracts. No feature depends on another feature; `:app` sees their public entry points only to compose navigation and Hilt bindings.

## Architecture

```mermaid
flowchart LR
    compose["Stateless Compose UI"] --> presentation["Presentation / StateFlow"]
    presentation --> usecases["Domain use cases"]
    usecases --> contracts["Repository contracts"]
    contracts --> implementations["Data implementations"]
    implementations --> sources["Network · Room · DataStore"]
    sources --> implementations --> presentation
```

Phase 2 implements this flow through repositories and use cases. The Compose screens remain placeholders until their feature phase connects immutable UI state and ViewModels.

Architecture rules:

- `:app` is the composition root and owns cross-feature navigation.
- Feature modules expose navigation entry functions and never depend on one another.
- `:domain`, `:core:model`, `:core:common`, and `:core:network` are plain Kotlin modules.
- Repositories hide Room, DataStore, and network implementation details.
- UI state will be immutable and exposed through `StateFlow`.
- Composables receive state and events; business logic belongs outside Compose.

## Modules

| Module | Responsibility |
|---|---|
| `:app` | Application class, Hilt setup, navigation host, app entry point |
| `:core:common` | Shared results, dispatchers, extensions, and utilities |
| `:core:designsystem` | Material 3 theme, typography, colors, reusable components and states |
| `:core:ui` | Shared feature-facing UI helpers and lifecycle collection utilities |
| `:core:network` | Fake API contracts, DTOs, and network implementations |
| `:core:database` | Room database, entities, and DAOs |
| `:core:datastore` | Preference DataStore implementation |
| `:core:model` | Shared immutable models |
| `:core:testing` | Fakes, test dispatchers, and test utilities |
| `:domain` | Android-free repository contracts and use cases |
| `:feature:home` | Welcome experience and feature discovery |
| `:feature:articles` | Article list, search, states, and article details |
| `:feature:bookmarks` | Room-backed saved articles |
| `:feature:settings` | DataStore-backed theme and app preferences |
| `build-logic` | Reusable Android, Compose, and Kotlin Gradle conventions |

## Tech stack

- Kotlin and Kotlin DSL
- Jetpack Compose with Material 3
- Navigation Compose
- MVVM with immutable UI state
- Hilt and KSP
- Coroutines, Flow, and StateFlow
- Room and DataStore
- JUnit, Turbine, test fakes, and Compose UI tests
- Gradle version catalog, convention plugins, parallel execution, and configuration cache

The fake API, Room database, preference DataStore, repository implementations, use cases, test fakes, and Turbine suites are active. ViewModels and Compose UI tests arrive with their owning features.

## Feature overview

- **Home:** welcome content, a recent-article card, and feature entry points.
- **Articles:** API-backed Room list with search, refresh, loading/error/empty states, and article-detail navigation.
- **Bookmarks:** reactive Room-backed saved articles with open and remove actions.
- **Settings:** disabled theme controls ready for DataStore persistence.

The shell is navigable now; production state and data behavior arrive in their dedicated phases.

## Dependency management

Dependency and plugin versions live in `gradle/libs.versions.toml`. Repeated build policy lives in the included `build-logic` build:

- `modularhub.android.library`
- `modularhub.android.library.compose`
- `modularhub.kotlin.library`

This keeps SDK levels, Java compatibility, Compose setup, and common dependencies consistent without a large root build script.

## How to run

1. Open the repository in the latest stable Android Studio.
2. Use Android SDK 36.1 and JDK 17 or newer.
3. Let Gradle sync the version-catalog dependencies.
4. Run the `app` configuration on an emulator or device running Android 7.0 (API 24) or newer.

Command-line build:

```bash
./gradlew :app:assembleDebug
```

## Testing

Run local unit tests across the project:

```bash
./gradlew test
```

Run connected Compose and Room instrumentation tests after those suites are added:

```bash
./gradlew connectedDebugAndroidTest
```

The current suite covers the fake API, repository mapping/delegation, domain use cases, and Flow emissions with Turbine. Article presentation tests arrive in Phase 3, Room/bookmark instrumentation tests in Phase 4, and settings/DataStore tests in Phase 5.

## Roadmap

- [x] Phase 1 — module foundation, conventions, Hilt, theme, navigation shell
- [x] Phase 2 — network, database, DataStore, domain contracts, repositories, DI
- [x] Phase 3 — articles data flow, search, loading/error/empty states, tests
- [x] Phase 4 — Room bookmarks, bookmark flows, tests
- [ ] Phase 5 — DataStore settings and persisted theme behavior
- [ ] Phase 6 — complete open-source documentation, CI, and final cleanup

Learning notes: [`PHASE_1_SUMMARY.md`](docs/PHASE_1_SUMMARY.md) · [`PHASE_2_SUMMARY.md`](docs/PHASE_2_SUMMARY.md) · [`PHASE_3_SUMMARY.md`](docs/PHASE_3_SUMMARY.md) · [`PHASE_4_SUMMARY.md`](docs/PHASE_4_SUMMARY.md)
