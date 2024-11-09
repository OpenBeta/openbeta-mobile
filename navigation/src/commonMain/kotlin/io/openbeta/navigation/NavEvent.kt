package io.openbeta.navigation

import androidx.navigation.NavOptions

/**
 * Represents navigation events that can be emitted from [Navigator].
 */
sealed class NavEvent {

  /**
   * Navigation event for navigating to a [Screen] with the given [navOptions].
   *
   * @param screen The [Screen] to navigate to.
   * @param navOptions Options to include when navigating to [screen].
   */
  data class Navigate(
    val screen: Screen,
    val navOptions: NavOptions? = null,
  ) : NavEvent()

  /**
   * Navigation event for showing a modal [Dialog] on top of existing content with the given [navOptions].
   *
   * @param dialog The [Dialog] to be shown.
   * @param navOptions Options to include when showing [dialog].
   */
  data class ShowDialog(
    val dialog: Dialog,
    val navOptions: NavOptions? = null,
  ) : NavEvent()

  /**
   * Navigation event for showing a modal [BottomSheet] on top of existing content.
   *
   * @param bottomSheet The [BottomSheet] to be shown.
   */
  data class ShowBottomSheet(
    val bottomSheet: BottomSheet,
  ) : NavEvent()

  /**
   * Navigation event for popping [Screen]s off the back stack. By default this will only pop the last [Screen] off the
   * backstack unless [popUpTo] is specified.
   *
   * @param popUpTo If this is not null, this will pop all [Screen]s off the backstack until it reaches [popUpTo].
   * @param inclusive Whether [popUpTo] should also be popped from the backstack/
   */
  data class PopBackstack(
    val popUpTo: Screen? = null,
    val inclusive: Boolean = false,
  ) : NavEvent()
}
