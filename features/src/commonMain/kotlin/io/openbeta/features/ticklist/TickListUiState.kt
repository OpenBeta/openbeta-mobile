package io.openbeta.features.ticklist

import io.openbeta.data.tick.Tick
import io.openbeta.ui.common.uimodel.UiState

internal data class TickListUiState(
  val content: TickListContent,
  val onAction: (TickListUiAction) -> Unit,
) : UiState

internal sealed interface TickListContent {

  data object Loading : TickListContent

  data class Loaded(
    val ticks: List<Tick>,
    val ownTicksFilterVisible: Boolean,
    val ownTicksFilterSelected: Boolean,
  ) : TickListContent

  data object NetworkError : TickListContent

  data object UnknownError : TickListContent
}
