package com.adonis.stackoverflow.di

import android.content.Context
import com.adonis.stackoverflow.data.network.AndroidNetworkMonitor
import com.adonis.stackoverflow.domain.network.NetworkMonitor
import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides

@Singleton
@Component
abstract class AndroidAppComponent(
    @get:Provides val context: Context
) : AppComponent, SharedProvides {
    
    @Singleton
    @Provides
    fun provideNetworkMonitor(context: Context): NetworkMonitor = AndroidNetworkMonitor(context)
}

fun createAppComponent(context: Context): AppComponent = AndroidAppComponent::class.create(context)
