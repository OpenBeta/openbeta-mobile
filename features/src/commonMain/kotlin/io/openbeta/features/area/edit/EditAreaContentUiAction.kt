package io.openbeta.features.area.edit

import io.openbeta.features.common.EditorTab
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface EditAreaContentUiAction : UiAction {
  data object CloseClick : EditAreaContentUiAction

  data object SaveClick : EditAreaContentUiAction

  data object DiscardConfirmClick : EditAreaContentUiAction

  data object DiscardDismissClick : EditAreaContentUiAction

  data class TabClick(val tab: EditorTab) : EditAreaContentUiAction
}
