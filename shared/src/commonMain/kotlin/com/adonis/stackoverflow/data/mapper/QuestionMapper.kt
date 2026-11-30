package com.adonis.stackoverflow.data.mapper

import com.adonis.stackoverflow.data.api.dto.AnswerDto
import com.adonis.stackoverflow.data.api.dto.OwnerDto
import com.adonis.stackoverflow.data.api.dto.QuestionDto
import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.Owner
import com.adonis.stackoverflow.domain.model.Question
import com.adonis.stackoverflow.domain.parser.HtmlParser

fun QuestionDto.toDomain(): Question {
    return Question(
        id = questionId,
        title = HtmlParser.decodeEntities(title),
        body = HtmlParser.parse(body),
        bodyPreview = createBodyPreview(body),
        answerCount = answerCount,
        voteCount = score,
        viewCount = viewCount,
        hasAcceptedAnswer = acceptedAnswerId != null,
        acceptedAnswerId = acceptedAnswerId,
        tags = tags,
        author = owner?.toDomain() ?: Owner(null, "Unknown", null, null),
        askedTimestamp = creationDate,
        lastActiveTimestamp = lastActivityDate
    )
}

fun AnswerDto.toDomain(): Answer {
    return Answer(
        id = answerId,
        questionId = questionId,
        body = HtmlParser.parse(body),
        voteCount = score,
        isAccepted = isAccepted,
        author = owner?.toDomain() ?: Owner(null, "Unknown", null, null),
        createdTimestamp = creationDate,
        lastActivityTimestamp = lastActivityDate
    )
}

fun OwnerDto.toDomain(): Owner {
    return Owner(
        userId = userId,
        displayName = HtmlParser.decodeEntities(displayName),
        profileImageUrl = profileImage,
        reputation = reputation
    )
}

private fun createBodyPreview(html: String?): String {
    if (html.isNullOrBlank()) return ""

    val blocks = HtmlParser.parse(html)
    val plainText = HtmlParser.toPlainText(blocks)

    return if (plainText.length <= 150) {
        plainText
    } else {
        val truncated = plainText.take(150)
        val lastSpace = truncated.lastIndexOf(' ')
        if (lastSpace > 100) {
            truncated.substring(0, lastSpace) + "..."
        } else {
            truncated + "..."
        }
    }
}
