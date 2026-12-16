package io.openbeta.features.logbook

import androidx.paging.compose.LazyPagingItems
import io.openbeta.data.tick.Tick
import io.openbeta.ui.common.uimodel.UiState

internal data class LogbookUiState(
  val username: String?,
  val content: LogbookContent,
  val onAction: (LogbookUiAction) -> Unit,
) : UiState

internal sealed interface LogbookContent {

  data object Loading : LogbookContent

  data class Loaded(
    val isCurrentUser: Boolean,
    val ticks: LazyPagingItems<Tick>,
    val lastTickDate: Long?,
  ) : LogbookContent
}
