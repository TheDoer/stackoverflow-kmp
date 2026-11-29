package com.adonis.stackoverflow.presentation.search

import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.presentation.common.UiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class SearchUiState(
    val query: String = "",
    val questionsResult: UiState<ImmutableList<Question>> = UiState.Default
) {
    val isLoading: Boolean
        get() = questionsResult is UiState.Loading

    val questions: ImmutableList<Question>
        get() = (questionsResult as? UiState.Success)?.data ?: persistentListOf()

    val errorMessage: String?
        get() = (questionsResult as? UiState.Error)?.message

    val isEmpty: Boolean
        get() = questionsResult is UiState.Success && questions.isEmpty()
}
