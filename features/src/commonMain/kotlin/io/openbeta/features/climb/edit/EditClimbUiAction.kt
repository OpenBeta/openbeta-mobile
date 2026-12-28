package io.openbeta.features.climb.edit

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface EditClimbUiAction : UiAction {
  data object CloseClick : EditClimbUiAction

  data object SaveClick : EditClimbUiAction

  data object DiscardConfirmClick : EditClimbUiAction

  data object DiscardDismissClick : EditClimbUiAction
}
