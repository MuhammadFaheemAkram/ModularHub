package com.modularhub.core.network

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeArticlesApiServiceTest {
    @Test
    fun `returns deterministic articles`() = runTest {
        val service = FakeArticlesApiService(delayMillis = 0)

        val articles = service.getArticles()

        assertEquals(4, articles.size)
        assertEquals("module-boundaries", articles.first().id)
    }

    @Test
    fun `throws when error simulation is enabled`() = runTest {
        val service = FakeArticlesApiService(delayMillis = 0, shouldFail = { true })

        val result = runCatching { service.getArticles() }

        assertTrue(result.exceptionOrNull() is FakeNetworkException)
    }
}
