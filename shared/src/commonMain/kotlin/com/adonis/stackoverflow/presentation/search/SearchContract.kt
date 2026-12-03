package com.adonis.stackoverflow.presentation.search

import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.presentation.common.UiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class SearchUiState(
    val query: String = "",
    val submittedQuery: String = "",
    val questions: ImmutableList<Question> = persistentListOf(),
    val isLoading: Boolean = false,
    val error: DataResult.Error? = null,
    val currentPage: Int = 1,
    val hasMore: Boolean = false,
    val isLoadingMore: Boolean = false,
    val loadMoreError: DataResult.Error? = null
) {
    val isEmpty: Boolean
        get() = !isLoading && error == null && questions.isEmpty() && query.isNotBlank()

    val showInitialState: Boolean
        get() = !isLoading && error == null && questions.isEmpty() && query.isBlank()
}
