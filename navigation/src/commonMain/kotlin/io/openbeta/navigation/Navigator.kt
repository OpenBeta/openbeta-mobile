package io.openbeta.navigation

import androidx.navigation3.runtime.NavKey
import io.openbeta.navigation.NavEvent.Navigate
import io.openbeta.navigation.NavEvent.PopBackstack
import io.openbeta.navigation.NavEvent.ShowDialog
import io.openbeta.util.common.log.log
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlin.reflect.KClass

/**
 * Navigation wrapper to allow navigating from outside the composable hierarchy. You can inject this class into
 * ViewModels and navigate without needing a reference to the back stack.
 */
class Navigator {

  private val _navEvents = Channel<NavEvent>(capacity = 1)

  /**
   * Flow of navigation events.
   */
  val navEvents = _navEvents.receiveAsFlow()

  /**
   * Navigates to [screen].
   *
   * @param screen The [NavKey] of the destination to navigate to.
   * @param popUpTo If this is not null, the backstack is popped until it reaches the last destination of this type
   * before navigating to [screen].
   * @param inclusive Whether the [popUpTo] destination should also be popped from the backstack.
   */
  suspend fun navigate(
    screen: NavKey,
    popUpTo: KClass<out NavKey>? = null,
    inclusive: Boolean = false,
  ) {
    log.i { "Navigating to $screen" }

    val navEvent = Navigate(
      screen = screen,
      popUpTo = popUpTo,
      inclusive = inclusive,
    )
    _navEvents.send(navEvent)
  }

  /**
   * Shows a modal [Dialog] on top of existing content.
   *
   * @param dialog The [Dialog] to show.
   */
  suspend fun showDialog(dialog: Dialog) {
    log.i { "Showing $dialog" }

    val navEvent = ShowDialog(dialog)
    _navEvents.send(navEvent)
  }

  /**
   * Shows a modal [BottomSheet] on top of existing content.
   *
   * @param bottomSheet The [BottomSheet] to show.
   */
  suspend fun showBottomSheet(bottomSheet: BottomSheet) {
    log.i { "Showing $bottomSheet" }

    val navEvent = NavEvent.ShowBottomSheet(bottomSheet)
    _navEvents.send(navEvent)
  }

  /**
   * Pops destinations off the backstack. By default, this will only pop the last destination off the backstack unless
   * [popUpTo] is specified.
   *
   * @param popUpTo If this is not null, this will pop destinations off the backstack until it reaches the last
   * destination of this type.
   * @param inclusive Whether the [popUpTo] destination should also be popped from the backstack.
   */
  suspend fun popBackStack(
    popUpTo: KClass<out NavKey>? = null,
    inclusive: Boolean = false,
  ) {
    log.i {
      """
        Popping back stack
        popUpTo: ${popUpTo?.toString() ?: "null"} 
        inclusive: $inclusive
      """.trimIndent()
    }

    val navEvent = PopBackstack(
      popUpTo = popUpTo,
      inclusive = inclusive,
    )
    _navEvents.send(navEvent)
  }
}
