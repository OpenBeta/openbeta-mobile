package io.openbeta.features.ticklist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.github.michaelbull.result.fold
import io.openbeta.data.tick.TickRepository
import io.openbeta.features.ticklist.TickListUiAction.BackClick
import io.openbeta.features.ticklist.TickListUiAction.RetryClick
import io.openbeta.features.ticklist.TickListUiAction.UserClick
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch

internal class TickListUiModel(
  private val navKey: TickListNavKey,
  private val navigator: TickListNavigator,
  private val tickRepository: TickRepository,
) : UiModel<TickListUiState> {

  @Composable
  override fun produceState(): TickListUiState {
    val scope = retainCoroutineScope()
    var content by retain { mutableStateOf<TickListContent>(TickListContent.Loading) }

    LaunchedEffect(Unit) {
      if (content == TickListContent.Loading) content = fetchTicks()
    }

    return TickListUiState(
      content = content,
      onAction = { action ->
        log.i { "Ui Action: $action" }

        scope.launch {
          when (action) {
            BackClick -> navigator.goBack()
            is UserClick -> navigator.goToProfile(action.userId)
            RetryClick -> {
              content = TickListContent.Loading
              content = fetchTicks()
            }
          }
        }
      },
    )
  }

  private suspend fun fetchTicks(): TickListContent = tickRepository.getTicksForClimb(navKey.climbId).fold(
    success = { ticks -> TickListContent.Loaded(ticks = ticks) },
    failure = { error -> if (error is Error.Network) TickListContent.NetworkError else TickListContent.UnknownError },
  )
}
