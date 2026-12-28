package io.openbeta.features.climb.edit

import io.openbeta.ui.common.uimodel.UiState

internal sealed interface EditClimbUiState : UiState {

  data class Loading(val onCloseClick: () -> Unit) : EditClimbUiState

  data class Loaded(
    val form: ClimbForm,
    val saving: Boolean,
    val showingErrors: Boolean,
    val showingDiscardDialog: Boolean,
    val onAction: (EditClimbUiAction) -> Unit,
  ) : EditClimbUiState
}
