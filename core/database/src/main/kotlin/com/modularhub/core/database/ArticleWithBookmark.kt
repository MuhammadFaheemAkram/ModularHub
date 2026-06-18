package com.modularhub.core.database

import androidx.room.ColumnInfo
import androidx.room.Embedded

data class ArticleWithBookmark(
    @Embedded val article: ArticleEntity,
    @ColumnInfo(name = "is_bookmarked") val isBookmarked: Boolean,
)
