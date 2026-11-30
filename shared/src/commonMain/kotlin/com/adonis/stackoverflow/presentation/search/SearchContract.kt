package com.adonis.stackoverflow.presentation.search

import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.presentation.common.UiState
import com.adonis.stackoverflow.presentation.common.displayMessage
import com.adonis.stackoverflow.presentation.common.isNetworkError
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class SearchUiState(
    val query: String = "",
    val questionsResult: UiState<ImmutableList<Question>> = UiState.Default,
    val currentPage: Int = 1,
    val hasMore: Boolean = false,
    val isLoadingMore: Boolean = false,
    val loadMoreError: DataResult.Error? = null
) {
    val isLoading: Boolean
        get() = questionsResult is UiState.Loading

    val questions: ImmutableList<Question>
        get() = (questionsResult as? UiState.Success)?.data ?: persistentListOf()

    val error: UiState.Error?
        get() = questionsResult as? UiState.Error

    val isEmpty: Boolean
        get() = questionsResult is UiState.Success && questions.isEmpty()
}
