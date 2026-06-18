package com.modularhub.core.database

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertArticle_isObserved() = runTest {
        database.articleDao().upsertArticles(listOf(article()))

        val observed = database.articleDao().observeArticles().first()

        assertEquals("article-1", observed.single().article.id)
        assertFalse(observed.single().isBookmarked)
    }

    @Test
    fun bookmarkArticle_isObserved() = runTest {
        database.articleDao().upsertArticles(listOf(article()))
        database.bookmarkDao().insertBookmark(BookmarkEntity("article-1", 42L))

        val observed = database.bookmarkDao().observeBookmarkedArticles().first()

        assertEquals("article-1", observed.single().article.id)
        assertTrue(observed.single().isBookmarked)
    }

    @Test
    fun removeBookmark_removesItFromFlow() = runTest {
        database.articleDao().upsertArticles(listOf(article()))
        database.bookmarkDao().insertBookmark(BookmarkEntity("article-1", 42L))
        database.bookmarkDao().removeBookmark("article-1")

        assertTrue(database.bookmarkDao().observeBookmarkedArticles().first().isEmpty())
    }

    private fun article() = ArticleEntity(
        id = "article-1",
        title = "Room testing",
        description = "Verify bookmark persistence.",
        author = "ModularHub",
        publishedAt = "2026-06-18",
    )
}
