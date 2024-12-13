package io.openbeta.navigation

import androidx.navigation.NavOptions
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.navOptions
import io.openbeta.navigation.NavEvent.Navigate
import io.openbeta.navigation.NavEvent.PopBackstack
import io.openbeta.navigation.NavEvent.SetSavedStateValue
import io.openbeta.navigation.NavEvent.ShowDialog
import io.openbeta.util.common.log.log
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Navigation wrapper to allow navigating from outside the composable hierarchy. You can inject this class into
 * ViewModels and navigate without needing a reference to the the Compose NavController.
 */
class Navigator {

  private val _navEvents = MutableSharedFlow<NavEvent>()
  val navEvents = _navEvents.asSharedFlow()

  /**
   * Navigates to [Screen] with the given [navOptions].
   *
   * @param screen The [Screen] to navigate to.
   * @param builder [NavOptionsBuilder] dsl to include [NavOptions] when navigating to [screen].
   */
  suspend fun navigate(
    screen: Screen,
    builder: NavOptionsBuilder.() -> Unit = { },
  ) {
    log.i { "Navigating to $screen" }

    val navEvent = Navigate(
      screen = screen,
      navOptions = navOptions(builder),
    )
    _navEvents.emit(navEvent)
  }

  /**
   * Shows a modal [Dialog] on top of existing content.
   *
   * @param dialog The [Dialog] to show.
   */
  suspend fun showDialog(dialog: Dialog) {
    log.i { "Showing $dialog" }

    val navEvent = ShowDialog(dialog)
    _navEvents.emit(navEvent)
  }

  /**
   * Shows a modal [BottomSheet] on top of existing content.
   *
   * @param bottomSheet The [BottomSheet] to show.
   */
  suspend fun showBottomSheet(bottomSheet: BottomSheet) {
    log.i { "Showing $bottomSheet" }

    val navEvent = NavEvent.ShowBottomSheet(bottomSheet)
    _navEvents.emit(navEvent)
  }

  /**
   * Pops [Screen]s off the backstack. By default this will only pop the last [Screen] off the backstack unless
   * [popUpTo] is specified.
   *
   * @param popUpTo If this is not null, this will pop all [Screen]s off the backstack until it reaches [popUpTo].
   * @param inclusive Whether [popUpTo] should also be popped from the backstack.
   */
  suspend fun popBackStack(
    popUpTo: Screen? = null,
    inclusive: Boolean = false,
  ) {
    log.i { "Popping back stack" }

    val navEvent = PopBackstack(
      popUpTo = popUpTo,
      inclusive = inclusive,
    )
    _navEvents.emit(navEvent)
  }

  /**
   * Set a value in the [androidx.lifecycle.SavedStateHandle] of the current backstack entry. This can be used for
   * returning a result after navigating back.
   *
   * @param key a key used to associate with the given value.
   * @param value object of any type that can be accepted by Bundle.
   */
  suspend fun <T> setSavedStateValue(
    key: String,
    value: T?,
  ) {
    log.i { "Setting SavedStateHandle field $key to $value" }
    val navEvent = SetSavedStateValue(
      key = key,
      value = value,
    )
    _navEvents.emit(navEvent)
  }
}
