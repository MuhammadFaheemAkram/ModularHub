package com.modularhub.domain.usecase

import com.modularhub.core.common.DataResult
import com.modularhub.domain.repository.ArticlesRepository
import javax.inject.Inject

class RefreshArticlesUseCase @Inject constructor(
    private val repository: ArticlesRepository,
) {
    suspend operator fun invoke(): DataResult<Unit> = repository.refreshArticles()
}
