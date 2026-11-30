package com.adonis.stackoverflow.domain.usecase

import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.testutil.FakeQuestionRepository
import com.adonis.stackoverflow.testutil.TestData
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetQuestionDetailUseCaseTest {
    
    private lateinit var repository: FakeQuestionRepository
    private lateinit var useCase: GetQuestionDetailUseCase
    
    @BeforeTest
    fun setUp() {
        repository = FakeQuestionRepository()
        useCase = GetQuestionDetailUseCase(repository)
    }
    
    @Test
    fun invoke_returnsAnswersFromRepository() = runTest {
        val answers = TestData.createAnswerList(3)
        repository.getQuestionAnswersResult = DataResult.Success(answers)
        
        val result = useCase(questionId = 1)
        
        assertTrue(result is DataResult.Success)
        assertEquals(3, (result as DataResult.Success).data.size)
    }
    
    @Test
    fun invoke_whenRepositoryReturnsError_propagatesError() = runTest {
        repository.getQuestionAnswersResult = DataResult.Error.NetworkUnavailable
        
        val result = useCase(questionId = 1)
        
        assertTrue(result is DataResult.Error.NetworkUnavailable)
    }
    
    @Test
    fun invoke_whenRepositoryReturnsHttpError_propagatesError() = runTest {
        repository.getQuestionAnswersResult = DataResult.Error.HttpError(404, "Not Found")
        
        val result = useCase(questionId = 999)
        
        assertTrue(result is DataResult.Error.HttpError)
        assertEquals(404, (result as DataResult.Error.HttpError).code)
    }
    
    @Test
    fun invoke_returnsEmptyListWhenNoAnswers() = runTest {
        repository.getQuestionAnswersResult = DataResult.Success(emptyList())
        
        val result = useCase(questionId = 1)
        
        assertTrue(result is DataResult.Success)
        assertTrue((result as DataResult.Success).data.isEmpty())
    }
}
