package io.openbeta.notification.snackbar

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Manages application-wide snackbar messages.
 *
 * Example usage:
 * ```kotlin
 * // Simple message snackbar
 * snackbarManager.showSnackbar("Item saved successfully")
 *
 * // Snackbar with action button
 * snackbarManager.showSnackbar(
 *   message = getString(Res.string.item_deleted),
 *   action = SnackbarAction(
 *     label = getString(Res.string.undo),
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
    message: String,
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
