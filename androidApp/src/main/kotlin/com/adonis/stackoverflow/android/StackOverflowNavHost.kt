package com.adonis.stackoverflow.android

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.adonis.stackoverflow.android.ui.detail.DetailScreen
import com.adonis.stackoverflow.android.ui.detail.DetailViewModel
import com.adonis.stackoverflow.android.ui.search.SearchScreen
import com.adonis.stackoverflow.android.ui.search.SearchViewModel
import com.adonis.stackoverflow.domain.model.Question
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.URLDecoder
import java.net.URLEncoder

object Routes {
    const val SEARCH = "search"
    const val DETAIL = "detail/{questionJson}"
    
    fun detailRoute(question: Question): String {
        val json = Json.encodeToString(question.toSerializable())
        val encoded = URLEncoder.encode(json, "UTF-8")
        return "detail/$encoded"
    }
}

@Composable
fun StackOverflowNavHost() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val appComponent = remember { (context.applicationContext as Application).appComponent }
    
    NavHost(
        navController = navController,
        startDestination = Routes.SEARCH
    ) {
        composable(Routes.SEARCH) {
            val searchViewModel: SearchViewModel = viewModel {
                SearchViewModel(
                    appComponent.searchQuestionsUseCase,
                    appComponent.networkMonitor
                )
            }
            
            SearchScreen(
                viewModel = searchViewModel,
                onNavigateToDetail = { question ->
                    navController.navigate(Routes.detailRoute(question))
                }
            )
        }
        
        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("questionJson") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val questionJson = backStackEntry.arguments?.getString("questionJson") ?: return@composable
            val decoded = URLDecoder.decode(questionJson, "UTF-8")
            val serializable = Json.decodeFromString<SerializableQuestion>(decoded)
            val question = serializable.toDomain()
            
            val detailViewModel: DetailViewModel = viewModel(
                key = "detail_${question.id}"
            ) {
                DetailViewModel(
                    question = question,
                    getQuestionDetailUseCase = appComponent.getQuestionDetailUseCase,
                    networkMonitor = appComponent.networkMonitor
                )
            }
            
            DetailScreen(
                viewModel = detailViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

// Serializable wrapper for passing Question through navigation
// Navigation args must be primitives or serializable, not complex domain objects
@kotlinx.serialization.Serializable
private data class SerializableQuestion(
    val id: Int,
    val title: String,
    val bodyHtml: String,
    val bodyPreview: String,
    val answerCount: Int,
    val voteCount: Int,
    val viewCount: Int,
    val hasAcceptedAnswer: Boolean,
    val acceptedAnswerId: Int?,
    val tags: List<String>,
    val authorUserId: Int?,
    val authorDisplayName: String,
    val authorProfileImageUrl: String?,
    val authorReputation: Int?,
    val askedDate: String,
    val lastActiveDate: String,
    val askedTimestamp: Long,
    val lastActiveTimestamp: Long
)

private fun Question.toSerializable() = SerializableQuestion(
    id = id,
    title = title,
    bodyHtml = bodyHtml,
    bodyPreview = bodyPreview,
    answerCount = answerCount,
    voteCount = voteCount,
    viewCount = viewCount,
    hasAcceptedAnswer = hasAcceptedAnswer,
    acceptedAnswerId = acceptedAnswerId,
    tags = tags,
    authorUserId = author.userId,
    authorDisplayName = author.displayName,
    authorProfileImageUrl = author.profileImageUrl,
    authorReputation = author.reputation,
    askedDate = askedDate,
    lastActiveDate = lastActiveDate,
    askedTimestamp = askedTimestamp,
    lastActiveTimestamp = lastActiveTimestamp
)

private fun SerializableQuestion.toDomain() = Question(
    id = id,
    title = title,
    bodyHtml = bodyHtml,
    bodyPreview = bodyPreview,
    answerCount = answerCount,
    voteCount = voteCount,
    viewCount = viewCount,
    hasAcceptedAnswer = hasAcceptedAnswer,
    acceptedAnswerId = acceptedAnswerId,
    tags = tags,
    author = com.adonis.stackoverflow.domain.model.Owner(
        userId = authorUserId,
        displayName = authorDisplayName,
        profileImageUrl = authorProfileImageUrl,
        reputation = authorReputation
    ),
    askedDate = askedDate,
    lastActiveDate = lastActiveDate,
    askedTimestamp = askedTimestamp,
    lastActiveTimestamp = lastActiveTimestamp
)
