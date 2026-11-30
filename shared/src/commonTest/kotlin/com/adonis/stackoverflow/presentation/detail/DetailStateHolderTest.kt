package com.adonis.stackoverflow.presentation.detail

import app.cash.turbine.test
import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.usecase.GetQuestionDetailUseCase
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DetailStateHolderTest {
    
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeQuestionRepository
    private lateinit var networkMonitor: FakeNetworkMonitor
    private lateinit var useCase: GetQuestionDetailUseCase
    
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeQuestionRepository()
        networkMonitor = FakeNetworkMonitor()
        useCase = GetQuestionDetailUseCase(repository)
    }
    
    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    private fun createStateHolder(
        questionId: Int = 1,
        initialQuestion: com.adonis.stackoverflow.domain.model.Question? = null
    ) = DetailStateHolder(
        questionId = questionId,
        initialQuestion = initialQuestion,
        repository = repository,
        getQuestionDetailUseCase = useCase,
        networkMonitor = networkMonitor,
        scope = kotlinx.coroutines.CoroutineScope(testDispatcher)
    )
    
    @Test
    fun initialState_withQuestion_containsQuestion() {
        val question = TestData.createQuestion()
        val stateHolder = createStateHolder(initialQuestion = question)
        
        assertEquals(question, stateHolder.uiState.value.question)
        assertTrue(stateHolder.uiState.value.answersResult is UiState.Default)
    }
    
    @Test
    fun initialState_withoutQuestion_hasNullQuestion() {
        val stateHolder = createStateHolder(initialQuestion = null)
        
        assertNull(stateHolder.uiState.value.question)
    }
    
    @Test
    fun loadDetail_whenNoNetwork_emitsError() = runTest {
        networkMonitor.setConnected(false)
        val stateHolder = createStateHolder(initialQuestion = TestData.createQuestion())
        
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = stateHolder.uiState.value
        assertTrue(state.answersResult is UiState.Error)
        assertTrue((state.answersResult as UiState.Error).error is DataResult.Error.NetworkUnavailable)
    }
    
    @Test
    fun loadDetail_withInitialQuestion_loadsAnswers() = runTest {
        val question = TestData.createQuestion()
        val answers = TestData.createAnswerList(3)
        repository.getQuestionAnswersResult = DataResult.Success(answers)
        
        val stateHolder = createStateHolder(initialQuestion = question)
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = stateHolder.uiState.value
        assertTrue(state.answersResult is UiState.Success)
        assertEquals(3, state.answers.size)
    }
    
    @Test
    fun loadDetail_withoutInitialQuestion_fetchesQuestion() = runTest {
        val question = TestData.createQuestion(id = 1)
        val answers = TestData.createAnswerList(2)
        repository.getQuestionResult = DataResult.Success(question)
        repository.getQuestionAnswersResult = DataResult.Success(answers)
        
        val stateHolder = createStateHolder(questionId = 1, initialQuestion = null)
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = stateHolder.uiState.value
        assertEquals(question, state.question)
        assertEquals(2, state.answers.size)
    }
    
    @Test
    fun loadDetail_whenQuestionFetchFails_emitsError() = runTest {
        repository.getQuestionResult = DataResult.Error.HttpError(404, "Not found")
        
        val stateHolder = createStateHolder(questionId = 999, initialQuestion = null)
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = stateHolder.uiState.value
        assertTrue(state.answersResult is UiState.Error)
        assertNull(state.question)
    }
    
    @Test
    fun loadDetail_whenAnswersFetchFails_emitsError() = runTest {
        val question = TestData.createQuestion()
        repository.getQuestionAnswersResult = DataResult.Error.HttpError(500, "Server error")
        
        val stateHolder = createStateHolder(initialQuestion = question)
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = stateHolder.uiState.value
        assertTrue(state.answersResult is UiState.Error)
        assertEquals(question, state.question)
    }
    
    @Test
    fun changeSortOrder_updatesSortOrder() = runTest {
        val stateHolder = createStateHolder(initialQuestion = TestData.createQuestion())
        
        stateHolder.changeSortOrder(AnswerSortOrder.VOTES)
        
        assertEquals(AnswerSortOrder.VOTES, stateHolder.uiState.value.sortOrder)
    }
    
    @Test
    fun sortedAnswers_sortsByVotes() = runTest {
        val answers = listOf(
            TestData.createAnswer(id = 1, voteCount = 5),
            TestData.createAnswer(id = 2, voteCount = 15),
            TestData.createAnswer(id = 3, voteCount = 10)
        )
        repository.getQuestionAnswersResult = DataResult.Success(answers)
        
        val stateHolder = createStateHolder(initialQuestion = TestData.createQuestion())
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()
        
        stateHolder.changeSortOrder(AnswerSortOrder.VOTES)
        
        val sorted = stateHolder.uiState.value.sortedAnswers
        assertEquals(15, sorted[0].voteCount)
        assertEquals(10, sorted[1].voteCount)
        assertEquals(5, sorted[2].voteCount)
    }
    
    @Test
    fun sortedAnswers_sortsByOldest() = runTest {
        val answers = listOf(
            TestData.createAnswer(id = 1, createdTimestamp = 3000L),
            TestData.createAnswer(id = 2, createdTimestamp = 1000L),
            TestData.createAnswer(id = 3, createdTimestamp = 2000L)
        )
        repository.getQuestionAnswersResult = DataResult.Success(answers)
        
        val stateHolder = createStateHolder(initialQuestion = TestData.createQuestion())
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()
        
        stateHolder.changeSortOrder(AnswerSortOrder.OLDEST)
        
        val sorted = stateHolder.uiState.value.sortedAnswers
        assertEquals(1000L, sorted[0].createdTimestamp)
        assertEquals(2000L, sorted[1].createdTimestamp)
        assertEquals(3000L, sorted[2].createdTimestamp)
    }
    
    @Test
    fun clearError_resetsToDefault() = runTest {
        networkMonitor.setConnected(false)
        val stateHolder = createStateHolder(initialQuestion = TestData.createQuestion())
        
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()
        
        stateHolder.clearError()
        
        assertTrue(stateHolder.uiState.value.answersResult is UiState.Default)
    }
    
    @Test
    fun retry_loadsDetailAgain() = runTest {
        networkMonitor.setConnected(false)
        val stateHolder = createStateHolder(initialQuestion = TestData.createQuestion())
        
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()
        
        networkMonitor.setConnected(true)
        repository.getQuestionAnswersResult = DataResult.Success(TestData.createAnswerList(2))
        
        stateHolder.retry()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = stateHolder.uiState.value
        assertTrue(state.answersResult is UiState.Success)
        assertEquals(2, state.answers.size)
    }
    
    @Test
    fun navigateBack_emitsEvent() = runTest {
        val stateHolder = createStateHolder(initialQuestion = TestData.createQuestion())
        
        stateHolder.onNavigateBack.test {
            stateHolder.navigateBack()
            awaitItem()
        }
    }
}
