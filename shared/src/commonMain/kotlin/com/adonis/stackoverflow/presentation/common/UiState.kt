package com.adonis.stackoverflow.presentation.common

import com.adonis.stackoverflow.domain.model.DataResult

sealed class UiState<out T> {
    data object Default : UiState<Nothing>()
    data object Loading : UiState<Nothing>()
    data class Success<out T>(val data: T) : UiState<T>()
    data class Error(val error: DataResult.Error) : UiState<Nothing>()
}

val UiState.Error.isNetworkError: Boolean
    get() = error is DataResult.Error.NetworkUnavailable

val UiState.Error.displayMessage: String
    get() = when (val e = error) {
        is DataResult.Error.NetworkUnavailable -> "No internet connection"
        is DataResult.Error.HttpError -> "Server error (${e.code})"
        is DataResult.Error.ApiError -> e.message
        is DataResult.Error.Unknown -> e.throwable.message ?: "Something went wrong"
    }
