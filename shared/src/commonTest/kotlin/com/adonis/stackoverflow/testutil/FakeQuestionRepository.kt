package com.adonis.stackoverflow.testutil

import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.PaginatedResult
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.repository.QuestionRepository

class FakeQuestionRepository : QuestionRepository {
    
    var searchQuestionsResult: DataResult<PaginatedResult<Question>> = 
        DataResult.Success(PaginatedResult(emptyList(), hasMore = false))
    
    var getQuestionResult: DataResult<Question>? = null
    
    var getQuestionAnswersResult: DataResult<List<Answer>> = 
        DataResult.Success(emptyList())
    
    var searchQuestionsCallCount = 0
    var lastSearchQuery: String? = null
    var lastSearchPage: Int? = null
    
    override suspend fun searchQuestions(query: String, page: Int): DataResult<PaginatedResult<Question>> {
        searchQuestionsCallCount++
        lastSearchQuery = query
        lastSearchPage = page
        return searchQuestionsResult
    }
    
    override suspend fun getQuestion(questionId: Int): DataResult<Question> {
        return getQuestionResult ?: DataResult.Error.ApiError("Question not found")
    }
    
    override suspend fun getQuestionAnswers(questionId: Int): DataResult<List<Answer>> {
        return getQuestionAnswersResult
    }
    
    fun reset() {
        searchQuestionsResult = DataResult.Success(PaginatedResult(emptyList(), hasMore = false))
        getQuestionResult = null
        getQuestionAnswersResult = DataResult.Success(emptyList())
        searchQuestionsCallCount = 0
        lastSearchQuery = null
        lastSearchPage = null
    }
}
