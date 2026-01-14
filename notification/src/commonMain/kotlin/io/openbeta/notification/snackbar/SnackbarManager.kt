package io.openbeta.notification.snackbar

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class SnackbarManager {

  private val _snackbarEvents = MutableSharedFlow<SnackbarEvent>()
  val snackbarEvents = _snackbarEvents.asSharedFlow()

  suspend fun showSnackbar(
    message: String,
    action: SnackbarAction? = null,
  ) {
    _snackbarEvents.emit(SnackbarEvent(message, action))
  }
}
