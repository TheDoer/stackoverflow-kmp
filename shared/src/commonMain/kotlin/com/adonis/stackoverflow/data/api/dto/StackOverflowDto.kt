package com.adonis.stackoverflow.data.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearchResponseDto(
    val items: List<QuestionDto> = emptyList(),
    @SerialName("has_more") val hasMore: Boolean = false,
    @SerialName("quota_max") val quotaMax: Int = 0,
    @SerialName("quota_remaining") val quotaRemaining: Int = 0,
    @SerialName("backoff") val backoff: Int? = null,
    @SerialName("error_id") val errorId: Int? = null,
    @SerialName("error_name") val errorName: String? = null,
    @SerialName("error_message") val errorMessage: String? = null
)

@Serializable
data class AnswersResponseDto(
    val items: List<AnswerDto> = emptyList(),
    @SerialName("has_more") val hasMore: Boolean = false,
    @SerialName("quota_max") val quotaMax: Int = 0,
    @SerialName("quota_remaining") val quotaRemaining: Int = 0,
    @SerialName("backoff") val backoff: Int? = null,
    @SerialName("error_id") val errorId: Int? = null,
    @SerialName("error_name") val errorName: String? = null,
    @SerialName("error_message") val errorMessage: String? = null
)

@Serializable
data class QuestionDto(
    @SerialName("question_id") val questionId: Int,
    val title: String,
    val body: String? = null,
    @SerialName("answer_count") val answerCount: Int = 0,
    val score: Int = 0,
    @SerialName("view_count") val viewCount: Int = 0,
    @SerialName("is_answered") val isAnswered: Boolean = false,
    @SerialName("accepted_answer_id") val acceptedAnswerId: Int? = null,
    val tags: List<String> = emptyList(),
    val owner: OwnerDto? = null,
    @SerialName("creation_date") val creationDate: Long = 0,
    @SerialName("last_activity_date") val lastActivityDate: Long = 0
)

@Serializable
data class AnswerDto(
    @SerialName("answer_id") val answerId: Int,
    @SerialName("question_id") val questionId: Int,
    val body: String? = null,
    val score: Int = 0,
    @SerialName("is_accepted") val isAccepted: Boolean = false,
    val owner: OwnerDto? = null,
    @SerialName("creation_date") val creationDate: Long = 0,
    @SerialName("last_activity_date") val lastActivityDate: Long = 0
)

@Serializable
data class OwnerDto(
    @SerialName("user_id") val userId: Int? = null,
    @SerialName("display_name") val displayName: String = "Unknown",
    @SerialName("profile_image") val profileImage: String? = null,
    val reputation: Int? = null,
    @SerialName("user_type") val userType: String? = null
)
