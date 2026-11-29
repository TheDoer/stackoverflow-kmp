package com.adonis.stackoverflow.presentation.detail

import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.presentation.common.UiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

data class DetailUiState(
    val question: Question? = null,
    val answersResult: UiState<ImmutableList<Answer>> = UiState.Default,
    val sortOrder: AnswerSortOrder = AnswerSortOrder.ACTIVE
) {
    val isLoading: Boolean
        get() = answersResult is UiState.Loading

    val answers: ImmutableList<Answer>
        get() = (answersResult as? UiState.Success)?.data ?: persistentListOf()

    val errorMessage: String?
        get() = (answersResult as? UiState.Error)?.message

    val sortedAnswers: ImmutableList<Answer>
        get() {
            if (answers.isEmpty()) return persistentListOf()
            
            val accepted = answers.filter { it.isAccepted }
            val others = answers.filter { !it.isAccepted }
            
            val sortedOthers = when (sortOrder) {
                AnswerSortOrder.ACTIVE -> others.sortedByDescending { it.createdTimestamp }
                AnswerSortOrder.OLDEST -> others.sortedBy { it.createdTimestamp }
                AnswerSortOrder.VOTES -> others.sortedByDescending { it.voteCount }
            }
            
            return (accepted + sortedOthers).toImmutableList()
        }
}

enum class AnswerSortOrder {
    ACTIVE, OLDEST, VOTES
}
