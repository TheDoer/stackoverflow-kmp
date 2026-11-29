package com.adonis.stackoverflow.android.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adonis.stackoverflow.domain.network.NetworkMonitor
import com.adonis.stackoverflow.domain.usecase.SearchQuestionsUseCase
import com.adonis.stackoverflow.presentation.search.SearchEffect
import com.adonis.stackoverflow.presentation.search.SearchIntent
import com.adonis.stackoverflow.presentation.search.SearchUiState
import com.adonis.stackoverflow.presentation.search.SearchStateMachine
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

class SearchViewModel(
    searchQuestionsUseCase: SearchQuestionsUseCase,
    networkMonitor: NetworkMonitor
) : ViewModel() {
    
    private val stateMachine = SearchStateMachine(
        searchQuestionsUseCase = searchQuestionsUseCase,
        networkMonitor = networkMonitor,
        scope = viewModelScope
    )
    
    val uiState: StateFlow<SearchUiState> = stateMachine.uiState
    val effects: SharedFlow<SearchEffect> = stateMachine.effects
    
    fun onIntent(intent: SearchIntent) {
        stateMachine.onIntent(intent)
    }
}
