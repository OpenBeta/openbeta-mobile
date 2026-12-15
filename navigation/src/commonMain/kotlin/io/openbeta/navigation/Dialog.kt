package io.openbeta.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey

/**
 * A dialog destination that can be navigated to.
 */
interface Dialog : NavKey {

  /**
   * Content of the dialog.
   */
  @Composable
  fun Content()
}
