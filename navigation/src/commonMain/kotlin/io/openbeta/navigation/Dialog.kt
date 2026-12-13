package io.openbeta.navigation

import androidx.compose.runtime.Composable

/**
 * A dialog destination that can be navigated to.
 */
interface Dialog {

  /**
   * Content of the dialog.
   */
  @Composable
  fun Content()
}
