package io.openbeta.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retainRetainedValuesStoreRegistry
import androidx.navigation3.runtime.NavEntryDecorator

/**
 * Creates a [NavEntryDecorator] that gives each entry its own retained values store, so values retained by an entry
 * survive while it is not displayed and are retired once it is popped off the back stack.
 *
 * @return the [NavEntryDecorator].
 */
@Composable
fun <T : Any> rememberRetainedNavEntryDecorator(): NavEntryDecorator<T> {
  val registry = retainRetainedValuesStoreRegistry()
  return remember(registry) {
    NavEntryDecorator(
      onPop = registry::clearChild,
      decorate = { entry ->
        registry.LocalRetainedValuesStoreProvider(entry.contentKey) {
          entry.Content()
        }
      },
    )
  }
}
