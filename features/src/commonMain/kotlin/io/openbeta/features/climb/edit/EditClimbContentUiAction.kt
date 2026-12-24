package io.openbeta.features.climb.edit

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface EditClimbContentUiAction : UiAction {
  data object CloseClick : EditClimbContentUiAction

  data object SaveClick : EditClimbContentUiAction

  data object DiscardConfirmClick : EditClimbContentUiAction

  data object DiscardDismissClick : EditClimbContentUiAction
}
