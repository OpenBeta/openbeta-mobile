@file:Suppress("detekt:OutdatedDocumentation")

package io.openbeta.util.common.result

import io.openbeta.util.common.error.Error

/**
 * Represents the result of an operation. The operation can either be a [Success] with a value of type [T], or a
 * [Failure] with an [Error].
 */
sealed interface Result<T> {

  /**
   * Returns `true` if this [Result] is a [Success], `false` otherwise.
   */
  val isSuccess: Boolean
    get() = this !is Failure

  /**
   * Returns `true` if this [Result] is a [Failure], `false` otherwise.
   */
  val isFailure: Boolean
    get() = this is Failure

  /**
   * Represents a successful operation.
   *
   * @param value the value returned by the successful operation
   */
  data class Success<T>(val value: T) : Result<T>

  /**
   * Represents a failed operation.
   *
   * @param error the error that occurred during the operation
   */
  data class Failure<T>(val error: Error) : Result<T>

  companion object {
    /**
     * Creates a [Result.Success] with the given [value].
     *
     * @param value the value to wrap in a [Result.Success]
     * @return a [Result.Success] with the given [value]
     */
    fun <T> success(value: T) = Success(value)

    /**
     * Creates a [Result.Failure] with the given [error].
     *
     * @param error the error to wrap in a [Result.Failure]
     * @return a [Result.Failure] with the given [error]
     */
    fun <T> failure(error: Error) = Failure<T>(error)
  }
}
