package io.openbeta.notification.snackbar

data class SnackbarEvent(
  val message: String,
  val action: SnackbarAction? = null,
)

data class SnackbarAction(
  val label: String,
  val onActionClick: () -> Unit,
)
