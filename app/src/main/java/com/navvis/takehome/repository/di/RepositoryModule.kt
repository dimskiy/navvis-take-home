package com.navvis.takehome.repository.di

import com.navvis.takehome.apiprovider.ApiProviderImpl
import com.navvis.takehome.repository.ApiProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindApiProvider(impl: ApiProviderImpl): ApiProvider
}