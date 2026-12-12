package io.openbeta.util.common.result

import com.github.michaelbull.result.Result
import io.openbeta.util.common.error.Error

/**
 * Either a successful value of type [T] or an [Error]. Shorthand for a [Result] whose failure type is the app's
 * [Error] hierarchy.
 */
typealias ErrorOr<T> = Result<T, Error>
