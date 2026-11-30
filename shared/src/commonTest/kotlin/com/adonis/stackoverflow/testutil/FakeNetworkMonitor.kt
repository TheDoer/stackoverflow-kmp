package com.adonis.stackoverflow.testutil

import com.adonis.stackoverflow.domain.network.NetworkMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeNetworkMonitor : NetworkMonitor {
    
    private val _isConnected = MutableStateFlow(true)
    
    override val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()
    
    override fun isCurrentlyConnected(): Boolean = _isConnected.value
    
    fun setConnected(connected: Boolean) {
        _isConnected.value = connected
    }
}
