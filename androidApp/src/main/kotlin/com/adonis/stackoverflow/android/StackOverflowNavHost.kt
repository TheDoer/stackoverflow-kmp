package com.adonis.stackoverflow.android

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.adonis.stackoverflow.android.navigation.SelectedQuestionHolder
import com.adonis.stackoverflow.android.ui.detail.DetailScreen
import com.adonis.stackoverflow.android.ui.detail.DetailViewModel
import com.adonis.stackoverflow.android.ui.search.SearchScreen
import com.adonis.stackoverflow.android.ui.search.SearchViewModel

object Routes {
    const val SEARCH = "search"
    const val DETAIL = "detail"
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
                SearchViewModel(appComponent.searchQuestionsUseCase)
            }

            SearchScreen(
                viewModel = searchViewModel,
                onNavigateToDetail = { question ->
                    SelectedQuestionHolder.set(question)
                    navController.navigate(Routes.DETAIL)
                }
            )
        }

        composable(Routes.DETAIL) {
            val question = SelectedQuestionHolder.get()

            if (question == null) {
                navController.popBackStack()
                return@composable
            }

            val detailViewModel: DetailViewModel = viewModel(
                key = "detail_${question.id}"
            ) {
                DetailViewModel(
                    question = question,
                    getQuestionDetailUseCase = appComponent.getQuestionDetailUseCase
                )
            }

            DetailScreen(
                viewModel = detailViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
