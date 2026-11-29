package com.adonis.stackoverflow.presentation.detail

import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.Question

data class DetailUiState(
    val question: Question? = null,
    val answers: List<Answer> = emptyList(),
    val isLoading: Boolean = false,
    val error: DetailError? = null,
    val sortOrder: AnswerSortOrder = AnswerSortOrder.ACTIVE
) {
    val sortedAnswers: List<Answer>
        get() {
            if (answers.isEmpty()) return emptyList()
            
            val accepted = answers.filter { it.isAccepted }
            val others = answers.filter { !it.isAccepted }
            
            val sortedOthers = when (sortOrder) {
                AnswerSortOrder.ACTIVE -> others.sortedByDescending { it.createdTimestamp }
                AnswerSortOrder.OLDEST -> others.sortedBy { it.createdTimestamp }
                AnswerSortOrder.VOTES -> others.sortedByDescending { it.voteCount }
            }
            
            return accepted + sortedOthers
        }
}

enum class AnswerSortOrder {
    ACTIVE, OLDEST, VOTES
}

sealed interface DetailError {
    data object NetworkUnavailable : DetailError
    data class ApiError(val message: String) : DetailError
    data class Unknown(val message: String) : DetailError
}
