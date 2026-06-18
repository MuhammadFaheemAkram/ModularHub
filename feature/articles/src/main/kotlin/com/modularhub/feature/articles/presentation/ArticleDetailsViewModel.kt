package com.modularhub.feature.articles.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.modularhub.feature.articles.navigation.ARTICLE_ID_ARGUMENT
import com.modularhub.domain.usecase.ObserveArticleUseCase
import com.modularhub.domain.usecase.ObserveIsBookmarkedUseCase
import com.modularhub.domain.usecase.ToggleBookmarkUseCase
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
class ArticleDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeArticle: ObserveArticleUseCase,
    observeIsBookmarked: ObserveIsBookmarkedUseCase,
    private val toggleBookmark: ToggleBookmarkUseCase,
) : ViewModel() {
    private val articleId: String = checkNotNull(savedStateHandle[ARTICLE_ID_ARGUMENT])
    private val isUpdatingBookmark = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ArticleDetailsUiState> = combine(
        observeArticle(articleId),
        observeIsBookmarked(articleId),
        isUpdatingBookmark,
        errorMessage,
    ) { article, bookmarked, updating, error ->
        ArticleDetailsUiState(
            article = article,
            isBookmarked = bookmarked,
            isLoading = false,
            isUpdatingBookmark = updating,
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ArticleDetailsUiState(),
    )

    fun onToggleBookmark() {
        if (isUpdatingBookmark.value) return
        viewModelScope.launch {
            isUpdatingBookmark.value = true
            errorMessage.value = null
            try {
                toggleBookmark(articleId)
            } catch (throwable: Throwable) {
                if (throwable is CancellationException) throw throwable
                errorMessage.value = throwable.message ?: "Unable to update bookmark."
            } finally {
                isUpdatingBookmark.value = false
            }
        }
    }
}
