package io.openbeta.features.area.edit

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface EditAreaContentUiAction : UiAction {
  data object CloseClick : EditAreaContentUiAction

  data object SaveClick : EditAreaContentUiAction

  data object DiscardConfirmClick : EditAreaContentUiAction

  data object DiscardDismissClick : EditAreaContentUiAction
}
