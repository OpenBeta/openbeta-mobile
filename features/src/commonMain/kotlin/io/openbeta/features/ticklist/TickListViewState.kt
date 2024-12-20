package io.openbeta.features.ticklist

import io.openbeta.data.tick.Tick
import kotlinx.collections.immutable.ImmutableList

internal sealed interface TickListViewState {

  data object Loading : TickListViewState

  data class Content(
    val ticks: ImmutableList<Tick>,
  ) : TickListViewState

  data object NetworkError : TickListViewState

  data object UnknownError : TickListViewState
}
