package com.modularhub.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query(
        """
        SELECT articles.*, 1 AS is_bookmarked
        FROM articles
        INNER JOIN bookmarks ON bookmarks.article_id = articles.id
        ORDER BY bookmarks.created_at DESC
        """,
    )
    fun observeBookmarkedArticles(): Flow<List<ArticleWithBookmark>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE article_id = :articleId)")
    fun observeIsBookmarked(articleId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE article_id = :articleId)")
    suspend fun isBookmarked(articleId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE article_id = :articleId")
    suspend fun removeBookmark(articleId: String)

    @Transaction
    suspend fun toggleBookmark(articleId: String, createdAtEpochMillis: Long) {
        if (isBookmarked(articleId)) {
            removeBookmark(articleId)
        } else {
            insertBookmark(BookmarkEntity(articleId, createdAtEpochMillis))
        }
    }
}
