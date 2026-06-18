# Phase 3 — Articles Feature

## Phase Goal

Connect the Articles feature to the Phase 2 data/domain stack and demonstrate a complete MVVM, StateFlow, and Compose feature without introducing cross-feature dependencies.

## What Was Implemented

- Added a Hilt-injected `ArticlesViewModel` backed by article observation and refresh use cases.
- Added immutable `ArticlesUiState` with query, content, loading, refreshing, cached-data, and error fields.
- Connected the fake API refresh to Room and rendered the database Flow as the source of truth.
- Added case-insensitive title, description, and author search.
- Replaced the placeholder with stateless loading, error, empty, cached-error, and article-list UI.
- Preserved the existing feature-owned article-details navigation contract.
- Added ViewModel tests with Turbine and Compose tests for list, search, loading, error, empty, and navigation behavior.

## Android Concepts Demonstrated

- MVVM and unidirectional data flow
- Immutable UI state exposed as `StateFlow`
- `combine`, `stateIn`, and `SharingStarted.WhileSubscribed`
- `viewModelScope` and cancellation-aware repositories
- `@HiltViewModel` and feature-local Hilt code generation
- `collectAsStateWithLifecycle`
- Stateless Compose screens and event callbacks
- Lazy lists with stable keys and isolated navigation contracts

## Data Flow

```text
ArticlesRoute
  -> ArticlesViewModel
  -> ObserveArticlesUseCase + RefreshArticlesUseCase
  -> DefaultArticlesRepository
  -> Fake API writes Room
  -> Room Flow emits articles
  -> ViewModel combines articles + query + refresh status
  -> immutable ArticlesUiState
  -> ArticlesScreen
```

Search never mutates persisted data; it transforms the observed list inside the ViewModel. A failed refresh shows a full error only when no cached articles exist and otherwise preserves content with an inline retry message.

## Important Files Added

- `feature/articles/.../presentation/ArticlesViewModel.kt`
- `feature/articles/.../presentation/ArticlesUiState.kt`
- `feature/articles/.../presentation/ArticlesRoute.kt`
- `feature/articles/.../presentation/ArticlesScreen.kt`
- `feature/articles/src/test/.../ArticlesViewModelTest.kt`
- `feature/articles/src/androidTest/.../ArticlesScreenTest.kt`

## Important Classes Added

- `ArticlesViewModel`
- `ArticlesUiState`
- `ArticlesRoute`
- `ArticlesScreen`
- `ArticlesViewModelTest`
- `ArticlesScreenTest`

## Folder Structure Changes

```text
feature/articles/src/
├── main/.../presentation/
│   ├── ArticleDetailsScreen.kt
│   ├── ArticlesRoute.kt
│   ├── ArticlesScreen.kt
│   ├── ArticlesUiState.kt
│   └── ArticlesViewModel.kt
├── test/.../presentation/ArticlesViewModelTest.kt
└── androidTest/.../presentation/ArticlesScreenTest.kt
```

## Interview Notes

- The ViewModel owns state reduction; composables render state and emit events.
- Room remains the source of truth, so refresh writes data instead of sending API DTOs directly to UI.
- `WhileSubscribed` avoids unnecessary upstream work while preserving state across short lifecycle gaps.
- Cached data changes error UX: recoverable refresh failures should not replace usable content.
- Search is presentation logic here because it filters an already-small observed list without changing domain data.
- A feature navigation function hides its ViewModel acquisition and screen implementation from `:app`.

## Learning Checklist

- [x] Trace initial refresh from ViewModel to API, Room, and back to Compose.
- [x] Explain every field in `ArticlesUiState`.
- [x] Verify search ignores case and checks three article fields.
- [x] Verify loading, empty, error, and cached-error branches.
- [x] Verify the screen is stateless and lifecycle-aware collection occurs in the route.
- [x] Verify article clicks use the existing navigation callback.
- [x] Run ViewModel and repository tests successfully.
- [x] Compile Compose UI tests.

## Future Improvements

- Resolve article details from Room rather than placeholder copy.
- Add bookmark/unbookmark behavior in Phase 4.
- Add paging if the fake dataset evolves into a large remote source.
- Add pull-to-refresh and richer accessibility semantics.
- Run Compose UI tests on CI-managed emulators in Phase 6.
