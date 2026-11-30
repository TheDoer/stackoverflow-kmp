package com.adonis.stackoverflow.domain.usecase

import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.repository.QuestionRepository

data class QuestionDetail(
    val question: Question,
    val answers: List<Answer>
)

class GetQuestionDetailUseCase(
    private val repository: QuestionRepository
) {
    
    suspend operator fun invoke(questionId: Int, cachedQuestion: Question? = null): DataResult<QuestionDetail> {
        val question = cachedQuestion ?: when (val result = repository.getQuestion(questionId)) {
            is DataResult.Success -> result.data
            is DataResult.Error -> return result
        }
        
        return when (val answersResult = repository.getQuestionAnswers(questionId)) {
            is DataResult.Success -> DataResult.Success(
                QuestionDetail(question, answersResult.data)
            )
            is DataResult.Error -> answersResult
        }
    }
}
