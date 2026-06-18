package com.modularhub.feature.bookmarks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.modularhub.domain.usecase.ObserveBookmarksUseCase
import com.modularhub.domain.usecase.RemoveBookmarkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    observeBookmarks: ObserveBookmarksUseCase,
    private val removeBookmark: RemoveBookmarkUseCase,
) : ViewModel() {
    private val removingArticleIds = MutableStateFlow<Set<String>>(emptySet())
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<BookmarksUiState> = combine(
        observeBookmarks(),
        removingArticleIds,
        errorMessage,
    ) { articles, removingIds, error ->
        BookmarksUiState(
            articles = articles,
            removingArticleIds = removingIds,
            isLoading = false,
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BookmarksUiState(),
    )

    fun onRemoveBookmark(articleId: String) {
        if (articleId in removingArticleIds.value) return
        viewModelScope.launch {
            removingArticleIds.value += articleId
            errorMessage.value = null
            try {
                removeBookmark(articleId)
            } catch (throwable: Throwable) {
                if (throwable is CancellationException) throw throwable
                errorMessage.value = throwable.message ?: "Unable to remove bookmark."
            } finally {
                removingArticleIds.value -= articleId
            }
        }
    }

    fun onDismissError() {
        errorMessage.value = null
    }
}
