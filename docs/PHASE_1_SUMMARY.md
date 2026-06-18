# Phase 1 — Module Foundation

## Phase Goal

Turn the fresh single-module Android template into a compiling, navigable multi-module foundation. Establish dependency direction and reusable build policy before adding repositories or business behavior.

## What Was Implemented

- Registered the complete `app`, `core`, `domain`, and `feature` module structure.
- Added a centralized Gradle version catalog and an included `build-logic` build.
- Created convention plugins for Android libraries, Compose libraries, and plain Kotlin libraries.
- Configured Hilt with an application class and injected activity entry point.
- Moved Material 3 colors, typography, theme, components, and common UI states into `:core:designsystem`.
- Added shared immutable `Article`, `Bookmark`, and `UserSettings` models.
- Added isolated feature navigation contracts and placeholder Home, Articles, Article Details, Bookmarks, and Settings screens.
- Kept cross-feature navigation and application composition inside `:app`.
- Enabled Gradle parallel execution and retained configuration-cache support.

## Android Concepts Demonstrated

- Gradle multi-project builds and type-safe project accessors
- Version catalogs for dependency governance
- Convention plugins for scalable build configuration
- Android library modules versus plain Kotlin/JVM modules
- Jetpack Compose and Material 3 design systems
- Navigation Compose with feature-owned graph entry points
- Hilt application and activity setup with KSP
- Dependency inversion through module boundaries
- Composition root ownership in the application module

## Data Flow

Phase 1 has no repository-backed data flow by design. Its UI event flow is:

```text
User tap
  -> stateless feature callback
  -> :app NavController
  -> feature-owned navigation destination
  -> placeholder composable
```

This proves navigation isolation without letting one feature import another. StateFlow, repositories, use cases, Room, and DataStore join the flow in later phases.

## Important Files Added

- `settings.gradle.kts` — full module registration and included build
- `gradle/libs.versions.toml` — dependency and plugin versions
- `build-logic/` — shared Gradle conventions
- `app/.../navigation/ModularHubNavHost.kt` — cross-feature graph composition
- `core/designsystem/.../theme/Theme.kt` — app-wide Material theme
- `core/designsystem/.../component/Components.kt` — shared UI primitives
- `core/model/.../Models.kt` — Android-free shared models
- `feature/*/.../navigation/` — feature-owned navigation contracts
- `README.md` — architecture overview and project guide

## Important Classes Added

- `ModularHubApplication`
- `MainActivity`
- `ModularHubApp`
- `ModularHubNavHost`
- `ModularHubTheme`
- `Article`, `Bookmark`, and `UserSettings`
- `HomeScreen`, `ArticlesScreen`, `ArticleDetailsScreen`, `BookmarksScreen`, and `SettingsScreen`
- `AndroidLibraryConventionPlugin`, `AndroidComposeLibraryConventionPlugin`, and `KotlinLibraryConventionPlugin`

## Folder Structure Changes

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
└── gradle/
```

Feature source sets use `presentation/` and `navigation/` now. Their `data/` and feature-specific `domain/` packages will be added only when those layers contain real code.

## Interview Notes

- A module boundary is useful when it enforces ownership or dependency direction, not merely because it creates another folder.
- `:app` is a composition root: it knows the feature entry points, but feature modules do not know one another.
- A plain Kotlin `:domain` module makes accidental Android framework coupling a compile-time error.
- Convention plugins reduce drift between modules and make organization-wide build rules reviewable in one place.
- Navigation callbacks invert control: a feature announces an intent while the app decides which destination satisfies it.
- Empty infrastructure modules are intentional in this phase; adding fake production code would weaken the phase boundaries and learning story.

## Learning Checklist

- [x] Explain the difference between an application, Android library, and Kotlin/JVM module.
- [x] Trace every current project dependency from `:app` to a leaf module.
- [x] Verify that no feature declares another feature as a dependency.
- [x] Identify why the app module owns the navigation host.
- [x] Locate shared SDK and Compose configuration in `build-logic`.
- [x] Locate external dependency versions in the version catalog.
- [x] Build the debug APK successfully.

## Future Improvements

- Add dispatcher qualifiers, result wrappers, and coroutine dependencies in Phase 2.
- Implement Room, DataStore, fake API services, repository contracts, use cases, and DI ownership in Phase 2.
- Replace placeholder UI state with immutable StateFlow-driven ViewModels in Phases 3–5.
- Add unit, Flow, Room, and Compose tests beside the behavior they verify.
- Replace text navigation glyphs with design-system icons after establishing an icon policy.
- Remove the temporary AGP/KSP source-set compatibility flag when KSP registers generated sources through the AGP API.
- Add full architecture, modularization, testing, dependency graph, open-source, and CI documentation in Phase 6.
