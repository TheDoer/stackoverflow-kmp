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
    private val questionId: Int,
    private val initialQuestion: Question?,
    private val getQuestionDetailUseCase: GetQuestionDetailUseCase,
    private val networkMonitor: NetworkMonitor,
    private val scope: CoroutineScope
) {
    private val _uiState = MutableStateFlow(DetailUiState(question = initialQuestion))
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()
    
    private val _onNavigateBack = MutableSharedFlow<Unit>()
    val onNavigateBack: SharedFlow<Unit> = _onNavigateBack.asSharedFlow()
    
    private var loadJob: Job? = null
    
    fun loadDetail() {
        if (!networkMonitor.isCurrentlyConnected()) {
            _uiState.update { 
                it.copy(answersResult = UiState.Error(DataResult.Error.NetworkUnavailable)) 
            }
            return
        }
        
        loadJob?.cancel()
        loadJob = scope.launch {
            _uiState.update { it.copy(answersResult = UiState.Loading) }
            
            when (val result = getQuestionDetailUseCase(questionId, _uiState.value.question)) {
                is DataResult.Success -> {
                    _uiState.update { 
                        it.copy(
                            question = result.data.question,
                            answersResult = UiState.Success(result.data.answers.toImmutableList())
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update { 
                        it.copy(answersResult = UiState.Error(result))
                    }
                }
            }
        }
    }
    
    fun retry() = loadDetail()
    
    fun changeSortOrder(sortOrder: AnswerSortOrder) {
        _uiState.update { it.copy(sortOrder = sortOrder) }
    }
    
    fun clearError() {
        val currentAnswers = _uiState.value.answers
        if (currentAnswers.isNotEmpty()) {
            _uiState.update { it.copy(answersResult = UiState.Success(currentAnswers)) }
        } else {
            _uiState.update { it.copy(answersResult = UiState.Default) }
        }
    }
    
    fun navigateBack() {
        scope.launch {
            _onNavigateBack.emit(Unit)
        }
    }
}
