package io.openbeta.features.logbook

import io.openbeta.data.tick.Tick

internal sealed interface LogbookUiAction {
  data object BackClick : LogbookUiAction

  data class TickClick(val tick: Tick) : LogbookUiAction

  data class EditTickClick(val tick: Tick) : LogbookUiAction

  data class DeleteTick(val tick: Tick) : LogbookUiAction

  data object RetryClick : LogbookUiAction
}
