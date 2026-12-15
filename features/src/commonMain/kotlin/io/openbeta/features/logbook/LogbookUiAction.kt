package io.openbeta.features.logbook

import io.openbeta.data.tick.Tick
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface LogbookUiAction : UiAction {
  data object BackClick : LogbookUiAction

  data class TickClick(val tick: Tick) : LogbookUiAction

  data class EditTickClick(val tick: Tick) : LogbookUiAction

  data class DeleteTick(val tick: Tick) : LogbookUiAction

  data object RetryClick : LogbookUiAction
}
