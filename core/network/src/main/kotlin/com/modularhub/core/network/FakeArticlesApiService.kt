package com.modularhub.core.network

import kotlinx.coroutines.delay

class FakeArticlesApiService(
    private val delayMillis: Long = 500,
    private val shouldFail: () -> Boolean = { false },
) : ArticlesApiService {
    override suspend fun getArticles(): List<ArticleDto> {
        delay(delayMillis)
        if (shouldFail()) {
            throw FakeNetworkException("The fake Articles API was configured to fail")
        }
        return articles
    }

    private companion object {
        val articles = listOf(
            ArticleDto(
                id = "module-boundaries",
                title = "Designing module boundaries that scale",
                description = "A practical guide to ownership, dependency direction, and cohesive Android modules.",
                author = "Maya Chen",
                publishedAt = "2026-06-12",
            ),
            ArticleDto(
                id = "stateflow-ui",
                title = "StateFlow from repository to Compose",
                description = "Model a predictable unidirectional data flow without leaking mutable state.",
                author = "Noah Williams",
                publishedAt = "2026-06-08",
            ),
            ArticleDto(
                id = "room-offline-first",
                title = "Room as an observable source of truth",
                description = "Use a local database to keep screens resilient and reactive.",
                author = "Aisha Khan",
                publishedAt = "2026-06-03",
            ),
            ArticleDto(
                id = "gradle-conventions",
                title = "Build consistency with convention plugins",
                description = "Centralize build policy while keeping individual module scripts readable.",
                author = "Luca Romano",
                publishedAt = "2026-05-27",
            ),
        )
    }
}

class FakeNetworkException(message: String) : Exception(message)
