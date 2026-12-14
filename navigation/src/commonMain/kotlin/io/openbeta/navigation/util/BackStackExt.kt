package io.openbeta.navigation.util

import androidx.navigation3.runtime.NavKey
import io.openbeta.navigation.NavEvent
import kotlin.reflect.KClass

/**
 * Applies [event] to this back stack.
 */
fun MutableList<NavKey>.navigate(event: NavEvent) {
  when (event) {
    is NavEvent.Navigate -> {
      event.popUpTo?.let { popUpTo(destination = it, inclusive = event.inclusive) }
      add(event.screen)
    }

    is NavEvent.ShowDialog -> add(event.dialog)
    is NavEvent.ShowBottomSheet -> add(event.bottomSheet)
    is NavEvent.PopBackstack -> {
      val popUpTo = event.popUpTo
      if (popUpTo != null) popUpTo(destination = popUpTo, inclusive = event.inclusive) else pop()
    }
  }
}

private fun MutableList<NavKey>.pop() {
  if (size > 1) removeAt(lastIndex)
}

private fun MutableList<NavKey>.popUpTo(
  destination: KClass<out NavKey>,
  inclusive: Boolean,
) {
  val index = indexOfLast { destination.isInstance(it) }
  if (index == -1) return

  val firstPoppedIndex = if (inclusive) index else index + 1
  repeat(size - firstPoppedIndex) { removeAt(lastIndex) }
}
