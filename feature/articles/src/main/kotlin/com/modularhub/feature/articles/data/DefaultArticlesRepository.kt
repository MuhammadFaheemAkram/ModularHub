package com.modularhub.feature.articles.data

import com.modularhub.core.common.DataResult
import com.modularhub.core.database.ArticleDao
import com.modularhub.core.database.ArticleEntity
import com.modularhub.core.database.asExternalModel
import com.modularhub.core.model.Article
import com.modularhub.core.network.ArticleDto
import com.modularhub.core.network.ArticlesApiService
import com.modularhub.domain.repository.ArticlesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class DefaultArticlesRepository(
    private val api: ArticlesApiService,
    private val articleDao: ArticleDao,
    private val ioDispatcher: CoroutineDispatcher,
) : ArticlesRepository {
    override fun observeArticles(): Flow<List<Article>> = articleDao.observeArticles()
        .map { articles -> articles.map { it.asExternalModel() } }

    override fun observeArticle(articleId: String): Flow<Article?> =
        articleDao.observeArticle(articleId).map { it?.asExternalModel() }

    override suspend fun refreshArticles(): DataResult<Unit> = withContext(ioDispatcher) {
        try {
            articleDao.upsertArticles(api.getArticles().map(ArticleDto::asEntity))
            DataResult.Success(Unit)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            DataResult.Error(throwable)
        }
    }
}

private fun ArticleDto.asEntity(): ArticleEntity = ArticleEntity(
    id = id,
    title = title,
    description = description,
    author = author,
    publishedAt = publishedAt,
)
