package com.studyforge.app.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** A finite, cancellation-safe result for asynchronous screen data loads. */
object BoundedLoad {
    sealed interface Result<out T> {
        data class Success<T>(val value: T) : Result<T>
        data class Failure(val message: String) : Result<Nothing>
    }

    suspend fun <T : Any> run(
        timeoutMillis: Long,
        timeoutMessage: String,
        block: suspend () -> T
    ): Result<T> {
        require(timeoutMillis > 0L) { "timeoutMillis must be positive." }
        return try {
            // Compose instrumentation can run its caller on a frame/test dispatcher.
            // Keep both the timeout timer and the payload read on IO's real-time
            // dispatcher so a UI test clock cannot advance the deadline prematurely.
            val value = withContext(Dispatchers.IO) {
                withTimeoutOrNull(timeoutMillis) { block() }
            }
            if (value == null) Result.Failure(timeoutMessage) else Result.Success(value)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Result.Failure(error.message?.takeIf { it.isNotBlank() } ?: "Unable to load data.")
        }
    }
}
