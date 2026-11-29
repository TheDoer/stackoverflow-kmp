package com.adonis.stackoverflow.di

import com.adonis.stackoverflow.data.api.StackOverflowApi
import com.adonis.stackoverflow.data.api.StackOverflowApiImpl
import com.adonis.stackoverflow.data.api.createHttpClient
import com.adonis.stackoverflow.data.repository.QuestionRepositoryImpl
import com.adonis.stackoverflow.domain.repository.QuestionRepository
import com.adonis.stackoverflow.domain.usecase.GetQuestionDetailUseCase
import com.adonis.stackoverflow.domain.usecase.SearchQuestionsUseCase
import io.ktor.client.HttpClient
import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import me.tatarka.inject.annotations.Scope

@Scope
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY_GETTER)
annotation class Singleton

@Singleton
@Component
abstract class AppComponent {
    
    abstract val searchQuestionsUseCase: SearchQuestionsUseCase
    abstract val getQuestionDetailUseCase: GetQuestionDetailUseCase
    
    @Singleton
    @Provides
    protected fun provideHttpClient(): HttpClient = createHttpClient()
    
    @Singleton
    @Provides
    protected fun provideStackOverflowApi(client: HttpClient): StackOverflowApi = 
        StackOverflowApiImpl(client)
    
    @Singleton
    @Provides
    protected fun provideQuestionRepository(api: StackOverflowApi): QuestionRepository = 
        QuestionRepositoryImpl(api)
    
    @Provides
    protected fun provideSearchQuestionsUseCase(repository: QuestionRepository): SearchQuestionsUseCase =
        SearchQuestionsUseCase(repository)
    
    @Provides
    protected fun provideGetQuestionDetailUseCase(repository: QuestionRepository): GetQuestionDetailUseCase =
        GetQuestionDetailUseCase(repository)
}
