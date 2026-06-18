package com.modularhub.domain.usecase

import com.modularhub.domain.repository.BookmarksRepository
import javax.inject.Inject

class RemoveBookmarkUseCase @Inject constructor(
    private val repository: BookmarksRepository,
) {
    suspend operator fun invoke(articleId: String) = repository.removeBookmark(articleId)
}
