package io.openbeta.features.logbook

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.retain.retain
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.michaelbull.result.get
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickRepository
import io.openbeta.data.tick.TickStats
import io.openbeta.data.user.UserRepository
import io.openbeta.features.logbook.LogbookUiAction.BackClick
import io.openbeta.features.logbook.LogbookUiAction.DeleteTick
import io.openbeta.features.logbook.LogbookUiAction.EditTickClick
import io.openbeta.features.logbook.LogbookUiAction.TickClick
import io.openbeta.notification.snackbar.SnackbarAction
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.collectAsRetainedStateWithLifecycle
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_undo_button_label
import openbeta.features.generated.resources.logbook_screen_no_climb_found_error_message
import openbeta.features.generated.resources.logbook_screen_tick_deleted_message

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
    }
    val tickStats by collectAsRetainedStateWithLifecycle<TickStats?>(initialValue = null) {
      tickRepository.getTickStatsForUser(navKey.userId).mapNotNull { it.get() }
    }

    return LogbookUiState(
      username = navKey.username,
      isCurrentUser = navKey.userId == user?.id,
      tickStats = tickStats,
      ticks = ticks,
      onAction = { action ->
        log.i { "Ui Action: $action" }
        when (action) {
          BackClick -> navigator.goBack()
          is TickClick -> {
            val climbId = action.tick.climbId
            if (climbId != null) {
              navigator.goToClimb(
                id = climbId,
                name = action.tick.name,
                path = action.tick.path,
              )
            } else {
              scope.launch { showNoClimbFoundSnackbar() }
            }
          }

          is EditTickClick -> navigator.goToTick(tick = action.tick)
          is DeleteTick -> scope.launch { deleteTick(action.tick) }
        }
      },
    )
  }

  private suspend fun showNoClimbFoundSnackbar() {
    snackbarManager.showSnackbar(Res.string.logbook_screen_no_climb_found_error_message)
  }

  private suspend fun deleteTick(tick: Tick) {
    tickRepository.scheduleDeletion(tickId = tick.id)

    snackbarManager.showSnackbar(
      message = Res.string.logbook_screen_tick_deleted_message,
      action = SnackbarAction(
        label = Res.string.common_undo_button_label,
        onActionClick = { tickRepository.cancelDeletion(tick.id) },
      ),
    )
  }
}
