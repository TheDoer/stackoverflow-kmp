package com.adonis.stackoverflow.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class IosViewModelScope : CoroutineScope {
    override val coroutineContext = SupervisorJob() + Dispatchers.Main

    fun cancel() {
        coroutineContext.cancel()
    }
}
