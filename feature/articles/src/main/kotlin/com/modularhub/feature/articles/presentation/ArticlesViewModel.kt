package com.modularhub.feature.articles.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.modularhub.core.common.DataResult
import com.modularhub.core.model.Article
import com.modularhub.domain.usecase.ObserveArticlesUseCase
import com.modularhub.domain.usecase.RefreshArticlesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ArticlesViewModel @Inject constructor(
    observeArticles: ObserveArticlesUseCase,
    private val refreshArticles: RefreshArticlesUseCase,
) : ViewModel() {
    private val searchQuery = MutableStateFlow("")
    private val refreshStatus = MutableStateFlow<RefreshStatus>(RefreshStatus.Loading)
    private var refreshJob: Job? = null

    val uiState: StateFlow<ArticlesUiState> = combine(
        observeArticles(),
        searchQuery,
        refreshStatus,
    ) { articles, query, status ->
        val hasCachedArticles = articles.isNotEmpty()
        ArticlesUiState(
            searchQuery = query,
            articles = articles.filter { it.matches(query) },
            hasCachedArticles = hasCachedArticles,
            isLoading = status is RefreshStatus.Loading && !hasCachedArticles,
            isRefreshing = status is RefreshStatus.Loading && hasCachedArticles,
            errorMessage = (status as? RefreshStatus.Error)?.message,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = ArticlesUiState(),
    )

    init {
        refresh()
    }

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }

    fun onRetry() {
        refresh()
    }

    fun onRefresh() {
        refresh()
    }

    private fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            refreshStatus.value = RefreshStatus.Loading
            refreshStatus.value = when (val result = refreshArticles()) {
                is DataResult.Success -> RefreshStatus.Idle
                is DataResult.Error -> RefreshStatus.Error(
                    result.throwable.message?.takeIf(String::isNotBlank)
                        ?: "Unable to load articles. Please try again.",
                )
            }
        }
    }
}

private sealed interface RefreshStatus {
    data object Idle : RefreshStatus

    data object Loading : RefreshStatus

    data class Error(val message: String) : RefreshStatus
}

private fun Article.matches(query: String): Boolean {
    val term = query.trim()
    return term.isEmpty() ||
        title.contains(term, ignoreCase = true) ||
        description.contains(term, ignoreCase = true) ||
        author.contains(term, ignoreCase = true)
}
