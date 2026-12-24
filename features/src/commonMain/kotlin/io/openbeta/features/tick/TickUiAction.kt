package io.openbeta.features.tick

import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.TickStyle
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface TickUiAction : UiAction {
  data class GradeChange(val grade: String) : TickUiAction

  data class StyleChange(val style: TickStyle) : TickUiAction

  data class AttemptTypeChange(val type: AttemptType) : TickUiAction

  data class NotesChange(val notes: String) : TickUiAction

  data object DateClick : TickUiAction

  data class DateSelected(val date: Long) : TickUiAction

  data object DatePickerDismiss : TickUiAction

  data object CloseClick : TickUiAction

  data object SaveClick : TickUiAction

  data object DiscardConfirmClick : TickUiAction

  data object DiscardDismissClick : TickUiAction
}
