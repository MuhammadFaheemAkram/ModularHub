package com.modularhub.core.network

interface ArticlesApiService {
    suspend fun getArticles(): List<ArticleDto>
}
