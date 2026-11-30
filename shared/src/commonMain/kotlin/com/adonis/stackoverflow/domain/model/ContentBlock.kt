package com.adonis.stackoverflow.domain.model

sealed interface ContentBlock {
    data class Paragraph(val text: String) : ContentBlock
    data class Code(val code: String) : ContentBlock
}
