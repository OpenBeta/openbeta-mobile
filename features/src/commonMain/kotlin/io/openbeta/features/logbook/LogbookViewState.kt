package io.openbeta.features.logbook

import io.openbeta.data.tick.Tick
import kotlinx.collections.immutable.ImmutableList

internal sealed interface LogbookViewState {

  data object Loading : LogbookViewState

  data class Content(
    val isCurrentUser: Boolean,
    val ticks: ImmutableList<Tick>,
  ) : LogbookViewState

  data object NetworkError : LogbookViewState

  data object UnknownError : LogbookViewState
}
