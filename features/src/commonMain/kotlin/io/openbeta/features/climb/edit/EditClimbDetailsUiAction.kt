package io.openbeta.features.climb.edit

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface EditClimbDetailsUiAction : UiAction {
  data object RemovePitchClick : EditClimbDetailsUiAction

  data object AddPitchClick : EditClimbDetailsUiAction

  data object CancelClick : EditClimbDetailsUiAction

  data object SaveClick : EditClimbDetailsUiAction
}
