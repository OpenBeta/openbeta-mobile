package io.openbeta.ui.common.uimodel

import androidx.compose.runtime.Composable

/**
 * Produces the [UiState] for a screen.
 */
interface UiModel<T : UiState> {

  /**
   * @return the current [UiState].
   */
  @Composable
  fun produceState(): T
}
