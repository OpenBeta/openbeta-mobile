package io.openbeta.features.logbook

import androidx.paging.PagingData
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickStats
import io.openbeta.ui.common.uimodel.UiState
import kotlinx.coroutines.flow.Flow

internal data class LogbookUiState(
  val username: String?,
  val isCurrentUser: Boolean,
  val tickStats: TickStats?,
  val ticks: Flow<PagingData<Tick>>,
  val onAction: (LogbookUiAction) -> Unit,
) : UiState
