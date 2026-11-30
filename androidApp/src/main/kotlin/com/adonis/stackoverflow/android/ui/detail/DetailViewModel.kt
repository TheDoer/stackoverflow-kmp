package com.adonis.stackoverflow.android.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.network.NetworkMonitor
import com.adonis.stackoverflow.domain.repository.QuestionRepository
import com.adonis.stackoverflow.domain.usecase.GetQuestionDetailUseCase
import com.adonis.stackoverflow.presentation.detail.AnswerSortOrder
import com.adonis.stackoverflow.presentation.detail.DetailStateHolder
import com.adonis.stackoverflow.presentation.detail.DetailUiState
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

class DetailViewModel(
    questionId: Int,
    initialQuestion: Question?,
    repository: QuestionRepository,
    getQuestionDetailUseCase: GetQuestionDetailUseCase,
    networkMonitor: NetworkMonitor
) : ViewModel() {
    
    private val stateHolder = DetailStateHolder(
        questionId = questionId,
        initialQuestion = initialQuestion,
        repository = repository,
        getQuestionDetailUseCase = getQuestionDetailUseCase,
        networkMonitor = networkMonitor,
        scope = viewModelScope
    )
    
    val uiState: StateFlow<DetailUiState> = stateHolder.uiState
    val navigateBack: SharedFlow<Unit> = stateHolder.onNavigateBack
    
    init {
        stateHolder.loadDetail()
    }
    
    fun retry() = stateHolder.retry()
    fun changeSortOrder(sortOrder: AnswerSortOrder) = stateHolder.changeSortOrder(sortOrder)
    fun clearError() = stateHolder.clearError()
    fun navigateBack() = stateHolder.navigateBack()
}
