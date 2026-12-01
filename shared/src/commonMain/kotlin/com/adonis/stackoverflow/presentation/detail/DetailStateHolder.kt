package com.adonis.stackoverflow.presentation.detail

import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.usecase.GetQuestionDetailUseCase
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
    private val getQuestionDetailUseCase: GetQuestionDetailUseCase,
    private val scope: CoroutineScope
) {
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val _onNavigateBack = MutableSharedFlow<Unit>()
    val onNavigateBack: SharedFlow<Unit> = _onNavigateBack.asSharedFlow()

    private var loadJob: Job? = null

    fun loadDetail() {
        loadJob?.cancel()
        loadJob = scope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = getQuestionDetailUseCase(questionId)) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            question = result.data.question,
                            answers = result.data.answers.toImmutableList(),
                            isLoading = false
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result)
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
        _uiState.update { it.copy(error = null) }
    }

    fun navigateBack() {
        scope.launch {
            _onNavigateBack.emit(Unit)
        }
    }
}
