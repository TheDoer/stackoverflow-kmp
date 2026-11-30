package com.adonis.stackoverflow.domain.model

data class Question(
    val id: Int,
    val title: String,
    val body: List<ContentBlock>,
    val bodyPreview: String,
    val answerCount: Int,
    val voteCount: Int,
    val viewCount: Int,
    val hasAcceptedAnswer: Boolean,
    val acceptedAnswerId: Int?,
    val tags: List<String>,
    val author: Owner,
    val askedTimestamp: Long,
    val lastActiveTimestamp: Long
)

data class Answer(
    val id: Int,
    val questionId: Int,
    val body: List<ContentBlock>,
    val voteCount: Int,
    val isAccepted: Boolean,
    val author: Owner,
    val createdTimestamp: Long,
    val lastActivityTimestamp: Long
)

data class Owner(
    val userId: Int?,
    val displayName: String,
    val profileImageUrl: String?,
    val reputation: Int?
)
