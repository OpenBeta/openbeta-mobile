package io.openbeta.features.climb.edit

import io.openbeta.features.common.EditorTab
import io.openbeta.ui.common.uimodel.UiState

internal sealed interface EditClimbDescriptionUiState : UiState {

  data class Loading(val onCloseClick: () -> Unit) : EditClimbDescriptionUiState

  data class Loaded(
    val form: ClimbDescriptionForm,
    val selectedTab: EditorTab,
    val saving: Boolean,
    val showingDiscardDialog: Boolean,
    val onAction: (EditClimbDescriptionUiAction) -> Unit,
  ) : EditClimbDescriptionUiState
}
