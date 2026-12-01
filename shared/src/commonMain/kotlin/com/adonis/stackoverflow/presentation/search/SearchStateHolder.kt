package com.adonis.stackoverflow.presentation.search

import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.network.NetworkMonitor
import com.adonis.stackoverflow.domain.usecase.SearchQuestionsUseCase
import com.adonis.stackoverflow.presentation.common.UiState
import kotlinx.collections.immutable.toImmutableList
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

class SearchStateHolder(
    private val searchQuestionsUseCase: SearchQuestionsUseCase,
    private val networkMonitor: NetworkMonitor,
    private val scope: CoroutineScope
) {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()
    
    private val _navigateToDetail = MutableSharedFlow<Question>()
    val navigateToDetail: SharedFlow<Question> = _navigateToDetail.asSharedFlow()
    
    private var searchJob: Job? = null
    private var loadMoreJob: Job? = null
    
    fun updateQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }
    
    fun search() {
        val currentQuery = _uiState.value.query
        if (currentQuery.isBlank()) return
        
        if (!networkMonitor.isCurrentlyConnected()) {
            _uiState.update { 
                it.copy(questionsResult = UiState.Error(DataResult.Error.NetworkUnavailable)) 
            }
            return
        }
        
        searchJob?.cancel()
        loadMoreJob?.cancel()
        
        searchJob = scope.launch {
            _uiState.update { 
                it.copy(
                    questionsResult = UiState.Loading,
                    currentPage = 1,
                    hasMore = false,
                    isLoadingMore = false
                ) 
            }
            
            when (val result = searchQuestionsUseCase(currentQuery, page = 1)) {
                is DataResult.Success -> {
                    _uiState.update { 
                        it.copy(
                            questionsResult = UiState.Success(result.data.items.toImmutableList()),
                            currentPage = 1,
                            hasMore = result.data.hasMore
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update { 
                        it.copy(questionsResult = UiState.Error(result))
                    }
                }
            }
        }
    }
    
    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadingMore || !state.hasMore) return
        if (!networkMonitor.isCurrentlyConnected()) return
        
        val nextPage = state.currentPage + 1
        
        loadMoreJob?.cancel()
        loadMoreJob = scope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            
            when (val result = searchQuestionsUseCase(state.query, page = nextPage)) {
                is DataResult.Success -> {
                    _uiState.update { current ->
                        val existingQuestions = current.questions
                        val newQuestions = (existingQuestions + result.data.items).toImmutableList()
                        current.copy(
                            questionsResult = UiState.Success(newQuestions),
                            currentPage = nextPage,
                            hasMore = result.data.hasMore,
                            isLoadingMore = false
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update { 
                        it.copy(
                            isLoadingMore = false,
                            loadMoreError = result
                        ) 
                    }
                }
            }
        }
    }
    
    fun retry() = search()
    
    fun clearError() {
        val currentQuestions = _uiState.value.questions
        if (currentQuestions.isNotEmpty()) {
            _uiState.update { it.copy(questionsResult = UiState.Success(currentQuestions), loadMoreError = null) }
        } else {
            _uiState.update { it.copy(questionsResult = UiState.Default, loadMoreError = null) }
        }
    }
    
    fun clearLoadMoreError() {
        _uiState.update { it.copy(loadMoreError = null) }
    }
    
    fun selectQuestion(question: Question) {
        scope.launch {
            _navigateToDetail.emit(question)
        }
    }
}
