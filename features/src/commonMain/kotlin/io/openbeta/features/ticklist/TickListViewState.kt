package io.openbeta.features.ticklist

import io.openbeta.data.tick.Tick

internal sealed interface TickListViewState {

  data object Loading : TickListViewState

  data class Content(
    val ticks: List<Tick>,
  ) : TickListViewState

  data object NetworkError : TickListViewState

  data object UnknownError : TickListViewState
}
