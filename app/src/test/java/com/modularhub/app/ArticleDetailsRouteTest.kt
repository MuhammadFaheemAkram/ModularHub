package com.modularhub.app

import com.modularhub.feature.articles.navigation.articleDetailsRoute
import org.junit.Assert.assertEquals
import org.junit.Test

class ArticleDetailsRouteTest {
    @Test
    fun `article details route includes article identifier`() {
        assertEquals("articles/module-boundaries", articleDetailsRoute("module-boundaries"))
    }
}
