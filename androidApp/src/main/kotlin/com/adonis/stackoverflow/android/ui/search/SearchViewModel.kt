package com.adonis.stackoverflow.android.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.network.NetworkMonitor
import com.adonis.stackoverflow.domain.usecase.SearchQuestionsUseCase
import com.adonis.stackoverflow.presentation.search.SearchStateHolder
import com.adonis.stackoverflow.presentation.search.SearchUiState
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

class SearchViewModel(
    searchQuestionsUseCase: SearchQuestionsUseCase,
    networkMonitor: NetworkMonitor
) : ViewModel() {
    
    private val stateHolder = SearchStateHolder(
        searchQuestionsUseCase = searchQuestionsUseCase,
        networkMonitor = networkMonitor,
        scope = viewModelScope
    )
    
    val uiState: StateFlow<SearchUiState> = stateHolder.uiState
    val navigateToDetail: SharedFlow<Question> = stateHolder.navigateToDetail
    
    fun updateQuery(query: String) = stateHolder.updateQuery(query)
    fun search() = stateHolder.search()
    fun loadMore() = stateHolder.loadMore()
    fun retry() = stateHolder.retry()
    fun clearError() = stateHolder.clearError()
    fun selectQuestion(question: Question) = stateHolder.selectQuestion(question)
}
