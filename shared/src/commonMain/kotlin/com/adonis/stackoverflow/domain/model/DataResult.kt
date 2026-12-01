package com.adonis.stackoverflow.domain.model

sealed interface DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>

    sealed interface Error : DataResult<Nothing> {
        data object NetworkUnavailable : Error
        data class HttpError(val code: Int, val message: String) : Error
        data class ApiError(val message: String) : Error
        data class Unknown(val throwable: Throwable) : Error
    }
}

val DataResult.Error.isNetworkError: Boolean
    get() = this is DataResult.Error.NetworkUnavailable

val DataResult.Error.displayMessage: String
    get() = when (this) {
        is DataResult.Error.NetworkUnavailable -> "No internet connection"
        is DataResult.Error.HttpError -> "Server error ($code)"
        is DataResult.Error.ApiError -> message
        is DataResult.Error.Unknown -> throwable.message ?: "Something went wrong"
    }

inline fun <T, R> DataResult<T>.map(transform: (T) -> R): DataResult<R> = when (this) {
    is DataResult.Success -> DataResult.Success(transform(data))
    is DataResult.Error -> this
}

fun <T> DataResult<T>.getOrNull(): T? = when (this) {
    is DataResult.Success -> data
    is DataResult.Error -> null
}

inline fun <T> DataResult<T>.getOrElse(fallback: (DataResult.Error) -> T): T = when (this) {
    is DataResult.Success -> data
    is DataResult.Error -> fallback(this)
}
