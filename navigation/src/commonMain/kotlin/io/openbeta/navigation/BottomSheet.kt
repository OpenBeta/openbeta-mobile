package io.openbeta.navigation

import androidx.compose.runtime.Composable

/**
 * A bottom sheet destination that can be navigated to.
 */
interface BottomSheet {

  /**
   * Content of the bottom sheet.
   */
  @Composable
  fun Content()
}
