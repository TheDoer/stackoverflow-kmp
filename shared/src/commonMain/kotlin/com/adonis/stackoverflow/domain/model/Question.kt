package com.adonis.stackoverflow.domain.model

data class Question(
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
    val author: Owner,
    val askedDate: String,
    val lastActiveDate: String,
    val askedTimestamp: Long,
    val lastActiveTimestamp: Long
)

data class Answer(
    val id: Int,
    val questionId: Int,
    val bodyHtml: String,
    val voteCount: Int,
    val isAccepted: Boolean,
    val author: Owner,
    val createdDate: String,
    val createdTimestamp: Long
)

data class Owner(
    val userId: Int?,
    val displayName: String,
    val profileImageUrl: String?,
    val reputation: Int?
)
