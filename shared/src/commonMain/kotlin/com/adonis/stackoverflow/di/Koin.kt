package com.adonis.stackoverflow.di

import com.adonis.stackoverflow.data.api.StackOverflowApi
import com.adonis.stackoverflow.data.api.StackOverflowApiImpl
import com.adonis.stackoverflow.data.api.createHttpClient
import com.adonis.stackoverflow.data.repository.QuestionRepositoryImpl
import com.adonis.stackoverflow.domain.repository.QuestionRepository
import com.adonis.stackoverflow.domain.usecase.GetQuestionDetailUseCase
import com.adonis.stackoverflow.domain.usecase.SearchQuestionsUseCase
import io.ktor.client.HttpClient

/**
 * Simple composition root for dependency injection.
 * 
 * Decision: Using manual DI over kotlin-inject or Koin.
 * Rationale: For a 2-screen app, a DI framework adds complexity without proportional
 * benefit. Constructor injection with a composition root provides the same testability
 * and compile-time safety without framework overhead.
 */
class AppContainer {
    
    private val httpClient: HttpClient by lazy { createHttpClient() }
    
    private val api: StackOverflowApi by lazy { StackOverflowApiImpl(httpClient) }
    
    private val repository: QuestionRepository by lazy { QuestionRepositoryImpl(api) }
    
    val searchQuestionsUseCase: SearchQuestionsUseCase by lazy { 
        SearchQuestionsUseCase(repository) 
    }
    
    val getQuestionDetailUseCase: GetQuestionDetailUseCase by lazy { 
        GetQuestionDetailUseCase(repository) 
    }
}

// Global container instance
private var _container: AppContainer? = null

val appContainer: AppContainer
    get() = _container ?: throw IllegalStateException(
        "AppContainer not initialized. Call initKoin() first."
    )

fun initKoin() {
    if (_container == null) {
        _container = AppContainer()
    }
}
