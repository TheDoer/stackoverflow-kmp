package com.adonis.stackoverflow.presentation.common

import com.adonis.stackoverflow.domain.model.DataResult

sealed class UiState<out T> {
    data object Default : UiState<Nothing>()
    data object Loading : UiState<Nothing>()
    data class Success<out T>(val data: T) : UiState<T>()
    data class Error(val error: DataResult.Error) : UiState<Nothing>()
}
