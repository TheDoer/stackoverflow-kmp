package com.adonis.stackoverflow.domain.model

data class PaginatedResult<T>(
    val items: List<T>,
    val hasMore: Boolean
)
