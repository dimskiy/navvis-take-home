package com.navvis.takehome.presentation.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Named

@Module
@InstallIn(SingletonComponent::class)
class PresentationModule {

    @Provides
    @Named(IO_DISPATCHER_KEY)
    fun provideIoDispatcher(): CoroutineDispatcher {
        return Dispatchers.IO
    }

    @Provides
    @Named(OFFLOAD_DISPATCHER_KEY)
    fun provideOffloadDispatcher(): CoroutineDispatcher {
        return Dispatchers.Default
    }

    companion object {
        const val IO_DISPATCHER_KEY = "io_dispatcher"
        const val OFFLOAD_DISPATCHER_KEY = "offload_dispatcher"
    }
}