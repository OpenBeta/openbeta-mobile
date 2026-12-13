package io.openbeta.navigation.util

import androidx.navigation.NavController
import androidx.navigation.NavOptions
import io.openbeta.navigation.Dialog
import io.openbeta.navigation.Screen

/**
 * Navigates to [screen] with the given [navOptions].
 */
fun NavController.navigate(
  screen: Screen,
  navOptions: NavOptions? = null,
): Unit = navigate(
  route = screen,
  navOptions = navOptions,
)

/**
 * Shows [dialog].
 */
fun NavController.showDialog(dialog: Dialog): Unit = navigate(route = dialog)
