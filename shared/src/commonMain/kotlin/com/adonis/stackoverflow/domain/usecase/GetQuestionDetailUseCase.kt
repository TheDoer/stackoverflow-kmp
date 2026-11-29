package com.adonis.stackoverflow.domain.usecase

import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.repository.QuestionRepository

class GetQuestionDetailUseCase(
    private val repository: QuestionRepository
) {
    
    suspend operator fun invoke(questionId: Int): DataResult<List<Answer>> {
        return repository.getQuestionAnswers(questionId)
    }
}
