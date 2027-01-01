package io.openbeta.features.profile.edit

import io.openbeta.ui.common.uimodel.UiState

internal data class EditProfileUiState(
  val form: EditProfileForm,
  val saving: Boolean,
  val showingDiscardDialog: Boolean,
  val onAction: (EditProfileUiAction) -> Unit,
) : UiState
