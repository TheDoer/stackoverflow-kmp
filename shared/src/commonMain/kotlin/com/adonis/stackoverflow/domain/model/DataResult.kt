package com.adonis.stackoverflow.domain.model

/**
 * Sealed interface representing the result of a data operation.
 * 
 * Decision: Custom sealed class over Kotlin's built-in Result<T>.
 * Rationale: Built-in Result only captures Throwable, losing type information.
 * For UI that needs specific error dialogs (no network vs server error), 
 * typed errors enable exhaustive handling at compile time.
 */
sealed interface DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>
    
    sealed interface Error : DataResult<Nothing> {
        data object NetworkUnavailable : Error
        data class HttpError(val code: Int, val message: String) : Error
        data class ApiError(val message: String) : Error
        data class Unknown(val throwable: Throwable) : Error
    }
}

/**
 * Maps the success value of a DataResult to a new type.
 */
inline fun <T, R> DataResult<T>.map(transform: (T) -> R): DataResult<R> = when (this) {
    is DataResult.Success -> DataResult.Success(transform(data))
    is DataResult.Error -> this
}

/**
 * Returns the success value or null if this is an error.
 */
fun <T> DataResult<T>.getOrNull(): T? = when (this) {
    is DataResult.Success -> data
    is DataResult.Error -> null
}

/**
 * Returns the success value or the result of the fallback function.
 */
inline fun <T> DataResult<T>.getOrElse(fallback: (DataResult.Error) -> T): T = when (this) {
    is DataResult.Success -> data
    is DataResult.Error -> fallback(this)
}
