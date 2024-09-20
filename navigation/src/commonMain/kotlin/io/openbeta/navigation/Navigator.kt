package io.openbeta.navigation

import io.openbeta.navigation.NavEvent.Navigate
import io.openbeta.navigation.NavEvent.PopBackstack
import io.openbeta.navigation.NavEvent.ShowDialog
import io.openbeta.util.common.log.log
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Navigation wrapper to allow navigating from outside the composable hierarchy. You can inject this class into
 * ViewModels and navigate without needing a reference to the the Compose NavController.
 */
class Navigator {
  private val _navEvents = MutableSharedFlow<NavEvent>(extraBufferCapacity = 1)
  val navEvents = _navEvents.asSharedFlow()

  fun navigate(screen: Screen) {
    log.d("Navigating to $screen")
    _navEvents.tryEmit(Navigate(screen))
  }

  fun navigate(dialog: Dialog) {
    log.d("Navigating to $dialog")
    _navEvents.tryEmit(ShowDialog(dialog))
  }

  fun popBackStack() {
    log.d("Popping back stack")
    _navEvents.tryEmit(PopBackstack)
  }
}
