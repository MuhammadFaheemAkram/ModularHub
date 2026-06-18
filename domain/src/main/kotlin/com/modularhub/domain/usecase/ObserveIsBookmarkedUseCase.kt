package com.modularhub.domain.usecase

import com.modularhub.domain.repository.BookmarksRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveIsBookmarkedUseCase @Inject constructor(
    private val repository: BookmarksRepository,
) {
    operator fun invoke(articleId: String): Flow<Boolean> =
        repository.observeIsBookmarked(articleId)
}
