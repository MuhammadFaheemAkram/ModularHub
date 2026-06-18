package com.modularhub.domain.usecase

import com.modularhub.core.model.Article
import com.modularhub.domain.repository.BookmarksRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveBookmarksUseCase @Inject constructor(
    private val repository: BookmarksRepository,
) {
    operator fun invoke(): Flow<List<Article>> = repository.observeBookmarks()
}
