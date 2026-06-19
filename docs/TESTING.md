# Testing

## Strategy

ModularHub uses the cheapest test environment that can prove each behavior:

1. Plain JVM tests for transformations, repository orchestration, use cases, and ViewModels.
2. Android instrumentation tests for Room, DataStore, and Compose semantics.
3. A full debug build and lint pass for integration and static checks.

The project favors fakes over extensive mocking. Stateful fakes make Flow behavior readable and avoid tests coupled to implementation call sequences.

## Test matrix

| Layer | Environment | Examples | Primary tools |
|---|---|---|---|
| Fake network | JVM | hardcoded payload, delay-free test config, simulated failure | JUnit, coroutine test |
| Repositories | JVM | DTO mapping, refresh result, bookmark/settings delegation | JUnit, fakes |
| Use cases | JVM | contract delegation and Flow forwarding | JUnit, Turbine |
| ViewModels | JVM | loading/content/error/search/action state | JUnit, Turbine, `MainDispatcherRule` |
| Navigation helpers | JVM | article-details route construction | JUnit |
| Room | Device/emulator | insert, observe, bookmark, remove, relation projection | AndroidJUnit4, in-memory Room |
| DataStore | Device/emulator | defaults and persisted updates | AndroidJUnit4, Preferences DataStore |
| Compose screens | Device/emulator | lists, empty/error/loading state, search, bookmark and settings actions | Compose UI test |
| Integration | Build host | manifest/resources/Hilt/KSP/Room wiring and static checks | Gradle assemble, Android lint |

## Source-set layout

```text
src/test/         # local JVM tests
src/androidTest/  # emulator/device tests
core/testing/     # shared fakes, fixtures, dispatchers, Turbine dependency
```

Tests remain in the module that owns the behavior. `:core:testing` contains only reusable support, not feature assertions.

## Local commands

Run the complete JVM suite:

```bash
./gradlew test
```

Run focused JVM suites during development:

```bash
./gradlew :domain:test
./gradlew :core:network:test
./gradlew :feature:articles:testDebugUnitTest
./gradlew :feature:bookmarks:testDebugUnitTest
./gradlew :feature:settings:testDebugUnitTest
```

Run lint and compile the application integration graph:

```bash
./gradlew :app:lintDebug :app:assembleDebug
```

With an emulator or device connected, run all modules that own device tests:

```bash
./gradlew \
  :core:database:connectedDebugAndroidTest \
  :core:datastore:connectedDebugAndroidTest \
  :feature:articles:connectedDebugAndroidTest \
  :feature:bookmarks:connectedDebugAndroidTest \
  :feature:settings:connectedDebugAndroidTest
```

Or run infrastructure/presentation suites independently:

```bash
./gradlew :core:database:connectedDebugAndroidTest
./gradlew :core:datastore:connectedDebugAndroidTest
./gradlew :feature:articles:connectedDebugAndroidTest
./gradlew :feature:bookmarks:connectedDebugAndroidTest
./gradlew :feature:settings:connectedDebugAndroidTest
```

## Flow tests with Turbine

Turbine makes ordered emissions explicit. A typical test:

1. creates a fake repository;
2. constructs the real use case or ViewModel;
3. subscribes to the exposed Flow/StateFlow;
4. drives an input or repository update;
5. asserts the resulting emission;
6. cancels the collector explicitly.

This verifies observable behavior rather than internal MutableStateFlow details.

## ViewModel tests

`MainDispatcherRule` replaces `Dispatchers.Main` with a coroutine test dispatcher. Tests advance scheduled work deterministically and inspect immutable UI state through Turbine.

ViewModel tests should cover meaningful transitions, for example:

- initial loading → content;
- search query → filtered results or empty search state;
- refresh failure → retryable error;
- bookmark action → updated observed state;
- preference action → persisted setting reflected in state.

## Room tests

Room tests use an in-memory `AppDatabase` on an Android emulator/device. They verify SQL, relation projections, foreign-key-compatible writes, Flow invalidation, and bookmark removal. These behaviors should not be replaced by DAO mocks because the SQL contract itself is what needs proof.

The Room schema is exported and committed. When the database version changes, add a migration plus a migration test before merging.

## DataStore tests

DataStore tests create an isolated preferences file per test class and use the real `PreferencesSettingsDataSource`. They verify product defaults and that updates are observable after serialization. The scope is cancelled and the file removed during teardown.

## Compose tests

Screens are stateless, so Compose tests pass explicit UI state and capture event callbacks without Hilt or navigation setup. Stable test tags are reserved for controls/items where text alone is ambiguous.

Compose tests currently prove:

- article content and navigation callbacks;
- search input forwarding;
- loading, error, and empty rendering;
- article-detail bookmark action visibility;
- bookmark removal intent and empty state;
- settings switch state and change callbacks.

## CI behavior

`.github/workflows/android-ci.yml` runs:

- `test`, `:app:lintDebug`, and `:app:assembleDebug` on Ubuntu;
- the five Room, DataStore, and feature connected-test tasks on a hardware-accelerated API 35 emulator after the host build succeeds.

Gradle's setup action validates the wrapper and caches reusable Gradle state. Concurrency cancellation prevents obsolete commits on the same branch from consuming CI capacity.

## Adding tests

- Put the test beside the owning production module.
- Prefer observable output over implementation verification.
- Use a fake when it improves readability; do not mock Kotlin data models or Flows.
- Use `runTest` for suspend functions and deterministic virtual time.
- Always preserve coroutine cancellation behavior in production code and tests.
- Add a device test only when Android framework behavior, storage, SQL, or Compose semantics are material.
- Keep fixture data explicit enough that a failure explains itself.
- Run the focused suite first, then the full JVM suite and app build.

## Known gaps

The showcase does not yet include screenshot/golden tests, accessibility automation, macrobenchmarks, baseline profiles, migration tests beyond schema version 1, or end-to-end navigation automation. These are documented as post-showcase opportunities rather than hidden omissions.
