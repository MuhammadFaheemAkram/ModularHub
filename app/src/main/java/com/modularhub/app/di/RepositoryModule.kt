package com.modularhub.app.di

import com.modularhub.core.common.DispatcherQualifier
import com.modularhub.core.common.ModularDispatcher
import com.modularhub.core.database.ArticleDao
import com.modularhub.core.database.BookmarkDao
import com.modularhub.core.datastore.SettingsDataSource
import com.modularhub.core.network.ArticlesApiService
import com.modularhub.domain.repository.ArticlesRepository
import com.modularhub.domain.repository.BookmarksRepository
import com.modularhub.domain.repository.SettingsRepository
import com.modularhub.feature.articles.data.DefaultArticlesRepository
import com.modularhub.feature.bookmarks.data.DefaultBookmarksRepository
import com.modularhub.feature.settings.data.DefaultSettingsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Provides
    @Singleton
    fun provideArticlesRepository(
        api: ArticlesApiService,
        articleDao: ArticleDao,
        @DispatcherQualifier(ModularDispatcher.IO) ioDispatcher: CoroutineDispatcher,
    ): ArticlesRepository = DefaultArticlesRepository(api, articleDao, ioDispatcher)

    @Provides
    @Singleton
    fun provideBookmarksRepository(bookmarkDao: BookmarkDao): BookmarksRepository =
        DefaultBookmarksRepository(bookmarkDao)

    @Provides
    @Singleton
    fun provideSettingsRepository(dataSource: SettingsDataSource): SettingsRepository =
        DefaultSettingsRepository(dataSource)
}
