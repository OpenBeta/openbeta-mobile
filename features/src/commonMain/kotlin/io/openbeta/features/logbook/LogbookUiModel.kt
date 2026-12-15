package io.openbeta.features.logbook

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.michaelbull.result.fold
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
import io.openbeta.ui.common.uimodel.collectAsRetainedStateWithLifecycle
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.error.Error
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
    var retryCount by retain { mutableIntStateOf(0) }
    val ticksResult by collectAsRetainedStateWithLifecycle(
      retryCount,
      initialValue = null,
    ) {
      tickRepository.getTicksForUser(navKey.userId)
    }

    val content = ticksResult?.fold(
      success = { ticks ->
        LogbookContent.Loaded(
          isCurrentUser = navKey.userId == user?.id,
          ticks = ticks,
          totalTicks = ticks.size,
          lastTickDate = ticks.maxOfOrNull { tick -> tick.dateClimbed },
        )
      },
      failure = { error -> if (error is Error.Network) LogbookContent.NetworkError else LogbookContent.UnknownError },
    ) ?: LogbookContent.Loading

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
          RetryClick -> retryCount++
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
