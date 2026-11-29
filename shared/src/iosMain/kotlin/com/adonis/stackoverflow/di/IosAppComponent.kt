package com.adonis.stackoverflow.di

import com.adonis.stackoverflow.data.network.IosNetworkMonitor
import com.adonis.stackoverflow.domain.network.NetworkMonitor
import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides

@Singleton
@Component
abstract class IosAppComponent : AppComponent, SharedProvides {
    
    @Singleton
    @Provides
    fun provideNetworkMonitor(): NetworkMonitor = IosNetworkMonitor()
}
