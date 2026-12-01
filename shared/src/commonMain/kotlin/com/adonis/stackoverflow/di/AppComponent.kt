package com.adonis.stackoverflow.di

import com.adonis.stackoverflow.data.api.StackOverflowApi
import com.adonis.stackoverflow.data.api.StackOverflowApiImpl
import com.adonis.stackoverflow.data.api.createHttpClient
import com.adonis.stackoverflow.data.repository.QuestionRepositoryImpl
import com.adonis.stackoverflow.domain.network.NetworkMonitor
import com.adonis.stackoverflow.domain.repository.QuestionRepository
import com.adonis.stackoverflow.domain.usecase.GetQuestionDetailUseCase
import com.adonis.stackoverflow.domain.usecase.SearchQuestionsUseCase
import io.ktor.client.HttpClient
import me.tatarka.inject.annotations.Provides
import me.tatarka.inject.annotations.Scope

@Scope
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY_GETTER)
annotation class Singleton

interface AppComponent {
    
    val searchQuestionsUseCase: SearchQuestionsUseCase
    val getQuestionDetailUseCase: GetQuestionDetailUseCase
    val questionRepository: QuestionRepository
    val networkMonitor: NetworkMonitor
}

interface SharedProvides {
    
    @Singleton
    @Provides
    fun provideHttpClient(): HttpClient = createHttpClient()
    
    @Singleton
    @Provides
    fun provideStackOverflowApi(client: HttpClient): StackOverflowApi = 
        StackOverflowApiImpl(client)
    
    @Singleton
    @Provides
    fun provideQuestionRepository(api: StackOverflowApi): QuestionRepository = 
        QuestionRepositoryImpl(api)
    
    @Provides
    fun provideSearchQuestionsUseCase(
        repository: QuestionRepository,
        networkMonitor: NetworkMonitor
    ): SearchQuestionsUseCase = SearchQuestionsUseCase(repository, networkMonitor)
    
    @Provides
    fun provideGetQuestionDetailUseCase(
        repository: QuestionRepository,
        networkMonitor: NetworkMonitor
    ): GetQuestionDetailUseCase = GetQuestionDetailUseCase(repository, networkMonitor)
}
