package com.adonis.stackoverflow.domain.repository

import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.PaginatedResult
import com.adonis.stackoverflow.domain.model.Question

interface QuestionRepository {
    
    suspend fun searchQuestions(query: String, page: Int = 1): DataResult<PaginatedResult<Question>>
    
    suspend fun getQuestion(questionId: Int): DataResult<Question>
    
    suspend fun getQuestionAnswers(questionId: Int): DataResult<List<Answer>>
}
