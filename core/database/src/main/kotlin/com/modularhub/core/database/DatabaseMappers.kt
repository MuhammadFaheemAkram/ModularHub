package com.modularhub.core.database

import com.modularhub.core.model.Article

fun ArticleWithBookmark.asExternalModel(): Article = Article(
    id = article.id,
    title = article.title,
    description = article.description,
    author = article.author,
    publishedAt = article.publishedAt,
    isBookmarked = isBookmarked,
)
