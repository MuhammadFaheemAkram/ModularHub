# Roadmap

## Showcase completion

The original six-phase ModularHub plan is complete.

- [x] Phase 1 — module foundation, version catalog, convention plugins, Hilt, theme, and navigation shell
- [x] Phase 2 — fake network, Room, DataStore, repositories, use cases, and dependency injection
- [x] Phase 3 — Articles feature, search, loading/error/empty states, and presentation tests
- [x] Phase 4 — bookmark/unbookmark flow, Room-backed Bookmarks feature, and database tests
- [x] Phase 5 — Settings feature, persisted theme state, and DataStore tests
- [x] Phase 6 — final documentation, CI, open-source files, and cleanup

The project now meets its intended portfolio and learning-resource scope. Items below are optional extensions, not unfinished Phase 6 requirements.

## Near-term quality extensions

- Add screenshot/golden tests for light, dark, and dynamic-color themes.
- Add accessibility assertions and TalkBack-focused content descriptions.
- Add Room migration tests when schema version 2 is introduced.
- Introduce a light/dark/system theme preference rather than a binary switch.
- Add undo support for bookmark removal.
- Add search debounce and saved search state.
- Add code coverage reporting with module-level thresholds chosen for behavior value rather than raw percentage.

## Build and performance extensions

- Add Compose stability reports and compiler metrics in a diagnostic CI task.
- Add Macrobenchmark and Baseline Profile modules for startup and scroll performance.
- Compare configuration-cache and incremental build timings as the graph grows.
- Add dependency analysis to identify unused or incorrectly scoped dependencies.
- Split large feature data/presentation layers into submodules only after measured build or ownership pressure justifies it.

## Architecture experiments

- Replace the fake API with a Retrofit implementation while preserving `ArticlesApiService` and repository behavior.
- Introduce paging to demonstrate cached remote data at larger scale.
- Add typed navigation once the chosen Navigation Compose API is adopted across all destinations.
- Explore per-feature domain modules for a larger product variant.
- Extract Kotlin Multiplatform-compatible model/domain modules to demonstrate shared business logic.
- Model one dynamic-feature delivery boundary and document its operational tradeoffs.

## Delivery and operations

- Add release signing through protected GitHub environments and repository secrets.
- Publish versioned APK artifacts and generated release notes from tags.
- Add Dependabot or Renovate with grouped Android/Kotlin dependency updates.
- Add static security scanning and dependency review for pull requests.
- Add a sample release checklist and Play internal-track deployment workflow.

## Product extensions

Business features should remain subordinate to the architecture-learning goal. Suitable additions are those that exercise a new pattern:

- article categories to demonstrate saved filters;
- offline freshness metadata to demonstrate cache policy;
- user notes to demonstrate schema migration and conflict policy;
- onboarding to consume the existing first-launch preference;
- share/deep-link handling to expand navigation contracts.

## Decision rule

Before adding an item, ask:

1. Does it teach or validate an architectural concept not already visible?
2. Can its dependency direction remain explicit?
3. Is the additional module or library justified by ownership, reuse, testing, or measured build impact?
4. Can the behavior be covered at the cheapest reliable test layer?

If the answer is no, the project is likely clearer without it.
