package io.openbeta.features.climb.edit

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface EditClimbDescriptionUiAction : UiAction {
  data object CloseClick : EditClimbDescriptionUiAction

  data object SaveClick : EditClimbDescriptionUiAction

  data object DiscardConfirmClick : EditClimbDescriptionUiAction

  data object DiscardDismissClick : EditClimbDescriptionUiAction

  data class ExpandPitchClick(val index: Int) : EditClimbDescriptionUiAction
}
