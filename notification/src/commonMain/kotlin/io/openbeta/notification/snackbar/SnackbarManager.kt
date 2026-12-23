package io.openbeta.notification.snackbar

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.jetbrains.compose.resources.StringResource

/**
 * Manages application-wide snackbar messages.
 *
 * Example usage:
 * ```kotlin
 * // Simple message snackbar
 * snackbarManager.showSnackbar(Res.string.item_saved)
 *
 * // Snackbar with action button
 * snackbarManager.showSnackbar(
 *   message = Res.string.item_deleted,
 *   action = SnackbarAction(
 *     label = Res.string.undo,
 *     onActionClick = { undoDelete() }
 *   )
 * )
 * ```
 */
class SnackbarManager {

  private val _snackbarEvents = MutableSharedFlow<SnackbarEvent>()

  /**
   * Flow of snackbar events.
   */
  val snackbarEvents = _snackbarEvents.asSharedFlow()

  /**
   * Shows a snackbar with the specified [message] and optional [action].
   *
   * @param message The text message to display in the snackbar.
   * @param action Optional action button to show in the snackbar (e.g., "Undo").
   */
  suspend fun showSnackbar(
    message: StringResource,
    action: SnackbarAction? = null,
  ) {
    _snackbarEvents.emit(
      SnackbarEvent(
        message = message,
        action = action,
      ),
    )
  }
}
