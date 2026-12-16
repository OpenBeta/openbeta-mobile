package io.openbeta.features.logbook

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.retain.retain
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickRepository
import io.openbeta.data.user.UserRepository
import io.openbeta.features.logbook.LogbookUiAction.BackClick
import io.openbeta.features.logbook.LogbookUiAction.DeleteTick
import io.openbeta.features.logbook.LogbookUiAction.EditTickClick
import io.openbeta.features.logbook.LogbookUiAction.RetryClick
import io.openbeta.features.logbook.LogbookUiAction.TickClick
import io.openbeta.notification.snackbar.SnackbarAction
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.logbook_screen_no_climb_found_error_message
import openbeta.features.generated.resources.logbook_screen_tick_deleted_message
import openbeta.features.generated.resources.logbook_screen_undo_button_label
import org.jetbrains.compose.resources.getString

internal class LogbookUiModel(
  private val navKey: LogbookNavKey,
  private val navigator: LogbookNavigator,
  private val tickRepository: TickRepository,
  private val userRepository: UserRepository,
  private val snackbarManager: SnackbarManager,
) : UiModel<LogbookUiState> {

  @Composable
  override fun produceState(): LogbookUiState {
    val scope = retainCoroutineScope()
    val user by userRepository.currentlyLoggedInUser.collectAsStateWithLifecycle()
    val ticks = retain {
      tickRepository.getTicksForUser(
        userId = navKey.userId,
        scope = scope,
      )
    }.collectAsLazyPagingItems()

    val content = if (ticks.loadState.refresh is LoadState.Loading && ticks.itemCount == 0) {
      LogbookContent.Loading
    } else {
      LogbookContent.Loaded(
        isCurrentUser = navKey.userId == user?.id,
        ticks = ticks,
        lastTickDate = ticks.itemSnapshotList.items.firstOrNull()?.dateClimbed,
      )
    }

    return LogbookUiState(
      username = navKey.username,
      content = content,
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
          BackClick -> navigator.goBack()
          is TickClick -> {
            val climbId = action.tick.climbId
            if (climbId != null) {
              navigator.goToClimb(climbId)
            } else {
              scope.launch { showNoClimbFoundSnackbar() }
            }
          }

          is EditTickClick -> navigator.goToTick(tick = action.tick)
          is DeleteTick -> scope.launch { deleteTick(action.tick) }
          RetryClick -> ticks.retry()
        }
      },
    )
  }

  private suspend fun showNoClimbFoundSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.logbook_screen_no_climb_found_error_message))
  }

  private suspend fun deleteTick(tick: Tick) {
    tickRepository.scheduleDeletion(tickId = tick.id)

    snackbarManager.showSnackbar(
      message = getString(Res.string.logbook_screen_tick_deleted_message),
      action = SnackbarAction(
        label = getString(Res.string.logbook_screen_undo_button_label),
        onActionClick = { tickRepository.cancelDeletion(tick.id) },
      ),
    )
  }
}
