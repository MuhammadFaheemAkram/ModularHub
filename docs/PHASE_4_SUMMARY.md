# Phase 4 — Bookmarks Feature

## Phase Goal

Complete the Room-backed bookmark lifecycle: toggle an article from details, observe saved articles reactively, remove them safely, and retain feature isolation through navigation callbacks.

## What Was Implemented

- Added explicit observe-single-article, observe-bookmark-state, and remove-bookmark use cases.
- Added idempotent bookmark removal to the repository contract, implementation, and test fake.
- Replaced article-details placeholder data with Room-observed article and bookmark state.
- Added `ArticleDetailsViewModel` and bookmark/unbookmark actions.
- Added `BookmarksViewModel`, immutable UI state, loading/empty/content/error states, and remove progress.
- Added a stateless bookmarks list with open and remove actions.
- Let `:app` connect the Bookmarks feature's open callback to the Articles details route without a feature dependency.
- Added ViewModel, Compose, repository, and in-memory Room tests.
- Executed all Room and relevant Compose instrumentation tests on a Pixel emulator.

## Android Concepts Demonstrated

- Room foreign keys, Flow invalidation, transactions, and in-memory testing
- Reactive bookmark state shared across independent screens
- Hilt ViewModels with `SavedStateHandle` navigation arguments
- Idempotent commands versus toggle commands
- Optimistic action disabling and per-item progress state
- Feature-to-feature navigation through app-owned callbacks
- Lifecycle-aware StateFlow collection and stateless Compose UI

## Data Flow

```text
ArticleDetailsScreen bookmark tap
  -> ArticleDetailsViewModel
  -> ToggleBookmarkUseCase
  -> BookmarksRepository
  -> BookmarkDao transaction
  -> Room invalidates bookmark/article queries
  -> Article details + Bookmarks ViewModels receive new Flow values
  -> both screens recompose
```

Removal uses `RemoveBookmarkUseCase` instead of toggling, making repeated remove intent safe and explicit.

## Important Files Added

- `feature/bookmarks/.../presentation/BookmarksViewModel.kt`
- `feature/bookmarks/.../presentation/BookmarksUiState.kt`
- `feature/bookmarks/.../presentation/BookmarksRoute.kt`
- `feature/bookmarks/.../presentation/BookmarksScreen.kt`
- `feature/articles/.../presentation/ArticleDetailsViewModel.kt`
- `feature/articles/.../presentation/ArticleDetailsRoute.kt`
- `domain/.../usecase/ObserveIsBookmarkedUseCase.kt`
- `domain/.../usecase/RemoveBookmarkUseCase.kt`
- `core/database/src/androidTest/.../AppDatabaseTest.kt`

## Important Classes Added

- `BookmarksViewModel` and `BookmarksUiState`
- `BookmarksRoute` and `BookmarksScreen`
- `ArticleDetailsViewModel` and `ArticleDetailsUiState`
- `ObserveArticleUseCase`, `ObserveIsBookmarkedUseCase`, and `RemoveBookmarkUseCase`
- `AppDatabaseTest`, `BookmarksViewModelTest`, and `BookmarksScreenTest`

## Folder Structure Changes

```text
feature/bookmarks/src/
├── main/.../{data,navigation,presentation}/
├── test/.../presentation/BookmarksViewModelTest.kt
└── androidTest/.../presentation/BookmarksScreenTest.kt

feature/articles/src/{main,test,androidTest}/.../presentation/
core/database/src/androidTest/.../AppDatabaseTest.kt
domain/src/main/.../usecase/
```

## Interview Notes

- Room Flow invalidation synchronizes article details and bookmarks without direct screen communication.
- Toggle is appropriate for a binary user action; remove is preferable for an explicit list command because it is idempotent.
- `SavedStateHandle` keeps route parsing inside the destination ViewModel.
- `:feature:bookmarks` emits an article-open intent; only `:app` knows that Articles satisfies it.
- Foreign keys ensure bookmarks cannot outlive their article rows.
- Instrumentation execution matters: APK compilation did not reveal a missing runner runtime dependency.

## Learning Checklist

- [x] Bookmark and unbookmark an article through domain use cases.
- [x] Observe bookmark changes from both details and bookmarks screens.
- [x] Remove bookmarks with item-level progress state.
- [x] Render loading, empty, content, and error states.
- [x] Keep feature modules free of direct feature dependencies.
- [x] Test article insertion, bookmarking, and removal with in-memory Room.
- [x] Run ViewModel and Compose tests successfully.
- [x] Build the complete application successfully.

## Future Improvements

- Add undo for bookmark removal.
- Add bookmark ordering and filtering options.
- Add migration tests when the database schema changes.
- Add accessibility announcements for bookmark state changes.
- Connect persisted settings and theme state in Phase 5.
