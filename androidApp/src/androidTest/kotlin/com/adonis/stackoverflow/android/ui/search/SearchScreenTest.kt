package com.adonis.stackoverflow.android.ui.search

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adonis.stackoverflow.android.ui.theme.StackOverflowTheme
import com.adonis.stackoverflow.domain.model.Owner
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.presentation.search.SearchUiState
import kotlinx.collections.immutable.persistentListOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun searchScreen_showsSearchField() {
        composeTestRule.setContent {
            StackOverflowTheme {
                SearchScreenContent(
                    uiState = SearchUiState(),
                    onQueryChange = {},
                    onSearch = {},
                    onQuestionClick = {},
                    onRetry = {},
                    onLoadMore = {},
                    onRetryLoadMore = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("searchField").assertIsDisplayed()
    }

    @Test
    fun searchScreen_showsLoadingIndicator_whenLoading() {
        composeTestRule.setContent {
            StackOverflowTheme {
                SearchScreenContent(
                    uiState = SearchUiState(isLoading = true),
                    onQueryChange = {},
                    onSearch = {},
                    onQuestionClick = {},
                    onRetry = {},
                    onLoadMore = {},
                    onRetryLoadMore = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("loadingIndicator").assertIsDisplayed()
    }

    @Test
    fun searchScreen_showsQuestionList_whenQuestionsExist() {
        val testQuestions = persistentListOf(
            createTestQuestion(1, "How to use Kotlin coroutines?"),
            createTestQuestion(2, "What is Jetpack Compose?")
        )

        composeTestRule.setContent {
            StackOverflowTheme {
                SearchScreenContent(
                    uiState = SearchUiState(
                        questions = testQuestions,
                        query = "kotlin"
                    ),
                    onQueryChange = {},
                    onSearch = {},
                    onQuestionClick = {},
                    onRetry = {},
                    onLoadMore = {},
                    onRetryLoadMore = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("questionList").assertIsDisplayed()
        composeTestRule.onNodeWithTag("questionItem_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("questionItem_2").assertIsDisplayed()
    }

    @Test
    fun searchScreen_searchFieldAcceptsInput() {
        var capturedQuery = ""

        composeTestRule.setContent {
            StackOverflowTheme {
                SearchScreenContent(
                    uiState = SearchUiState(),
                    onQueryChange = { capturedQuery = it },
                    onSearch = {},
                    onQuestionClick = {},
                    onRetry = {},
                    onLoadMore = {},
                    onRetryLoadMore = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("searchField").performTextInput("kotlin")
        assert(capturedQuery == "kotlin")
    }

    @Test
    fun searchScreen_questionClick_triggersCallback() {
        var clickedQuestionId: Int? = null
        val testQuestions = persistentListOf(createTestQuestion(1, "Test Question"))

        composeTestRule.setContent {
            StackOverflowTheme {
                SearchScreenContent(
                    uiState = SearchUiState(
                        questions = testQuestions,
                        query = "test"
                    ),
                    onQueryChange = {},
                    onSearch = {},
                    onQuestionClick = { clickedQuestionId = it.id },
                    onRetry = {},
                    onLoadMore = {},
                    onRetryLoadMore = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("questionItem_1").performClick()
        assert(clickedQuestionId == 1)
    }

    private fun createTestQuestion(id: Int, title: String) = Question(
        id = id,
        title = title,
        body = emptyList(),
        bodyPreview = "Test body preview",
        answerCount = 5,
        voteCount = 10,
        viewCount = 100,
        askedTimestamp = 1700000000L,
        lastActiveTimestamp = 1700000000L,
        hasAcceptedAnswer = false,
        acceptedAnswerId = null,
        tags = listOf("kotlin", "android"),
        author = Owner(
            userId = 1,
            displayName = "Adonis Rumbwere",
            profileImageUrl = null,
            reputation = 1000
        )
    )
}
