package io.openbeta.features.ticklist

import io.openbeta.data.tick.Tick
import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface TickListUiAction : UiAction {
  data object BackClick : TickListUiAction

  data object OwnTicksFilterClick : TickListUiAction

  data class UserClick(val tick: Tick) : TickListUiAction

  data object RetryClick : TickListUiAction
}
