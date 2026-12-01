package com.adonis.stackoverflow.presentation.detail

import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.Question
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

data class DetailUiState(
    val question: Question? = null,
    val answers: ImmutableList<Answer> = persistentListOf(),
    val isLoading: Boolean = false,
    val error: DataResult.Error? = null,
    val sortOrder: AnswerSortOrder = AnswerSortOrder.ACTIVE
) {
    val sortedAnswers: ImmutableList<Answer>
        get() {
            if (answers.isEmpty()) return persistentListOf()
            val accepted = answers.filter { it.isAccepted }
            val others = answers.filter { !it.isAccepted }
            val sortedOthers = when (sortOrder) {
                AnswerSortOrder.ACTIVE -> others.sortedByDescending { it.lastActivityTimestamp }
                AnswerSortOrder.OLDEST -> others.sortedBy { it.createdTimestamp }
                AnswerSortOrder.VOTES -> others.sortedByDescending { it.voteCount }
            }
            return (accepted + sortedOthers).toImmutableList()
        }
}

enum class AnswerSortOrder {
    ACTIVE, OLDEST, VOTES
}
