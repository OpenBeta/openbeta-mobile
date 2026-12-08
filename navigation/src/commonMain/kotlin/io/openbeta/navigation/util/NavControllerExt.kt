package io.openbeta.navigation.util

import androidx.navigation.NavController
import androidx.navigation.NavOptions
import io.openbeta.navigation.Dialog
import io.openbeta.navigation.Screen

fun NavController.navigate(
  screen: Screen,
  navOptions: NavOptions? = null,
): Unit = navigate(
  route = screen,
  navOptions = navOptions,
)

fun NavController.showDialog(dialog: Dialog): Unit = navigate(route = dialog)
