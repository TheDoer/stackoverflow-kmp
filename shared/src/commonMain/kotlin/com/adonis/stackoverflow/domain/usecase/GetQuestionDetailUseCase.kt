package com.adonis.stackoverflow.domain.usecase

import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.network.NetworkMonitor
import com.adonis.stackoverflow.domain.repository.QuestionRepository

data class QuestionDetail(
    val question: Question,
    val answers: List<Answer>
)

class GetQuestionDetailUseCase(
    private val repository: QuestionRepository,
    private val networkMonitor: NetworkMonitor
) {

    suspend operator fun invoke(question: Question): DataResult<QuestionDetail> {
        if (!networkMonitor.isCurrentlyConnected()) {
            return DataResult.Error.NetworkUnavailable
        }

        return when (val answersResult = repository.getQuestionAnswers(question.id)) {
            is DataResult.Success -> DataResult.Success(
                QuestionDetail(question, answersResult.data)
            )
            is DataResult.Error -> answersResult
        }
    }
}
