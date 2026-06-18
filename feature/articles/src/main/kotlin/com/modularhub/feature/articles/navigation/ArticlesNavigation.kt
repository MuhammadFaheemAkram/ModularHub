package com.modularhub.feature.articles.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import com.modularhub.feature.articles.presentation.ArticleDetailsScreen
import com.modularhub.feature.articles.presentation.ArticlesScreen

const val ARTICLES_ROUTE = "articles"
const val ARTICLE_ID_ARGUMENT = "articleId"
private const val ARTICLE_DETAILS_ROUTE = "articles/{$ARTICLE_ID_ARGUMENT}"

fun articleDetailsRoute(articleId: String): String = "articles/$articleId"

fun NavGraphBuilder.articlesScreen(onOpenArticle: (String) -> Unit) {
    composable(ARTICLES_ROUTE) {
        ArticlesScreen(onOpenArticle = onOpenArticle)
    }
}

fun NavGraphBuilder.articleDetailsScreen(onBack: () -> Unit) {
    composable(
        route = ARTICLE_DETAILS_ROUTE,
        arguments = listOf(navArgument(ARTICLE_ID_ARGUMENT) { type = NavType.StringType }),
    ) { entry ->
        ArticleDetailsScreen(
            articleId = entry.arguments?.getString(ARTICLE_ID_ARGUMENT).orEmpty(),
            onBack = onBack,
        )
    }
}
