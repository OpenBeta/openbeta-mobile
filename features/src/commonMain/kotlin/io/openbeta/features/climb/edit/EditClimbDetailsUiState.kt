package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.TextFieldState
import io.openbeta.ui.common.uimodel.UiState

internal data class EditClimbDetailsUiState(
  val heightState: TextFieldState,
  val pitchCount: Int,
  val showPitches: Boolean,
  val canRemovePitch: Boolean,
  val canAddPitch: Boolean,
  val onAction: (EditClimbDetailsUiAction) -> Unit,
) : UiState
