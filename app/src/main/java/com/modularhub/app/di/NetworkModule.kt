package com.modularhub.app.di

import com.modularhub.core.network.ArticlesApiService
import com.modularhub.core.network.FakeArticlesApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideArticlesApiService(): ArticlesApiService = FakeArticlesApiService()
}
