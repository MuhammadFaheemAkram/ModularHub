package com.modularhub.domain.usecase

import com.modularhub.core.model.Article
import com.modularhub.domain.repository.ArticlesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveArticlesUseCase @Inject constructor(
    private val repository: ArticlesRepository,
) {
    operator fun invoke(): Flow<List<Article>> = repository.observeArticles()
}
