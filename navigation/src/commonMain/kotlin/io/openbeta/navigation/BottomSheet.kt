package io.openbeta.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey

/**
 * A bottom sheet destination that can be navigated to.
 */
interface BottomSheet : NavKey {

  /**
   * Content of the bottom sheet.
   */
  @Composable
  fun Content()
}
