package io.openbeta.ui.common.uimodel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.retain.RetainObserver
import androidx.compose.runtime.retain.retain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * Retains a [CoroutineScope] that is cancelled once it is no longer retained.
 *
 * @return the retained [CoroutineScope].
 */
@Composable
fun retainCoroutineScope(): CoroutineScope = retain { RetainedCoroutineScope() }.scope

private class RetainedCoroutineScope : RetainObserver {

  val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  override fun onRetained() = Unit

  override fun onEnteredComposition() = Unit

  override fun onExitedComposition() = Unit

  override fun onRetired() = scope.cancel()

  override fun onUnused() = scope.cancel()
}
