package com.adonis.stackoverflow.domain.usecase

import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.PaginatedResult
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.repository.QuestionRepository

class SearchQuestionsUseCase(
    private val repository: QuestionRepository
) {
    
    suspend operator fun invoke(query: String, page: Int = 1): DataResult<PaginatedResult<Question>> {
        if (query.isBlank()) {
            return DataResult.Success(PaginatedResult(emptyList(), hasMore = false))
        }
        return repository.searchQuestions(query.trim(), page)
    }
}
