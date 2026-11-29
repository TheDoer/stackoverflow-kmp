package com.adonis.stackoverflow.presentation.detail

import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.network.NetworkMonitor
import com.adonis.stackoverflow.domain.usecase.GetQuestionDetailUseCase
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

class DetailStateHolder(
    private val question: Question,
    private val getQuestionDetailUseCase: GetQuestionDetailUseCase,
    private val networkMonitor: NetworkMonitor,
    private val scope: CoroutineScope
) {
    private val _uiState = MutableStateFlow(DetailUiState(question = question))
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()
    
    private val _onNavigateBack = MutableSharedFlow<Unit>()
    val onNavigateBack: SharedFlow<Unit> = _onNavigateBack.asSharedFlow()
    
    private var loadJob: Job? = null
    
    fun loadAnswers() {
        if (!networkMonitor.isCurrentlyConnected()) {
            _uiState.update { it.copy(answersResult = UiState.Error("No internet connection")) }
            return
        }
        
        loadJob?.cancel()
        loadJob = scope.launch {
            _uiState.update { it.copy(answersResult = UiState.Loading) }
            
            when (val result = getQuestionDetailUseCase(question.id)) {
                is DataResult.Success -> {
                    _uiState.update { 
                        it.copy(answersResult = UiState.Success(result.data.toImmutableList()))
                    }
                }
                is DataResult.Error -> {
                    _uiState.update { 
                        it.copy(answersResult = UiState.Error(result.toErrorMessage()))
                    }
                }
            }
        }
    }
    
    fun retry() = loadAnswers()
    
    fun changeSortOrder(sortOrder: AnswerSortOrder) {
        _uiState.update { it.copy(sortOrder = sortOrder) }
    }
    
    fun clearError() {
        _uiState.update { it.copy(answersResult = UiState.Default) }
    }
    
    fun navigateBack() {
        scope.launch {
            _onNavigateBack.emit(Unit)
        }
    }
    
    private fun DataResult.Error.toErrorMessage(): String = when (this) {
        is DataResult.Error.NetworkUnavailable -> "No internet connection"
        is DataResult.Error.HttpError -> "HTTP $code: $message"
        is DataResult.Error.ApiError -> message
        is DataResult.Error.Unknown -> throwable.message ?: "Unknown error"
    }
}
