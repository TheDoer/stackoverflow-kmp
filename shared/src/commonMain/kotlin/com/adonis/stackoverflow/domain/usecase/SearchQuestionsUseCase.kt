package com.adonis.stackoverflow.domain.usecase

import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.repository.QuestionRepository

class SearchQuestionsUseCase(
    private val repository: QuestionRepository
) {
    
    suspend operator fun invoke(query: String): DataResult<List<Question>> {
        if (query.isBlank()) {
            return DataResult.Success(emptyList())
        }
        return repository.searchQuestions(query.trim())
    }
}
