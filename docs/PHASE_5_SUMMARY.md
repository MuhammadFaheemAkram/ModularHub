# Phase 5 — Settings Feature

## Phase Goal

Turn the settings placeholder into a reactive, DataStore-backed feature and make appearance preferences control the application theme across launches.

## What Was Implemented

- Added a Hilt-powered `SettingsViewModel` with immutable `SettingsUiState`.
- Added lifecycle-aware `SettingsRoute` state collection and a stateless settings screen.
- Added interactive dark mode and dynamic color switches with per-action progress and error state.
- Connected both switches to Preferences DataStore through repository interfaces and domain use cases.
- Added `UpdateDynamicColorUseCase` and `CompleteFirstLaunchUseCase` alongside the existing settings use cases.
- Added `MainActivityViewModel` so the app theme observes the same persisted settings independently of feature navigation.
- Applied persisted dark mode and dynamic color values at the root `ModularHubTheme` boundary.
- Expanded repository and domain tests and added ViewModel, Compose, and real DataStore instrumentation tests.
- Executed the settings Compose tests and DataStore persistence tests on a Pixel emulator.

## Android Concepts Demonstrated

- Preferences DataStore as an asynchronous, transactional preference store
- Reactive persistence with `Flow` and UI exposure through `StateFlow`
- Hilt ViewModel construction across app and feature modules
- Lifecycle-aware Flow collection with `collectAsStateWithLifecycle`
- Hoisted, stateless Compose UI and event callbacks
- Application-wide theme state owned at the Activity composition root
- Dynamic Material color with an Android version-aware design system
- Unit tests with Turbine and coroutine test dispatchers
- On-device DataStore and Compose UI instrumentation tests

## Data Flow

```text
SettingsScreen switch
  -> SettingsViewModel
  -> UpdateDarkModeUseCase / UpdateDynamicColorUseCase
  -> SettingsRepository
  -> SettingsDataSource
  -> Preferences DataStore
  -> Flow<UserSettings>
  -> SettingsViewModel + MainActivityViewModel
  -> Settings UI recomposes + ModularHubTheme updates
```

The Settings feature and the Activity do not reference one another. They react to the same repository contract, which keeps feature ownership isolated while allowing persisted values to affect app-wide presentation.

## Important Files Added

- `app/.../MainActivityViewModel.kt`
- `domain/.../usecase/UpdateDynamicColorUseCase.kt`
- `domain/.../usecase/CompleteFirstLaunchUseCase.kt`
- `feature/settings/.../presentation/SettingsRoute.kt`
- `feature/settings/.../presentation/SettingsUiState.kt`
- `feature/settings/.../presentation/SettingsViewModel.kt`
- `feature/settings/src/test/.../SettingsViewModelTest.kt`
- `feature/settings/src/androidTest/.../SettingsScreenTest.kt`
- `core/datastore/src/androidTest/.../PreferencesSettingsDataSourceTest.kt`

## Important Classes Added

- `MainActivityViewModel`
- `SettingsViewModel` and `SettingsUiState`
- `SettingsRoute` and `SettingsScreen`
- `UpdateDynamicColorUseCase`
- `CompleteFirstLaunchUseCase`
- `SettingsViewModelTest`
- `SettingsScreenTest`
- `PreferencesSettingsDataSourceTest`

## Folder Structure Changes

```text
app/src/main/.../MainActivityViewModel.kt
core/datastore/src/androidTest/.../PreferencesSettingsDataSourceTest.kt
domain/src/main/.../usecase/
feature/settings/src/
├── main/.../{data,navigation,presentation}/
├── test/.../{data,presentation}/
└── androidTest/.../presentation/SettingsScreenTest.kt
```

## Interview Notes

- DataStore exposes a cold Flow, while ViewModels convert it to hot StateFlow scoped to their lifecycle.
- The app theme is applied above navigation, so every destination receives a consistent persisted color scheme.
- The Settings feature publishes user intent through domain use cases; it does not know that the Activity also observes those preferences.
- Per-switch update flags prevent duplicate writes without blocking an unrelated setting.
- Dynamic color remains inside the design system, including the Android 12 capability check.
- Instrumentation tests verify actual DataStore serialization and Compose semantics instead of only testing fakes.

## Learning Checklist

- [x] Persist dark mode with Preferences DataStore.
- [x] Persist dynamic color with Preferences DataStore.
- [x] Expose preferences as Flow and StateFlow.
- [x] Build immutable settings UI state.
- [x] Keep composables stateless and lifecycle-aware.
- [x] Apply persisted settings to the app-wide theme.
- [x] Test repository and use-case delegation.
- [x] Test ViewModel state transitions with Turbine.
- [x] Test settings switches with Compose UI tests.
- [x] Test real DataStore defaults and writes on an emulator.
- [x] Build the complete application successfully.

## Future Improvements

- Introduce a light/dark/system theme mode instead of a binary dark mode preference.
- Add optimistic rollback messaging if a preference write fails.
- Add screenshot tests for light, dark, and dynamic color themes.
- Add a first-launch experience that consumes the persisted first-launch flag.
- Add DataStore corruption handling and migration coverage as preference schema needs grow.
