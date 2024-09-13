package io.openbeta.navigation

import cafe.adriel.voyager.core.screen.Screen
import io.openbeta.navigation.NavEvent.Navigate
import io.openbeta.navigation.NavEvent.PopBackstack
import io.openbeta.util.common.log.log
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Navigation wrapper to allow navigating from outside the composable hierarchy. You can inject this class into
 * ViewModels and navigate without needing a reference to the Voyager Navigator.
 */
class Navigator {
  private val _navEvents = MutableSharedFlow<NavEvent>(extraBufferCapacity = 1)
  val navEvents = _navEvents.asSharedFlow()

  fun navigate(screen: Screen) {
    log.d("Navigating to ${screen.key}")
    _navEvents.tryEmit(Navigate(screen))
  }

  fun popBackStack() {
    log.d("Popping back stack")
    _navEvents.tryEmit(PopBackstack)
  }
}
