package io.openbeta.ui.common.uimodel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.retain.retain
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

/**
 * Collects the [Flow] created by [flow] as [State], keeping the latest value while retained so it is
 * not reset to [initialValue] when re-entering composition. The flow is recreated when any of [keys]
 * change and is only collected while the lifecycle is at least started.
 *
 * @return the latest value emitted by the flow, or [initialValue] before the first emission.
 */
@Composable
inline fun <reified T> collectAsRetainedStateWithLifecycle(
  vararg keys: Any?,
  initialValue: T,
  noinline flow: () -> Flow<T>,
): State<T> {
  val scope = retainCoroutineScope()
  return retain(*keys) {
    flow().stateIn(
      scope = scope,
      started = SharingStarted.WhileSubscribed(),
      initialValue = initialValue,
    )
  }.collectAsStateWithLifecycle()
}
