package io.openbeta.features.testfixtures

import androidx.compose.runtime.withCompositionLocal
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.cash.molecule.RecompositionMode
import app.cash.molecule.moleculeFlow
import app.cash.turbine.ReceiveTurbine
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.UiState
import kotlinx.coroutines.flow.Flow

/**
 * Runs [UiModel.produceState] in a resumed lifecycle.
 *
 * @return a [Flow] of every [UiState] produced.
 */
fun <T : UiState> UiModel<T>.uiStates(): Flow<T> {
  val lifecycleOwner = ResumedLifecycleOwner()
  return moleculeFlow(RecompositionMode.Immediate) {
    withCompositionLocal(LocalLifecycleOwner provides lifecycleOwner) {
      produceState()
    }
  }
}

/**
 * Skips states until one matches [predicate].
 *
 * @return the matching state.
 */
suspend fun <T : UiState> ReceiveTurbine<T>.awaitState(predicate: (T) -> Boolean): T {
  var uiState = awaitItem()
  while (!predicate(uiState)) {
    uiState = awaitItem()
  }
  return uiState
}

private class ResumedLifecycleOwner : LifecycleOwner {

  override val lifecycle = LifecycleRegistry.createUnsafe(this).apply {
    currentState = Lifecycle.State.RESUMED
  }
}
