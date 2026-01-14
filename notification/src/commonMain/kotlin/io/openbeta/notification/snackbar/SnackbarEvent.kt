package io.openbeta.notification.snackbar

/**
 * Represents a snackbar notification event.
 *
 * @property message The text message to display in the snackbar.
 * @property action Optional action button configuration for the snackbar.
 */
data class SnackbarEvent(
  val message: String,
  val action: SnackbarAction? = null,
)

/**
 * Represents an action button in a snackbar.
 *
 * @property label The text to display on the action button (e.g., "Undo", "Retry").
 * @property onActionClick Callback to invoke when the action button is clicked.
 */
data class SnackbarAction(
  val label: String,
  val onActionClick: () -> Unit,
)
