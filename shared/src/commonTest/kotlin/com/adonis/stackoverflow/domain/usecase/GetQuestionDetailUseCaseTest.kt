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
        val question = TestData.createQuestion(id = 1)

        val result = useCase(question)

        assertTrue(result is DataResult.Error.NetworkUnavailable)
    }

    @Test
    fun invoke_success_returnsQuestionWithAnswers() = runTest {
        val question = TestData.createQuestion(id = 1)
        val answers = TestData.createAnswerList(3)
        repository.getQuestionAnswersResult = DataResult.Success(answers)

        val result = useCase(question)

        assertTrue(result is DataResult.Success)
        assertEquals(question, (result as DataResult.Success).data.question)
        assertEquals(3, result.data.answers.size)
    }

    @Test
    fun invoke_whenAnswersFetchFails_propagatesError() = runTest {
        val question = TestData.createQuestion(id = 1)
        repository.getQuestionAnswersResult = DataResult.Error.HttpError(500, "Server Error")

        val result = useCase(question)

        assertTrue(result is DataResult.Error.HttpError)
    }

    @Test
    fun invoke_returnsEmptyAnswersList() = runTest {
        val question = TestData.createQuestion(id = 1)
        repository.getQuestionAnswersResult = DataResult.Success(emptyList())

        val result = useCase(question)

        assertTrue(result is DataResult.Success)
        assertTrue((result as DataResult.Success).data.answers.isEmpty())
    }
}
