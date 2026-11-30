package com.adonis.stackoverflow.testutil

import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.Owner
import com.adonis.stackoverflow.domain.model.Question

object TestData {
    
    fun createOwner(
        userId: Int? = 1,
        displayName: String = "Test User",
        reputation: Int? = 1000,
        profileImageUrl: String? = "https://example.com/avatar.png"
    ) = Owner(
        userId = userId,
        displayName = displayName,
        reputation = reputation,
        profileImageUrl = profileImageUrl
    )
    
    fun createQuestion(
        id: Int = 1,
        title: String = "Test Question",
        bodyHtml: String = "<p>Test body</p>",
        bodyPreview: String = "Test body preview",
        tags: List<String> = listOf("kotlin", "android"),
        voteCount: Int = 10,
        answerCount: Int = 5,
        viewCount: Int = 100,
        hasAcceptedAnswer: Boolean = false,
        acceptedAnswerId: Int? = null,
        askedTimestamp: Long = 1700000000L,
        lastActiveTimestamp: Long = 1700000000L,
        author: Owner = createOwner()
    ) = Question(
        id = id,
        title = title,
        bodyHtml = bodyHtml,
        bodyPreview = bodyPreview,
        tags = tags,
        voteCount = voteCount,
        answerCount = answerCount,
        viewCount = viewCount,
        hasAcceptedAnswer = hasAcceptedAnswer,
        acceptedAnswerId = acceptedAnswerId,
        askedTimestamp = askedTimestamp,
        lastActiveTimestamp = lastActiveTimestamp,
        author = author
    )
    
    fun createAnswer(
        id: Int = 1,
        questionId: Int = 1,
        bodyHtml: String = "<p>Test answer</p>",
        voteCount: Int = 5,
        isAccepted: Boolean = false,
        createdTimestamp: Long = 1700000000L,
        author: Owner = createOwner()
    ) = Answer(
        id = id,
        questionId = questionId,
        bodyHtml = bodyHtml,
        voteCount = voteCount,
        isAccepted = isAccepted,
        createdTimestamp = createdTimestamp,
        author = author
    )
    
    fun createQuestionList(count: Int = 5): List<Question> {
        return (1..count).map { index ->
            createQuestion(
                id = index,
                title = "Question $index",
                voteCount = index * 10
            )
        }
    }
    
    fun createAnswerList(count: Int = 3, hasAccepted: Boolean = true): List<Answer> {
        return (1..count).map { index ->
            createAnswer(
                id = index,
                bodyHtml = "<p>Answer $index</p>",
                voteCount = (count - index) * 5,
                isAccepted = hasAccepted && index == 1
            )
        }
    }
}
