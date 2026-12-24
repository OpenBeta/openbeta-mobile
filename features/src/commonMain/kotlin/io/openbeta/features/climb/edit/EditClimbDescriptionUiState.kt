package io.openbeta.features.climb.edit

import io.openbeta.ui.common.uimodel.UiState

internal data class EditClimbDescriptionUiState(
  val form: ClimbDescriptionForm?,
  val saving: Boolean,
  val showingDiscardDialog: Boolean,
  val onAction: (EditClimbDescriptionUiAction) -> Unit,
) : UiState
