package io.openbeta.navigation

import androidx.compose.runtime.Composable

/**
 * A full screen destination that can be navigated to.
 */
interface Screen {

  /**
   * Content of the screen.
   */
  @Composable
  fun Content()
}
