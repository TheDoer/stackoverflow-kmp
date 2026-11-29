package com.adonis.stackoverflow.data.mapper

import com.adonis.stackoverflow.data.api.dto.AnswerDto
import com.adonis.stackoverflow.data.api.dto.OwnerDto
import com.adonis.stackoverflow.data.api.dto.QuestionDto
import com.adonis.stackoverflow.domain.model.Answer
import com.adonis.stackoverflow.domain.model.Owner
import com.adonis.stackoverflow.domain.model.Question
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

fun QuestionDto.toDomain(): Question {
    return Question(
        id = questionId,
        title = decodeHtmlEntities(title),
        bodyHtml = body ?: "",
        bodyPreview = createBodyPreview(body),
        answerCount = answerCount,
        voteCount = score,
        viewCount = viewCount,
        hasAcceptedAnswer = acceptedAnswerId != null,
        acceptedAnswerId = acceptedAnswerId,
        tags = tags,
        author = owner?.toDomain() ?: Owner(null, "Unknown", null, null),
        askedDate = formatDate(creationDate),
        lastActiveDate = formatDate(lastActivityDate),
        askedTimestamp = creationDate,
        lastActiveTimestamp = lastActivityDate
    )
}

fun AnswerDto.toDomain(): Answer {
    return Answer(
        id = answerId,
        questionId = questionId,
        bodyHtml = body ?: "",
        voteCount = score,
        isAccepted = isAccepted,
        author = owner?.toDomain() ?: Owner(null, "Unknown", null, null),
        createdDate = formatDate(creationDate),
        createdTimestamp = creationDate
    )
}

fun OwnerDto.toDomain(): Owner {
    return Owner(
        userId = userId,
        displayName = displayName,
        profileImageUrl = profileImage,
        reputation = reputation
    )
}

/**
 * Creates a text preview by stripping HTML tags and decoding entities.
 * Truncates to approximately 150 characters at word boundary.
 */
private fun createBodyPreview(html: String?): String {
    if (html.isNullOrBlank()) return ""
    
    val stripped = html
        .replace(Regex("<[^>]*>"), " ")  // Remove HTML tags
        .replace(Regex("\\s+"), " ")     // Normalize whitespace
        .trim()
    
    val decoded = decodeHtmlEntities(stripped)
    
    return if (decoded.length <= 150) {
        decoded
    } else {
        val truncated = decoded.take(150)
        val lastSpace = truncated.lastIndexOf(' ')
        if (lastSpace > 100) {
            truncated.substring(0, lastSpace) + "..."
        } else {
            truncated + "..."
        }
    }
}

/**
 * Decodes common HTML entities found in Stack Overflow responses.
 */
private fun decodeHtmlEntities(text: String): String {
    return text
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&#x27;", "'")
        .replace("&nbsp;", " ")
        .replace("&#xA;", "\n")
        .replace("&#10;", "\n")
}

/**
 * Formats Unix timestamp (seconds) to readable date string.
 * Stack Overflow API returns timestamps in seconds, not milliseconds.
 */
private fun formatDate(timestampSeconds: Long): String {
    if (timestampSeconds == 0L) return ""
    
    return try {
        val instant = Instant.fromEpochSeconds(timestampSeconds)
        val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        
        val month = localDateTime.month.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
        val day = localDateTime.dayOfMonth
        val year = localDateTime.year.toString().takeLast(2)
        
        "$month $day '$year"
    } catch (e: Exception) {
        ""
    }
}
