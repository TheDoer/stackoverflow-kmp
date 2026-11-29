package com.adonis.stackoverflow.presentation.search

import com.adonis.stackoverflow.domain.model.Question

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val questions: List<Question> = emptyList(),
    val error: SearchError? = null,
    val isEmpty: Boolean = false
) {
    companion object {
        val Initial = SearchUiState()
    }
}

sealed interface SearchIntent {
    data class UpdateQuery(val query: String) : SearchIntent
    data object Search : SearchIntent
    data object Retry : SearchIntent
    data object ClearError : SearchIntent
    data class SelectQuestion(val question: Question) : SearchIntent
}

sealed interface SearchEffect {
    data class NavigateToDetail(val question: Question) : SearchEffect
}

sealed interface SearchError {
    data object NetworkUnavailable : SearchError
    data class ApiError(val message: String) : SearchError
    data class Unknown(val message: String) : SearchError
}
