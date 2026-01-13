package io.openbeta.ui.common.snackbar

import org.jetbrains.compose.resources.StringResource

data class SnackbarEvent(
  val stringResource: StringResource,
  val action: SnackbarAction? = null,
)

data class SnackbarAction(
  val label: StringResource,
  val onActionClick: () -> Unit,
)
