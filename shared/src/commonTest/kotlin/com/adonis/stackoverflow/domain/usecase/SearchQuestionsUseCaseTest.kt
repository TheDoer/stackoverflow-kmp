package com.adonis.stackoverflow.domain.usecase

import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.PaginatedResult
import com.adonis.stackoverflow.testutil.FakeNetworkMonitor
import com.adonis.stackoverflow.testutil.FakeQuestionRepository
import com.adonis.stackoverflow.testutil.TestData
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchQuestionsUseCaseTest {
    
    private lateinit var repository: FakeQuestionRepository
    private lateinit var networkMonitor: FakeNetworkMonitor
    private lateinit var useCase: SearchQuestionsUseCase
    
    @BeforeTest
    fun setUp() {
        repository = FakeQuestionRepository()
        networkMonitor = FakeNetworkMonitor()
        useCase = SearchQuestionsUseCase(repository, networkMonitor)
    }
    
    @Test
    fun invoke_whenNoNetwork_returnsNetworkError() = runTest {
        networkMonitor.setConnected(false)
        
        val result = useCase("kotlin")
        
        assertTrue(result is DataResult.Error.NetworkUnavailable)
        assertEquals(0, repository.searchQuestionsCallCount)
    }
    
    @Test
    fun invoke_withBlankQuery_returnsEmptySuccess() = runTest {
        val result = useCase("")
        
        assertTrue(result is DataResult.Success)
        assertTrue((result as DataResult.Success).data.items.isEmpty())
        assertEquals(0, repository.searchQuestionsCallCount)
    }
    
    @Test
    fun invoke_withWhitespaceOnlyQuery_returnsEmptySuccess() = runTest {
        val result = useCase("   ")
        
        assertTrue(result is DataResult.Success)
        assertTrue((result as DataResult.Success).data.items.isEmpty())
        assertEquals(0, repository.searchQuestionsCallCount)
    }
    
    @Test
    fun invoke_withValidQuery_callsRepository() = runTest {
        val questions = TestData.createQuestionList(3)
        repository.searchQuestionsResult = DataResult.Success(
            PaginatedResult(questions, hasMore = true)
        )
        
        val result = useCase("kotlin")
        
        assertTrue(result is DataResult.Success)
        assertEquals(3, (result as DataResult.Success).data.items.size)
        assertEquals(1, repository.searchQuestionsCallCount)
        assertEquals("kotlin", repository.lastSearchQuery)
        assertEquals(1, repository.lastSearchPage)
    }
    
    @Test
    fun invoke_withQueryWithWhitespace_trimsQuery() = runTest {
        repository.searchQuestionsResult = DataResult.Success(
            PaginatedResult(emptyList(), hasMore = false)
        )
        
        useCase("  kotlin coroutines  ")
        
        assertEquals("kotlin coroutines", repository.lastSearchQuery)
    }
    
    @Test
    fun invoke_withPage_passesPageToRepository() = runTest {
        repository.searchQuestionsResult = DataResult.Success(
            PaginatedResult(emptyList(), hasMore = false)
        )
        
        useCase("kotlin", page = 3)
        
        assertEquals(3, repository.lastSearchPage)
    }
    
    @Test
    fun invoke_whenRepositoryReturnsError_propagatesError() = runTest {
        repository.searchQuestionsResult = DataResult.Error.NetworkUnavailable
        
        val result = useCase("kotlin")
        
        assertTrue(result is DataResult.Error.NetworkUnavailable)
    }
    
    @Test
    fun invoke_whenRepositoryReturnsHttpError_propagatesError() = runTest {
        repository.searchQuestionsResult = DataResult.Error.HttpError(500, "Server Error")
        
        val result = useCase("kotlin")
        
        assertTrue(result is DataResult.Error.HttpError)
        assertEquals(500, (result as DataResult.Error.HttpError).code)
    }
    
    @Test
    fun invoke_preservesPaginationInfo() = runTest {
        repository.searchQuestionsResult = DataResult.Success(
            PaginatedResult(TestData.createQuestionList(10), hasMore = true)
        )
        
        val result = useCase("kotlin")
        
        assertTrue(result is DataResult.Success)
        assertTrue((result as DataResult.Success).data.hasMore)
    }
}
