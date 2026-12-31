package io.openbeta.features.addimage

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface AddImageUiAction : UiAction {
  data object CloseClick : AddImageUiAction

  data object UploadClick : AddImageUiAction

  data object DiscardConfirmClick : AddImageUiAction

  data object DiscardDismissClick : AddImageUiAction
}
