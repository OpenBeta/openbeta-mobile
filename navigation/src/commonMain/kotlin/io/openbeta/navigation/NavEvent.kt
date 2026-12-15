package io.openbeta.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.reflect.KClass

/**
 * Represents navigation events that can be emitted from [Navigator].
 */
sealed interface NavEvent {

  /**
   * Navigation event for navigating to a destination.
   *
   * @param screen The [NavKey] of the destination to navigate to.
   * @param popUpTo If this is not null, the backstack is popped until it reaches the last destination of this type
   * before navigating to [screen].
   * @param inclusive Whether the [popUpTo] destination should also be popped from the backstack.
   */
  data class Navigate(
    val screen: NavKey,
    val popUpTo: KClass<out NavKey>? = null,
    val inclusive: Boolean = false,
  ) : NavEvent

  /**
   * Navigation event for showing a modal [Dialog] on top of existing content.
   *
   * @param dialog The [Dialog] to be shown.
   */
  data class ShowDialog(val dialog: Dialog) : NavEvent

  /**
   * Navigation event for showing a modal [BottomSheet] on top of existing content.
   *
   * @param bottomSheet The [BottomSheet] to be shown.
   */
  data class ShowBottomSheet(
    val bottomSheet: BottomSheet,
  ) : NavEvent

  /**
   * Navigation event for popping destinations off the backstack. By default, this will only pop the last destination
   * off the backstack unless [popUpTo] is specified.
   *
   * @param popUpTo If this is not null, this will pop destinations off the backstack until it reaches the last
   * destination of this type.
   * @param inclusive Whether the [popUpTo] destination should also be popped from the backstack.
   */
  data class PopBackstack(
    val popUpTo: KClass<out NavKey>? = null,
    val inclusive: Boolean = false,
  ) : NavEvent
}
