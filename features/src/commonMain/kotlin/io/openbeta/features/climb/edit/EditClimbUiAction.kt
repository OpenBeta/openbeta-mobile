package io.openbeta.features.climb.edit

import io.openbeta.data.climb.Type
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface EditClimbUiAction : UiAction {
  data object CloseClick : EditClimbUiAction

  data object SaveClick : EditClimbUiAction

  data object DiscardConfirmClick : EditClimbUiAction

  data object DiscardDismissClick : EditClimbUiAction

  data class TypeClick(val type: Type) : EditClimbUiAction

  data class GradeChange(val grade: String) : EditClimbUiAction
}
