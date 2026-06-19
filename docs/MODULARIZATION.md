# Modularization

## Why modularize

Modularization turns architectural intent into build-time constraints. In a single module, a developer can bypass an intended layer with one import. In ModularHub, Gradle project boundaries make many invalid dependencies impossible unless the build graph is deliberately changed.

The project uses modules to improve:

- **ownership:** each feature or shared capability has a clear home;
- **isolation:** features cannot reach into one another's implementation;
- **change safety:** dependencies document the likely impact of a change;
- **testability:** Android-free logic runs as fast JVM tests;
- **build scalability:** Gradle can cache and execute work at module granularity;
- **learning:** each module is small enough to inspect independently.

## Module taxonomy

### Application module

`:app` assembles the product. It owns the Android application entry point, root navigation, root theme observation, and Hilt provider modules. It may depend on every feature entry point but should not absorb feature logic.

### Feature modules

Feature modules are vertical slices:

```text
feature/<name>/
└── src/main/kotlin/.../
    ├── data/          # concrete repository when the feature owns one
    ├── navigation/    # route constants and NavGraphBuilder entry point
    └── presentation/  # Route, Screen, ViewModel, and UI state
```

Shared repository contracts and use cases live in `:domain`, which is the “equivalent modular structure” chosen here instead of duplicating a domain package inside every feature.

### Core modules

Core modules represent stable horizontal capabilities:

- model and common language;
- network, database, and preference infrastructure;
- design-system and shared UI ownership;
- reusable testing support.

A core module must not become a miscellaneous dumping ground. Code belongs in core only when multiple consumers genuinely share the same abstraction or ownership concern.

### Domain module

`:domain` contains Android-independent contracts and use cases. Feature presentation depends inward on this module; data implementations implement its repository interfaces.

### Build logic

`build-logic` is an included build containing convention plugins. It centralizes repeated SDK, Java, Compose, and dependency policy while keeping individual module build files readable.

## Feature isolation

No feature module depends directly on another feature module. A feature exposes only what another layer needs to compose it:

- a route or route builder;
- a `NavGraphBuilder` extension;
- callbacks representing navigation intent.

For example, Bookmarks does not import the Articles navigation package. It calls `onOpenArticle(articleId)`, and `:app` decides that Articles details satisfy that intent.

This prevents transitive feature coupling and allows a feature's internal presentation/data organization to change without forcing sibling recompilation.

## Dependency policy

Allowed high-level directions:

```text
:app
  -> feature modules
  -> domain and core infrastructure

feature modules
  -> :domain
  -> selected core modules

:domain
  -> :core:common
  -> :core:model

core infrastructure
  -> :core:model when shared models are required
```

Prohibited directions:

- feature → feature;
- domain → feature;
- core → feature;
- domain → Android framework;
- presentation → DAO/API/DataStore;
- data implementation → presentation.

Test-only dependencies may point to `:core:testing`. The domain test suite uses the testing module, whose fakes implement domain contracts; this affects test compilation only, not production dependency direction.

## Public boundaries

Kotlin visibility and Gradle dependencies work together:

- repository interfaces are public domain APIs;
- concrete repositories are visible for app-level Hilt binding;
- UI state and screen event contracts are public to their owning route/tests;
- navigation entry points form each feature's integration surface;
- DAOs and data sources are consumed only by data/composition layers.

Not every package needs a separate Gradle module. A new boundary is justified when it needs independent ownership, dependency constraints, reuse, build isolation, or test configuration.

## Dependency management

The version catalog in `gradle/libs.versions.toml` is the single location for external dependency and plugin versions. Type-safe project accessors make module dependencies explicit (`projects.core.database`, for example).

Convention plugins provide three build profiles:

- `modularhub.android.library`
- `modularhub.android.library.compose`
- `modularhub.kotlin.library`

This avoids copy-pasted SDK and compiler configuration while retaining a small, inspectable build system.

Gradle parallel execution and configuration cache are enabled because the project graph is decoupled enough to benefit from them.

## Benefits demonstrated

- Articles can coordinate API and Room without exposing either to its ViewModel.
- Bookmark changes propagate to two independent features through Room invalidation.
- Settings change the app theme without a dependency from Settings to the Activity.
- Fake repositories test domain and ViewModels without Android runtime or storage.
- Infrastructure tests can target only Room/DataStore modules on a device.
- A change to Home does not require Articles, Bookmarks, or Settings source dependencies.

## Costs and tradeoffs

- More modules create more Gradle files and dependency decisions.
- Cross-feature navigation requires explicit callbacks and app-level wiring.
- Hilt bindings in the app know concrete feature data implementations.
- Shared-domain modules can become broad if contracts are not curated.
- Very small modules can add ceremony without meaningful isolation.

Convention plugins and the version catalog reduce configuration repetition, but they do not remove the need to design boundaries deliberately.

## Adding a feature

1. Create `:feature:<name>` and include it in `settings.gradle.kts`.
2. Choose the Compose library convention plugin if it owns UI.
3. Add only the core/domain dependencies the feature needs.
4. Define repository contracts/use cases in `:domain` when the capability crosses presentation and data.
5. Keep concrete data behavior in the owning feature.
6. Export a navigation entry point and callbacks—not another feature dependency.
7. Compose the destination and Hilt bindings in `:app`.
8. Add JVM tests close to logic and device tests only where Android behavior matters.
9. Update `DEPENDENCY_GRAPH.md` and verify the full build.

## Boundary review checklist

- Does the change introduce a feature-to-feature project dependency?
- Can the domain API be expressed without Android types?
- Is a repository hiding infrastructure rather than merely forwarding UI state?
- Is shared code truly shared and owned by the proposed core module?
- Can the module be tested without assembling the entire application?
- Is navigation intent represented without leaking destination implementation?
- Does the dependency graph remain acyclic for production configurations?
