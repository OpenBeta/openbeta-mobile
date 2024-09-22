package io.openbeta.util.common.result

import io.openbeta.util.common.error.Error
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

/**
 * Returns the value if this [Result] is [Result.Success], [defaultValue] otherwise.
 *
 * @param defaultValue the value to return if this [Result] is [Result.Failure]
 * @return current value if this [Result] is [Result.Success], [defaultValue] otherwise.
 */
fun <R, T : R> Result<T>.getOrDefault(defaultValue: R): R = when (this) {
  is Result.Success -> value
  is Result.Failure -> defaultValue
}

/**
 * Returns the value if this [Result] is [Result.Success], null otherwise.
 *
 * @return current value if this [Result] is [Result.Success], null otherwise.
 */
fun <T> Result<T>.getOrNull(): T? = when (this) {
  is Result.Success -> value
  is Result.Failure -> null
}

/**
 * Returns the encapsulated error if this [Result] is [Result.Failure], null otherwise.
 *
 * @return the encapsulated error if this [Result] is [Result.Failure], null otherwise.
 */
fun <T> Result<T>.errorOrNull(): Error? = when (this) {
  is Result.Success -> null
  is Result.Failure -> error
}

/**
 * Maps this [Result] to another [Result] using the given [transform] function.
 *
 * The [transform] function is applied only if this [Result] is [Result.Success].
 *
 * @param transform the transformation function
 * @return the transformed [Result]
 */
inline fun <R, T> Result<T>.map(transform: (value: T) -> R): Result<R> = when (this) {
  is Result.Success -> Result.success(transform(value))
  is Result.Failure -> Result.failure(error)
}

/**
 * Transforms the value contained in this [Result] if it is successful. If the [Result] is a
 * [Result.Failure], it will return the failure as is, preserving the error state.
 *
 * This function is useful for chaining operations that may each result in a failure,
 * allowing you to handle errors in a clean and functional manner.
 *
 * @param transform the transformation function
 * @return the transformed [Result]
 */
inline fun <R, T> Result<T>.flatMap(transform: (value: T) -> Result<R>): Result<R> = when (this) {
  is Result.Success -> transform(value)
  is Result.Failure -> Result.failure(error)
}

/**
 * Performs the given [action] on the encapsulated error if this [Result] is [Result.Failure].
 *
 * This function returns the original [Result] unchanged.
 *
 * @param action the action to perform on the error
 * @return the original [Result]
 */
@OptIn(ExperimentalContracts::class)
inline fun <T> Result<T>.onFailure(action: (error: Error) -> Unit): Result<T> {
  contract { callsInPlace(action, InvocationKind.AT_MOST_ONCE) }

  (this as? Result.Failure)?.let { action(error) }
  return this
}

/**
 * Performs the given [action] on the value if this [Result] is [Result.Success].
 *
 * This function returns the original [Result] unchanged.
 *
 * @param action the action to perform on the value
 * @return the original [Result]
 */
@OptIn(ExperimentalContracts::class)
inline fun <T> Result<T>.onSuccess(action: (value: T) -> Unit): Result<T> {
  contract { callsInPlace(action, InvocationKind.AT_MOST_ONCE) }

  (this as? Result.Success)?.let { action(value) }
  return this
}

/**
 * Recovers from the encapsulated error if this [Result] is [Result.Failure] using the given [transform] function.
 *
 * The [transform] function is applied only if this [Result] is [Result.Failure].
 *
 * @param transform the transformation function
 * @return the transformed [Result]
 */
inline fun <R, T : R> Result<T>.recover(transform: (error: Error) -> Result<R>): Result<R> = when (this) {
  is Result.Success -> Result.success(value)
  is Result.Failure -> transform(error)
}

/**
 * Combines this [Result] with another [result] using the given [transform] function.
 *
 * The [transform] function is applied only if both [Result]s are [Result.Success].
 * If either [Result] is [Result.Failure], returns a [Result.Failure] with the corresponding error.
 *
 * @param result the other [Result] to combine
 * @param transform the transformation function
 * @return the combined [Result]
 */
@Suppress("ReturnCount")
inline fun <T1, T2, R> Result<T1>.combine(
  result: Result<T2>,
  transform: (T1, T2) -> R,
): Result<R> {
  (this as? Result.Failure)?.let { return Result.failure(it.error) }
  (result as? Result.Failure)?.let { return Result.failure(it.error) }

  return Result.success(transform((this as Result.Success).value, (result as Result.Success).value))
}

/**
 * Combines this [Result] with another [result] with no transform and ignores the result.
 *
 * This function is useful for handling the errors from multiple [Result]s when you don't care about
 * the value of the [Result]s
 *
 * @param result the other [Result] to combine
 */
@Suppress("ReturnCount")
fun <T1, T2> Result<T1>.combineIgnoringResult(result: Result<T2>): Result<Unit> {
  (this as? Result.Failure)?.let { return Result.failure(it.error) }
  (result as? Result.Failure)?.let { return Result.failure(it.error) }

  return Result.success(Unit)
}
