package io.openbeta.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Wraps [block] so it is only invoked while the current lifecycle is resumed. Like
 * [androidx.lifecycle.compose.dropUnlessResumed], but for lambdas with an argument.
 *
 * @param block The lambda to invoke.
 * @return a lambda that drops invocations unless the current lifecycle is resumed.
 */
@Composable
fun <T> dropUnlessResumed(block: (T) -> Unit): (T) -> Unit {
  val lifecycle = LocalLifecycleOwner.current.lifecycle

  return { value ->
    if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) block(value)
  }
}
