package com.adonis.stackoverflow.domain.network

import kotlinx.coroutines.flow.StateFlow

interface NetworkMonitor {
    val isConnected: StateFlow<Boolean>
    fun isCurrentlyConnected(): Boolean
}
