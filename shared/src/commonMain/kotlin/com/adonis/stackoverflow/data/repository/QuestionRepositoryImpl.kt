package com.adonis.stackoverflow.data.repository

import com.adonis.stackoverflow.data.api.StackOverflowApi
import com.adonis.stackoverflow.data.mapper.toDomain
import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.PaginatedResult
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.model.map
import com.adonis.stackoverflow.domain.repository.QuestionRepository

class QuestionRepositoryImpl(
    private val api: StackOverflowApi
) : QuestionRepository {
    
    override suspend fun searchQuestions(query: String, page: Int): DataResult<PaginatedResult<Question>> {
        return api.searchQuestions(query, page).map { response ->
            PaginatedResult(
                items = response.items.map { it.toDomain() },
                hasMore = response.hasMore
            )
        }
    }
    
    override suspend fun getQuestion(questionId: Int): DataResult<Question> {
        return when (val result = api.getQuestion(questionId)) {
            is DataResult.Success -> {
                val question = result.data.items.firstOrNull()?.toDomain()
                if (question != null) {
                    DataResult.Success(question)
                } else {
                    DataResult.Error.ApiError("Question $questionId not found")
                }
            }
            is DataResult.Error -> result
        }
    }
    
    override suspend fun getQuestionAnswers(questionId: Int): DataResult<List<Answer>> {
        return api.getQuestionAnswers(questionId).map { response ->
            response.items
                .map { it.toDomain() }
                .sortedByDescending { it.createdTimestamp }
        }
    }
}
