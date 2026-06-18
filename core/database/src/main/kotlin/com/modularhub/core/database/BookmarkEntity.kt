package com.modularhub.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "bookmarks",
    primaryKeys = ["article_id"],
    foreignKeys = [
        ForeignKey(
            entity = ArticleEntity::class,
            parentColumns = ["id"],
            childColumns = ["article_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("article_id")],
)
data class BookmarkEntity(
    @ColumnInfo(name = "article_id") val articleId: String,
    @ColumnInfo(name = "created_at") val createdAtEpochMillis: Long,
)
