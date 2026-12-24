package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.TextFieldState
import io.openbeta.ui.common.uimodel.UiState

internal data class EditClimbContentUiState(
  val contentState: TextFieldState,
  val type: EditClimbContentType,
  val loading: Boolean,
  val hasChanges: Boolean,
  val showingDiscardDialog: Boolean,
  val onAction: (EditClimbContentUiAction) -> Unit,
) : UiState
