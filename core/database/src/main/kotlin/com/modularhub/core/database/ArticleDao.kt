package com.modularhub.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {
    @Query(
        """
        SELECT articles.*,
            EXISTS(
                SELECT 1 FROM bookmarks WHERE bookmarks.article_id = articles.id
            ) AS is_bookmarked
        FROM articles
        ORDER BY published_at DESC
        """,
    )
    fun observeArticles(): Flow<List<ArticleWithBookmark>>

    @Query(
        """
        SELECT articles.*,
            EXISTS(
                SELECT 1 FROM bookmarks WHERE bookmarks.article_id = articles.id
            ) AS is_bookmarked
        FROM articles
        WHERE id = :articleId
        """,
    )
    fun observeArticle(articleId: String): Flow<ArticleWithBookmark?>

    @Upsert
    suspend fun upsertArticles(articles: List<ArticleEntity>)
}
