package com.adonis.stackoverflow.presentation.detail

import app.cash.turbine.test
import com.adonis.stackoverflow.domain.model.DataResult
import com.adonis.stackoverflow.domain.usecase.GetQuestionDetailUseCase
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
        useCase = GetQuestionDetailUseCase(repository, networkMonitor)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createStateHolder(questionId: Int = 1) = DetailStateHolder(
        questionId = questionId,
        getQuestionDetailUseCase = useCase,
        scope = kotlinx.coroutines.CoroutineScope(testDispatcher)
    )

    @Test
    fun initialState_isEmpty() {
        val stateHolder = createStateHolder()

        val state = stateHolder.uiState.value
        assertNull(state.question)
        assertTrue(state.answers.isEmpty())
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun loadDetail_whenNoNetwork_emitsError() = runTest {
        networkMonitor.setConnected(false)
        val stateHolder = createStateHolder()

        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = stateHolder.uiState.value
        assertTrue(state.error is DataResult.Error.NetworkUnavailable)
        assertFalse(state.isLoading)
    }

    @Test
    fun loadDetail_success_loadsQuestionAndAnswers() = runTest {
        val question = TestData.createQuestion(id = 1)
        val answers = TestData.createAnswerList(3)
        repository.getQuestionResult = DataResult.Success(question)
        repository.getQuestionAnswersResult = DataResult.Success(answers)

        val stateHolder = createStateHolder(questionId = 1)
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = stateHolder.uiState.value
        assertEquals(question, state.question)
        assertEquals(3, state.answers.size)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun loadDetail_whenQuestionFetchFails_emitsError() = runTest {
        repository.getQuestionResult = DataResult.Error.HttpError(404, "Not found")

        val stateHolder = createStateHolder(questionId = 999)
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = stateHolder.uiState.value
        assertTrue(state.error is DataResult.Error.HttpError)
        assertNull(state.question)
    }

    @Test
    fun loadDetail_whenAnswersFetchFails_emitsError() = runTest {
        val question = TestData.createQuestion(id = 1)
        repository.getQuestionResult = DataResult.Success(question)
        repository.getQuestionAnswersResult = DataResult.Error.HttpError(500, "Server error")

        val stateHolder = createStateHolder(questionId = 1)
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = stateHolder.uiState.value
        assertTrue(state.error is DataResult.Error.HttpError)
    }

    @Test
    fun changeSortOrder_updatesSortOrder() = runTest {
        val stateHolder = createStateHolder()

        stateHolder.changeSortOrder(AnswerSortOrder.VOTES)

        assertEquals(AnswerSortOrder.VOTES, stateHolder.uiState.value.sortOrder)
    }

    @Test
    fun sortedAnswers_sortsByVotes() = runTest {
        val question = TestData.createQuestion(id = 1)
        val answers = listOf(
            TestData.createAnswer(id = 1, voteCount = 5),
            TestData.createAnswer(id = 2, voteCount = 15),
            TestData.createAnswer(id = 3, voteCount = 10)
        )
        repository.getQuestionResult = DataResult.Success(question)
        repository.getQuestionAnswersResult = DataResult.Success(answers)

        val stateHolder = createStateHolder()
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
        val question = TestData.createQuestion(id = 1)
        val answers = listOf(
            TestData.createAnswer(id = 1, createdTimestamp = 3000L),
            TestData.createAnswer(id = 2, createdTimestamp = 1000L),
            TestData.createAnswer(id = 3, createdTimestamp = 2000L)
        )
        repository.getQuestionResult = DataResult.Success(question)
        repository.getQuestionAnswersResult = DataResult.Success(answers)

        val stateHolder = createStateHolder()
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()

        stateHolder.changeSortOrder(AnswerSortOrder.OLDEST)

        val sorted = stateHolder.uiState.value.sortedAnswers
        assertEquals(1000L, sorted[0].createdTimestamp)
        assertEquals(2000L, sorted[1].createdTimestamp)
        assertEquals(3000L, sorted[2].createdTimestamp)
    }

    @Test
    fun clearError_keepsAnswersLoaded() = runTest {
        val question = TestData.createQuestion(id = 1)
        val answers = TestData.createAnswerList(3)
        repository.getQuestionResult = DataResult.Success(question)
        repository.getQuestionAnswersResult = DataResult.Success(answers)

        val stateHolder = createStateHolder()
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()

        repository.getQuestionAnswersResult = DataResult.Error.HttpError(500, "fail")
        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()

        stateHolder.clearError()

        val state = stateHolder.uiState.value
        assertNull(state.error)
        assertEquals(3, state.answers.size)
    }

    @Test
    fun retry_loadsDetailAgain() = runTest {
        networkMonitor.setConnected(false)
        val stateHolder = createStateHolder()

        stateHolder.loadDetail()
        testDispatcher.scheduler.advanceUntilIdle()

        networkMonitor.setConnected(true)
        val question = TestData.createQuestion(id = 1)
        repository.getQuestionResult = DataResult.Success(question)
        repository.getQuestionAnswersResult = DataResult.Success(TestData.createAnswerList(2))

        stateHolder.retry()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = stateHolder.uiState.value
        assertEquals(2, state.answers.size)
        assertNull(state.error)
    }

    @Test
    fun navigateBack_emitsEvent() = runTest {
        val stateHolder = createStateHolder()

        stateHolder.onNavigateBack.test {
            stateHolder.navigateBack()
            awaitItem()
        }
    }
}
