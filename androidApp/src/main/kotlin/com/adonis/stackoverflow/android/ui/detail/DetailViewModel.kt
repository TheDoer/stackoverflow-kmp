package com.adonis.stackoverflow.android.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.network.NetworkMonitor
import com.adonis.stackoverflow.domain.usecase.GetQuestionDetailUseCase
import com.adonis.stackoverflow.presentation.detail.DetailEffect
import com.adonis.stackoverflow.presentation.detail.DetailIntent
import com.adonis.stackoverflow.presentation.detail.DetailUiState
import com.adonis.stackoverflow.presentation.detail.DetailStateMachine
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

class DetailViewModel(
    question: Question,
    getQuestionDetailUseCase: GetQuestionDetailUseCase,
    networkMonitor: NetworkMonitor
) : ViewModel() {
    
    private val stateMachine = DetailStateMachine(
        question = question,
        getQuestionDetailUseCase = getQuestionDetailUseCase,
        networkMonitor = networkMonitor,
        scope = viewModelScope
    )
    
    val uiState: StateFlow<DetailUiState> = stateMachine.uiState
    val effects: SharedFlow<DetailEffect> = stateMachine.effects
    
    init {
        stateMachine.onIntent(DetailIntent.LoadAnswers)
    }
    
    fun onIntent(intent: DetailIntent) {
        stateMachine.onIntent(intent)
    }
}
