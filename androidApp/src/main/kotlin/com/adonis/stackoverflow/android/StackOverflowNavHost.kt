package com.adonis.stackoverflow.android

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adonis.stackoverflow.android.ui.search.SearchScreen
import com.adonis.stackoverflow.android.ui.search.SearchViewModel
import com.adonis.stackoverflow.domain.model.Question

@Composable
fun StackOverflowNavHost() {
    val context = LocalContext.current
    val appComponent = remember { (context.applicationContext as Application).appComponent }
    
    val searchViewModel: SearchViewModel = viewModel {
        SearchViewModel(appComponent.searchQuestionsUseCase)
    }
    
    SearchScreen(
        viewModel = searchViewModel,
        onNavigateToDetail = { question: Question ->
            // TODO: Navigate to detail screen
        }
    )
}
