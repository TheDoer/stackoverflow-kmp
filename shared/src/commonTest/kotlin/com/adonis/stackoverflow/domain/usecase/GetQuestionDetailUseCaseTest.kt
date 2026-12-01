package com.adonis.stackoverflow.domain.usecase

import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.testutil.FakeNetworkMonitor
import com.adonis.stackoverflow.testutil.FakeQuestionRepository
import com.adonis.stackoverflow.testutil.TestData
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetQuestionDetailUseCaseTest {
    
    private lateinit var repository: FakeQuestionRepository
    private lateinit var networkMonitor: FakeNetworkMonitor
    private lateinit var useCase: GetQuestionDetailUseCase
    
    @BeforeTest
    fun setUp() {
        repository = FakeQuestionRepository()
        networkMonitor = FakeNetworkMonitor()
        useCase = GetQuestionDetailUseCase(repository, networkMonitor)
    }
    
    @Test
    fun invoke_whenNoNetwork_returnsNetworkError() = runTest {
        networkMonitor.setConnected(false)
        
        val result = useCase(questionId = 1, cachedQuestion = TestData.createQuestion())
        
        assertTrue(result is DataResult.Error.NetworkUnavailable)
    }
    
    @Test
    fun invoke_withCachedQuestion_returnsQuestionAndAnswers() = runTest {
        val question = TestData.createQuestion()
        val answers = TestData.createAnswerList(3)
        repository.getQuestionAnswersResult = DataResult.Success(answers)
        
        val result = useCase(questionId = 1, cachedQuestion = question)
        
        assertTrue(result is DataResult.Success)
        assertEquals(question, (result as DataResult.Success).data.question)
        assertEquals(3, result.data.answers.size)
    }
    
    @Test
    fun invoke_withoutCachedQuestion_fetchesQuestionAndAnswers() = runTest {
        val question = TestData.createQuestion(id = 1)
        val answers = TestData.createAnswerList(2)
        repository.getQuestionResult = DataResult.Success(question)
        repository.getQuestionAnswersResult = DataResult.Success(answers)
        
        val result = useCase(questionId = 1, cachedQuestion = null)
        
        assertTrue(result is DataResult.Success)
        assertEquals(question, (result as DataResult.Success).data.question)
        assertEquals(2, result.data.answers.size)
    }
    
    @Test
    fun invoke_whenQuestionFetchFails_propagatesError() = runTest {
        repository.getQuestionResult = DataResult.Error.HttpError(404, "Not Found")
        
        val result = useCase(questionId = 999, cachedQuestion = null)
        
        assertTrue(result is DataResult.Error.HttpError)
        assertEquals(404, (result as DataResult.Error.HttpError).code)
    }
    
    @Test
    fun invoke_whenAnswersFetchFails_propagatesError() = runTest {
        val question = TestData.createQuestion()
        repository.getQuestionAnswersResult = DataResult.Error.NetworkUnavailable
        
        val result = useCase(questionId = 1, cachedQuestion = question)
        
        assertTrue(result is DataResult.Error.NetworkUnavailable)
    }
    
    @Test
    fun invoke_returnsEmptyAnswersList() = runTest {
        val question = TestData.createQuestion()
        repository.getQuestionAnswersResult = DataResult.Success(emptyList())
        
        val result = useCase(questionId = 1, cachedQuestion = question)
        
        assertTrue(result is DataResult.Success)
        assertTrue((result as DataResult.Success).data.answers.isEmpty())
    }
}
