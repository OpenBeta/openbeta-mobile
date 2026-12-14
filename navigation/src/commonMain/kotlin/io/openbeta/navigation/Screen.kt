package io.openbeta.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey

/**
 * A full screen destination that can be navigated to.
 */
interface Screen : NavKey {

  /**
   * Content of the screen.
   */
  @Composable
  fun Content()
}
