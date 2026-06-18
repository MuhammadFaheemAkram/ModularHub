package com.modularhub.domain.repository

import com.modularhub.core.common.DataResult
import com.modularhub.core.model.Article
import kotlinx.coroutines.flow.Flow

interface ArticlesRepository {
    fun observeArticles(): Flow<List<Article>>

    fun observeArticle(articleId: String): Flow<Article?>

    suspend fun refreshArticles(): DataResult<Unit>
}
