package io.openbeta.features.climb.edit

import io.openbeta.data.climb.Type
import io.openbeta.features.common.EditorTab
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface EditClimbDescriptionUiAction : UiAction {
  data object CloseClick : EditClimbDescriptionUiAction

  data object SaveClick : EditClimbDescriptionUiAction

  data object DiscardConfirmClick : EditClimbDescriptionUiAction

  data object DiscardDismissClick : EditClimbDescriptionUiAction

  data class TabClick(val tab: EditorTab) : EditClimbDescriptionUiAction

  data object AddPitchClick : EditClimbDescriptionUiAction

  data class ExpandPitchClick(val index: Int) : EditClimbDescriptionUiAction

  data class PitchGradeChange(
    val index: Int,
    val grade: String,
  ) : EditClimbDescriptionUiAction

  data class PitchTypeClick(
    val index: Int,
    val type: Type,
  ) : EditClimbDescriptionUiAction

  data class DeletePitchClick(val index: Int) : EditClimbDescriptionUiAction
}
