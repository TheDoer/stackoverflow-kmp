package com.adonis.stackoverflow.presentation.search

import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.network.NetworkMonitor
import com.adonis.stackoverflow.domain.usecase.SearchQuestionsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchStateMachine(
    private val searchQuestionsUseCase: SearchQuestionsUseCase,
    private val networkMonitor: NetworkMonitor,
    private val scope: CoroutineScope
) {
    private val _uiState = MutableStateFlow(SearchUiState.Initial)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()
    
    private val _effects = MutableSharedFlow<SearchEffect>()
    val effects: SharedFlow<SearchEffect> = _effects.asSharedFlow()
    
    private var searchJob: Job? = null
    
    fun onIntent(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.UpdateQuery -> handleUpdateQuery(intent.query)
            is SearchIntent.Search -> handleSearch()
            is SearchIntent.Retry -> handleSearch()
            is SearchIntent.ClearError -> handleClearError()
            is SearchIntent.SelectQuestion -> handleSelectQuestion(intent.question)
        }
    }
    
    private fun handleUpdateQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }
    
    private fun handleSearch() {
        val currentQuery = _uiState.value.query
        if (currentQuery.isBlank()) return
        
        if (!networkMonitor.isCurrentlyConnected()) {
            _uiState.update { it.copy(error = SearchError.NetworkUnavailable) }
            return
        }
        
        searchJob?.cancel()
        searchJob = scope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, isEmpty = false) }
            
            when (val result = searchQuestionsUseCase(currentQuery)) {
                is DataResult.Success -> {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            questions = result.data,
                            isEmpty = result.data.isEmpty()
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = result.toSearchError()
                        )
                    }
                }
            }
        }
    }
    
    private fun handleClearError() {
        _uiState.update { it.copy(error = null) }
    }
    
    private fun handleSelectQuestion(question: Question) {
        scope.launch {
            _effects.emit(SearchEffect.NavigateToDetail(question))
        }
    }
    
    private fun DataResult.Error.toSearchError(): SearchError = when (this) {
        is DataResult.Error.NetworkUnavailable -> SearchError.NetworkUnavailable
        is DataResult.Error.HttpError -> SearchError.ApiError("HTTP $code: $message")
        is DataResult.Error.ApiError -> SearchError.ApiError(message)
        is DataResult.Error.Unknown -> SearchError.Unknown(throwable.message ?: "Unknown error")
    }
}
