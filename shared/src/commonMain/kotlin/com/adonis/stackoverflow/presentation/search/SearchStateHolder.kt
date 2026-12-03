package com.adonis.stackoverflow.presentation.search

import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.usecase.SearchQuestionsUseCase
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

        searchJob?.cancel()
        loadMoreJob?.cancel()

        searchJob = scope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    currentPage = 1,
                    hasMore = false,
                    isLoadingMore = false,
                    submittedQuery = currentQuery
                )
            }

            when (val result = searchQuestionsUseCase(currentQuery, page = 1)) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            questions = result.data.items.toImmutableList(),
                            isLoading = false,
                            currentPage = 1,
                            hasMore = result.data.hasMore
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result
                        )
                    }
                }
            }
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadingMore || !state.hasMore || state.submittedQuery.isBlank()) return

        val nextPage = state.currentPage + 1

        loadMoreJob?.cancel()
        loadMoreJob = scope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }

            when (val result = searchQuestionsUseCase(state.submittedQuery, page = nextPage)) {
                is DataResult.Success -> {
                    _uiState.update { current ->
                        val newQuestions = (current.questions + result.data.items)
                            .distinctBy { it.id }
                            .toImmutableList()
                        current.copy(
                            questions = newQuestions,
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
        _uiState.update { it.copy(error = null, loadMoreError = null) }
    }

    fun clearLoadMoreError() {
        _uiState.update { it.copy(loadMoreError = null) }
    }

    fun retryLoadMore() {
        clearLoadMoreError()
        loadMore()
    }

    fun selectQuestion(question: Question) {
        scope.launch {
            _navigateToDetail.emit(question)
        }
    }
}
