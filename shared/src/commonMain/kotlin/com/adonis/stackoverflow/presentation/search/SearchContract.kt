package com.adonis.stackoverflow.presentation.search

import com.adonis.stackoverflow.domain.model.Question

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val questions: List<Question> = emptyList(),
    val error: SearchError? = null,
    val isEmpty: Boolean = false
)

sealed interface SearchError {
    data object NetworkUnavailable : SearchError
    data class ApiError(val message: String) : SearchError
    data class Unknown(val message: String) : SearchError
}
