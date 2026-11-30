package com.adonis.stackoverflow.presentation.search

import app.cash.turbine.test
import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.model.PaginatedResult
import com.adonis.stackoverflow.domain.usecase.SearchQuestionsUseCase
import com.adonis.stackoverflow.presentation.common.UiState
import com.adonis.stackoverflow.testutil.FakeNetworkMonitor
import com.adonis.stackoverflow.testutil.FakeQuestionRepository
import com.adonis.stackoverflow.testutil.TestData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SearchStateHolderTest {
    
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeQuestionRepository
    private lateinit var networkMonitor: FakeNetworkMonitor
    private lateinit var useCase: SearchQuestionsUseCase
    private lateinit var stateHolder: SearchStateHolder
    
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeQuestionRepository()
        networkMonitor = FakeNetworkMonitor()
        useCase = SearchQuestionsUseCase(repository)
        stateHolder = SearchStateHolder(
            searchQuestionsUseCase = useCase,
            networkMonitor = networkMonitor,
            scope = kotlinx.coroutines.CoroutineScope(testDispatcher)
        )
    }
    
    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun initialState_isDefault() {
        val state = stateHolder.uiState.value
        
        assertEquals("", state.query)
        assertTrue(state.questionsResult is UiState.Default)
        assertFalse(state.isLoadingMore)
        assertFalse(state.hasMore)
    }
    
    @Test
    fun updateQuery_updatesState() = runTest {
        stateHolder.updateQuery("kotlin")
        
        assertEquals("kotlin", stateHolder.uiState.value.query)
    }
    
    @Test
    fun search_withBlankQuery_doesNothing() = runTest {
        stateHolder.updateQuery("")
        stateHolder.search()
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertTrue(stateHolder.uiState.value.questionsResult is UiState.Default)
        assertEquals(0, repository.searchQuestionsCallCount)
    }
    
    @Test
    fun search_whenNoNetwork_emitsNetworkError() = runTest {
        networkMonitor.setConnected(false)
        stateHolder.updateQuery("kotlin")
        stateHolder.search()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = stateHolder.uiState.value
        assertTrue(state.questionsResult is UiState.Error)
        assertTrue((state.questionsResult as UiState.Error).error is DataResult.Error.NetworkUnavailable)
    }
    
    @Test
    fun search_success_emitsQuestions() = runTest {
        val questions = TestData.createQuestionList(5)
        repository.searchQuestionsResult = DataResult.Success(
            PaginatedResult(questions, hasMore = true)
        )
        
        stateHolder.updateQuery("kotlin")
        stateHolder.search()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = stateHolder.uiState.value
        assertTrue(state.questionsResult is UiState.Success)
        assertEquals(5, state.questions.size)
        assertTrue(state.hasMore)
        assertEquals(1, state.currentPage)
    }
    
    @Test
    fun search_error_emitsError() = runTest {
        repository.searchQuestionsResult = DataResult.Error.HttpError(500, "Server Error")
        
        stateHolder.updateQuery("kotlin")
        stateHolder.search()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = stateHolder.uiState.value
        assertTrue(state.questionsResult is UiState.Error)
    }
    
    @Test
    fun loadMore_appendsQuestions() = runTest {
        val firstPage = TestData.createQuestionList(5)
        repository.searchQuestionsResult = DataResult.Success(
            PaginatedResult(firstPage, hasMore = true)
        )
        
        stateHolder.updateQuery("kotlin")
        stateHolder.search()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val secondPage = (6..10).map { TestData.createQuestion(id = it, title = "Question $it") }
        repository.searchQuestionsResult = DataResult.Success(
            PaginatedResult(secondPage, hasMore = false)
        )
        
        stateHolder.loadMore()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = stateHolder.uiState.value
        assertEquals(10, state.questions.size)
        assertEquals(2, state.currentPage)
        assertFalse(state.hasMore)
    }
    
    @Test
    fun loadMore_whenNoMoreItems_doesNothing() = runTest {
        val questions = TestData.createQuestionList(5)
        repository.searchQuestionsResult = DataResult.Success(
            PaginatedResult(questions, hasMore = false)
        )
        
        stateHolder.updateQuery("kotlin")
        stateHolder.search()
        testDispatcher.scheduler.advanceUntilIdle()
        repository.searchQuestionsCallCount = 0
        
        stateHolder.loadMore()
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals(0, repository.searchQuestionsCallCount)
    }
    
    @Test
    fun loadMore_onError_setsLoadMoreError() = runTest {
        val questions = TestData.createQuestionList(5)
        repository.searchQuestionsResult = DataResult.Success(
            PaginatedResult(questions, hasMore = true)
        )
        
        stateHolder.updateQuery("kotlin")
        stateHolder.search()
        testDispatcher.scheduler.advanceUntilIdle()
        
        repository.searchQuestionsResult = DataResult.Error.HttpError(500, "Server Error")
        
        stateHolder.loadMore()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = stateHolder.uiState.value
        assertFalse(state.isLoadingMore)
        assertTrue(state.loadMoreError is DataResult.Error.HttpError)
        assertEquals(5, state.questions.size)
    }
    
    @Test
    fun search_cancelsLoadMore() = runTest {
        val questions = TestData.createQuestionList(5)
        repository.searchQuestionsResult = DataResult.Success(
            PaginatedResult(questions, hasMore = true)
        )
        
        stateHolder.updateQuery("kotlin")
        stateHolder.search()
        testDispatcher.scheduler.advanceUntilIdle()
        
        stateHolder.loadMore()
        
        stateHolder.updateQuery("android")
        stateHolder.search()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = stateHolder.uiState.value
        assertFalse(state.isLoadingMore)
    }
    
    @Test
    fun clearLoadMoreError_clearsError() = runTest {
        val questions = TestData.createQuestionList(5)
        repository.searchQuestionsResult = DataResult.Success(
            PaginatedResult(questions, hasMore = true)
        )
        
        stateHolder.updateQuery("kotlin")
        stateHolder.search()
        testDispatcher.scheduler.advanceUntilIdle()
        
        repository.searchQuestionsResult = DataResult.Error.HttpError(500, "Server Error")
        stateHolder.loadMore()
        testDispatcher.scheduler.advanceUntilIdle()
        
        stateHolder.clearLoadMoreError()
        
        assertNull(stateHolder.uiState.value.loadMoreError)
    }
    
    @Test
    fun loadMore_whenNoNetwork_doesNothing() = runTest {
        val questions = TestData.createQuestionList(5)
        repository.searchQuestionsResult = DataResult.Success(
            PaginatedResult(questions, hasMore = true)
        )
        
        stateHolder.updateQuery("kotlin")
        stateHolder.search()
        testDispatcher.scheduler.advanceUntilIdle()
        
        networkMonitor.setConnected(false)
        repository.searchQuestionsCallCount = 0
        
        stateHolder.loadMore()
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals(0, repository.searchQuestionsCallCount)
    }
    
    @Test
    fun clearError_resetsToDefault() = runTest {
        repository.searchQuestionsResult = DataResult.Error.NetworkUnavailable
        
        stateHolder.updateQuery("kotlin")
        stateHolder.search()
        testDispatcher.scheduler.advanceUntilIdle()
        
        stateHolder.clearError()
        
        assertTrue(stateHolder.uiState.value.questionsResult is UiState.Default)
    }
    
    @Test
    fun retry_searchesAgain() = runTest {
        repository.searchQuestionsResult = DataResult.Error.NetworkUnavailable
        stateHolder.updateQuery("kotlin")
        stateHolder.search()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val questions = TestData.createQuestionList(5)
        repository.searchQuestionsResult = DataResult.Success(
            PaginatedResult(questions, hasMore = false)
        )
        networkMonitor.setConnected(true)
        
        stateHolder.retry()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = stateHolder.uiState.value
        assertTrue(state.questionsResult is UiState.Success)
        assertEquals(5, state.questions.size)
    }
    
    @Test
    fun selectQuestion_emitsNavigation() = runTest {
        val question = TestData.createQuestion()
        
        stateHolder.navigateToDetail.test {
            stateHolder.selectQuestion(question)
            assertEquals(question, awaitItem())
        }
    }
}
