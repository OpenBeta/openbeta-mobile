package io.openbeta.features.ticklist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.github.michaelbull.result.fold
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickRepository
import io.openbeta.features.ticklist.TickListUiAction.BackClick
import io.openbeta.features.ticklist.TickListUiAction.RetryClick
import io.openbeta.features.ticklist.TickListUiAction.UserClick
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.collectAsRetainedStateWithLifecycle
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.flow

internal class TickListUiModel(
  private val navKey: TickListNavKey,
  private val navigator: TickListNavigator,
  private val tickRepository: TickRepository,
) : UiModel<TickListUiState> {

  @Composable
  override fun produceState(): TickListUiState {
    var retryCount by retain { mutableIntStateOf(0) }
    val ticksResult by collectAsRetainedStateWithLifecycle(
      retryCount,
      initialValue = null,
    ) {
      flow<ErrorOr<List<Tick>>?> { emit(tickRepository.getTicksForClimb(navKey.climbId)) }
    }

    val content = ticksResult?.fold(
      success = { ticks -> TickListContent.Loaded(ticks = ticks) },
      failure = { error -> if (error is Error.Network) TickListContent.NetworkError else TickListContent.UnknownError },
    ) ?: TickListContent.Loading

    return TickListUiState(
      content = content,
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
          BackClick -> navigator.goBack()
          is UserClick -> navigator.goToProfile(action.userId)
          RetryClick -> retryCount++
        }
      },
    )
  }
}
