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

object Routes {
    const val SEARCH = "search"
    const val DETAIL = "detail/{questionId}"
    
    fun detailRoute(questionId: Int): String = "detail/$questionId"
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
                    QuestionCache.put(question)
                    navController.navigate(Routes.detailRoute(question.id))
                }
            )
        }
        
        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("questionId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val questionId = backStackEntry.arguments?.getInt("questionId") ?: return@composable
            val cachedQuestion = QuestionCache.get(questionId)
            
            val detailViewModel: DetailViewModel = viewModel(
                key = "detail_$questionId"
            ) {
                DetailViewModel(
                    questionId = questionId,
                    initialQuestion = cachedQuestion,
                    repository = appComponent.questionRepository,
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
