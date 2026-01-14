package io.openbeta.features.logbook

import io.openbeta.data.tick.Tick

internal interface LogbookActionsHandler {

  fun onBackClick() = Unit

  fun onTickClick(tick: Tick) = Unit

  fun onEditTickClick(tick: Tick) = Unit

  fun onDeleteTick(tick: Tick) = Unit

  fun onRetryClick() = Unit
}
