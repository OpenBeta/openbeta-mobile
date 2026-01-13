package io.openbeta.ui.common.snackbar

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.jetbrains.compose.resources.StringResource

class SnackbarManager {

  private val _snackbarEvents = MutableSharedFlow<SnackbarEvent>()
  val snackbarEvents = _snackbarEvents.asSharedFlow()

  suspend fun showSnackbar(
    stringResource: StringResource,
    action: SnackbarAction? = null,
  ) {
    val event = SnackbarEvent(
      stringResource = stringResource,
      action = action,
    )
    _snackbarEvents.emit(event)
  }
}
