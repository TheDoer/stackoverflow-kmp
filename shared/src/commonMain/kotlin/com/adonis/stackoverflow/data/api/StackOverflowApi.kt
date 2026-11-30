package com.adonis.stackoverflow.data.api

import com.adonis.stackoverflow.data.api.dto.AnswersResponseDto
import com.adonis.stackoverflow.data.api.dto.SearchResponseDto
import com.adonis.stackoverflow.domain.model.DataResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess
import kotlinx.io.IOException
import kotlin.coroutines.cancellation.CancellationException

interface StackOverflowApi {
    suspend fun searchQuestions(query: String, page: Int = 1, pageSize: Int = 20): DataResult<SearchResponseDto>
    suspend fun getQuestion(questionId: Int): DataResult<SearchResponseDto>
    suspend fun getQuestionAnswers(questionId: Int, pageSize: Int = 100): DataResult<AnswersResponseDto>
}

class StackOverflowApiImpl(
    private val client: HttpClient
) : StackOverflowApi {
    
    companion object {
        private const val SITE = "stackoverflow"
        private const val FILTER = "withbody"
    }
    
    override suspend fun searchQuestions(query: String, page: Int, pageSize: Int): DataResult<SearchResponseDto> {
        return safeApiCall {
            val response = client.get("/2.3/search/advanced") {
                parameter("page", page)
                parameter("pagesize", pageSize)
                parameter("order", "desc")
                parameter("sort", "activity")
                parameter("title", query)
                parameter("site", SITE)
                parameter("filter", FILTER)
            }
            
            if (response.status.isSuccess()) {
                val body = response.body<SearchResponseDto>()
                if (body.errorId != null) {
                    DataResult.Error.ApiError(body.errorMessage ?: "Unknown API error")
                } else {
                    DataResult.Success(body)
                }
            } else {
                DataResult.Error.HttpError(response.status.value, response.status.description)
            }
        }
    }
    
    override suspend fun getQuestion(questionId: Int): DataResult<SearchResponseDto> {
        return safeApiCall {
            val response = client.get("/2.3/questions/$questionId") {
                parameter("site", SITE)
                parameter("filter", FILTER)
            }
            
            if (response.status.isSuccess()) {
                val body = response.body<SearchResponseDto>()
                if (body.errorId != null) {
                    DataResult.Error.ApiError(body.errorMessage ?: "Unknown API error")
                } else {
                    DataResult.Success(body)
                }
            } else {
                DataResult.Error.HttpError(response.status.value, response.status.description)
            }
        }
    }
    
    override suspend fun getQuestionAnswers(questionId: Int, pageSize: Int): DataResult<AnswersResponseDto> {
        return safeApiCall {
            val response = client.get("/2.3/questions/$questionId/answers") {
                parameter("pagesize", pageSize)
                parameter("order", "desc")
                parameter("sort", "activity")
                parameter("site", SITE)
                parameter("filter", FILTER)
            }
            
            if (response.status.isSuccess()) {
                val body = response.body<AnswersResponseDto>()
                if (body.errorId != null) {
                    DataResult.Error.ApiError(body.errorMessage ?: "Unknown API error")
                } else {
                    DataResult.Success(body)
                }
            } else {
                DataResult.Error.HttpError(response.status.value, response.status.description)
            }
        }
    }
    
    private inline fun <T> safeApiCall(block: () -> DataResult<T>): DataResult<T> {
        return try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            DataResult.Error.NetworkUnavailable
        } catch (e: Exception) {
            DataResult.Error.Unknown(e)
        }
    }
}
