# ModularHub

ModularHub is a production-inspired Android architecture showcase presented as a deliberately small knowledge hub. The business surface stays compact—articles, bookmarks, and appearance settings—so the module boundaries, dependency direction, state management, persistence, testing, and build design remain easy to inspect.

> **Status:** all six implementation phases are complete. The app, local tests, device tests, documentation, and Android CI workflow are in place.

## What this project demonstrates

- Feature-oriented multi-module architecture without feature-to-feature dependencies
- Android-free repository contracts and use cases in `:domain`
- MVVM with immutable UI state, `StateFlow`, and lifecycle-aware collection
- Stateless Jetpack Compose screens backed by Hilt ViewModels
- A Room-backed offline source of truth for articles and bookmarks
- Preferences DataStore-backed appearance settings and app-wide theme persistence
- Fake network behavior with delay and deterministic failure simulation
- Shared Material 3 design-system components
- JVM, Flow, ViewModel, Room, DataStore, and Compose UI tests
- A version catalog, convention plugins, configuration cache, and parallel Gradle execution
- GitHub-ready contribution guidance, issue forms, security policy, and CI

## Features

| Feature | Architecture purpose |
|---|---|
| Home | Demonstrates a lightweight navigation entry feature. |
| Articles | Exercises fake API → repository → Room → Flow → ViewModel → Compose, including search and loading/error/empty states. |
| Article details | Observes one Room record and exposes bookmark/unbookmark intent. |
| Bookmarks | Reactively renders and removes Room-backed saved articles. |
| Settings | Persists dark mode and dynamic color through DataStore and updates the root app theme. |

## Architecture

```mermaid
flowchart LR
    ui["Stateless Compose UI"] --> vm["Hilt ViewModel\nImmutable StateFlow"]
    vm --> usecase["Domain use cases"]
    usecase --> contract["Repository contracts"]
    contract --> repository["Feature-owned repository implementations"]
    repository --> sources["Fake API · Room · DataStore"]
    sources --> repository
    repository --> vm
```

Room is the source of truth for article and bookmark content. Network refreshes write to Room; screens observe database `Flow`s rather than network responses. Settings follow the same reactive shape with DataStore as their persisted source.

Navigation is composed only in `:app`. Each feature exports a navigation entry function and emits callbacks for destinations owned elsewhere, so feature modules never depend directly on one another.

See [Architecture](docs/ARCHITECTURE.md) for the full data flows and design decisions.

## Module graph

```mermaid
flowchart TD
    app[":app"] --> home[":feature:home"]
    app --> articles[":feature:articles"]
    app --> bookmarks[":feature:bookmarks"]
    app --> settings[":feature:settings"]
    app --> common[":core:common"]
    app --> database[":core:database"]
    app --> datastore[":core:datastore"]
    app --> design[":core:designsystem"]
    app --> network[":core:network"]
    app --> domain[":domain"]

    home --> design
    articles --> common & database & design & network & domain
    bookmarks --> database & design & domain
    settings --> datastore & design & domain
    domain --> common & model[":core:model"]
    database --> model
    datastore --> model
    ui[":core:ui"] --> design
    testing[":core:testing"] --> domain & model
```

An arrow means “depends on.” The direct project dependency table is documented in [Dependency Graph](docs/DEPENDENCY_GRAPH.md).

## Modules

| Module | Ownership |
|---|---|
| `:app` | Application class, Activity, root theme state, navigation host, and Hilt composition root |
| `:domain` | Repository interfaces and focused use cases; no Android framework dependency |
| `:core:common` | Result types, dispatcher qualifiers, and shared coroutine contracts |
| `:core:model` | Immutable models shared across boundaries |
| `:core:network` | Fake API contract, DTOs, delay simulation, and optional failures |
| `:core:database` | Room database, entities, DAOs, relations, and mappers |
| `:core:datastore` | Preferences DataStore abstraction and implementation |
| `:core:designsystem` | Material 3 theme, colors, typography, and reusable components/states |
| `:core:ui` | Shared UI boundary that re-exports design-system primitives for future cross-feature UI |
| `:core:testing` | Repository fakes, deterministic fixtures, Turbine, and main-dispatcher support |
| `:feature:home` | Welcome and top-level feature discovery |
| `:feature:articles` | Article data implementation, list/details presentation, state, and navigation contract |
| `:feature:bookmarks` | Bookmark data implementation, presentation, state, and navigation contract |
| `:feature:settings` | Settings data implementation, presentation, state, and navigation contract |
| `build-logic` | Android library, Compose library, and Kotlin/JVM convention plugins |

## Architectural rules

1. Feature modules do not depend on other feature modules.
2. `:app` owns cross-feature navigation and concrete dependency bindings.
3. `:domain` and Kotlin core modules remain free of Android framework APIs.
4. Repositories hide network, database, and preference details from presentation code.
5. ViewModels expose immutable `StateFlow` UI state.
6. Routes collect state with `collectAsStateWithLifecycle`; screens receive state and events.
7. Composables contain rendering behavior, not business decisions.
8. Shared versions live in the version catalog; repeated build policy lives in convention plugins.

The reasoning, benefits, and tradeoffs are in [Modularization](docs/MODULARIZATION.md).

## Tech stack

- Kotlin 2.2 and Kotlin DSL
- Jetpack Compose, Material 3, and Navigation Compose
- MVVM, Coroutines, Flow, and StateFlow
- Hilt with KSP
- Room and Preferences DataStore
- JUnit 4, Turbine, coroutine test utilities, Room tests, and Compose UI tests
- Gradle 9.4.1, Android Gradle Plugin 9.2.1, version catalogs, and included-build convention plugins
- GitHub Actions with Gradle caching and emulator-backed instrumentation tests

Exact dependency versions are centralized in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Project layout

```text
ModularHub/
├── app/
├── build-logic/
├── core/
│   ├── common/
│   ├── database/
│   ├── datastore/
│   ├── designsystem/
│   ├── model/
│   ├── network/
│   ├── testing/
│   └── ui/
├── domain/
├── feature/
│   ├── articles/
│   ├── bookmarks/
│   ├── home/
│   └── settings/
├── docs/
└── .github/
```

## Getting started

Prerequisites:

- Android Studio with Android SDK 36.1 installed
- JDK 21; the project pins its Gradle daemon toolchain to Java 21
- An emulator or device on Android 7.0 / API 24 or newer for running the app

Open the repository in Android Studio and run the `app` configuration, or build from the command line:

```bash
./gradlew :app:assembleDebug
```

Install the resulting debug build through Android Studio or with ADB:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Testing

Run every local JVM unit test:

```bash
./gradlew test
```

Run static analysis and build the app:

```bash
./gradlew :app:lintDebug :app:assembleDebug
```

With an emulator or device connected, run every module that owns instrumentation or Compose tests:

```bash
./gradlew \
  :core:database:connectedDebugAndroidTest \
  :core:datastore:connectedDebugAndroidTest \
  :feature:articles:connectedDebugAndroidTest \
  :feature:bookmarks:connectedDebugAndroidTest \
  :feature:settings:connectedDebugAndroidTest
```

The test suite covers fake network behavior, repository mapping and delegation, use cases, Flow emissions with Turbine, ViewModel state, Room relations and bookmark operations, DataStore persistence, and Compose rendering/actions. See [Testing](docs/TESTING.md) for the matrix and focused commands.

## Continuous integration

The [Android CI workflow](.github/workflows/android-ci.yml) runs on pushes to `main`, pull requests, and manual dispatches. It has two jobs:

1. Repository-wide unit tests, app lint, and debug assembly on Ubuntu.
2. Connected tests for the five modules that own instrumentation suites on a hardware-accelerated Android emulator.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Modularization](docs/MODULARIZATION.md)
- [Testing](docs/TESTING.md)
- [Dependency graph](docs/DEPENDENCY_GRAPH.md)
- [Roadmap](docs/ROADMAP.md)
- [Phase 1 summary](docs/PHASE_1_SUMMARY.md)
- [Phase 2 summary](docs/PHASE_2_SUMMARY.md)
- [Phase 3 summary](docs/PHASE_3_SUMMARY.md)
- [Phase 4 summary](docs/PHASE_4_SUMMARY.md)
- [Phase 5 summary](docs/PHASE_5_SUMMARY.md)
- [Phase 6 summary](docs/PHASE_6_SUMMARY.md)

## Roadmap status

- [x] Phase 1 — module foundation and build conventions
- [x] Phase 2 — shared infrastructure, domain contracts, and dependency injection
- [x] Phase 3 — Articles feature and presentation tests
- [x] Phase 4 — Room-backed bookmarks and tests
- [x] Phase 5 — DataStore-backed settings and persisted theme
- [x] Phase 6 — documentation, CI, open-source files, and final cleanup

Future ideas are deliberately kept outside the finished showcase scope; see [Roadmap](docs/ROADMAP.md).

## Contributing and security

Contributions are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md) before opening a pull request. Please report vulnerabilities privately according to [SECURITY.md](SECURITY.md).

## License

ModularHub is available under the [Apache License 2.0](LICENSE).
