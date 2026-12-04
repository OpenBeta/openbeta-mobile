package io.openbeta.features.logbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickRepository
import io.openbeta.data.user.UserRepository
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.logbook.LogbookUiAction.BackClick
import io.openbeta.features.logbook.LogbookUiAction.DeleteTick
import io.openbeta.features.logbook.LogbookUiAction.EditTickClick
import io.openbeta.features.logbook.LogbookUiAction.RetryClick
import io.openbeta.features.logbook.LogbookUiAction.TickClick
import io.openbeta.features.tick.TickDialog
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarAction
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.logbook_screen_no_climb_found_error_message
import openbeta.features.generated.resources.logbook_screen_tick_deleted_message
import openbeta.features.generated.resources.logbook_screen_undo_button_label
import org.jetbrains.compose.resources.getString

internal class LogbookViewModel(
  private val userId: String,
  private val username: String?,
  private val tickRepository: TickRepository,
  private val userRepository: UserRepository,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
) : ViewModel() {

  private val currentlyLoggedInUser
    get() = userRepository.currentlyLoggedInUser.value

  private val _viewState = MutableStateFlow<LogbookViewState>(LogbookViewState.Loading(username = username))
  val viewState = _viewState.asStateFlow()

  private var ticksJob: Job? = null

  init {
    observeTicks()
  }

  fun onUiAction(action: LogbookUiAction) {
    log.i { "Ui Action: $action" }
    when (action) {
      BackClick -> onBackClick()
      is TickClick -> onTickClick(action.tick)
      is EditTickClick -> onEditTickClick(action.tick)
      is DeleteTick -> onDeleteTick(action.tick)
      RetryClick -> onRetryClick()
    }
  }

  private fun observeTicks() {
    ticksJob?.cancel()
    ticksJob = tickRepository.getTicksForUser(userId)
      .onEach(::onFetchTicksResult)
      .launchIn(viewModelScope)
  }

  private fun onFetchTicksResult(result: Result<List<Tick>>) = result
    .onSuccess(::onFetchTicksSuccess)
    .onFailure(::onFetchTicksFailure)

  private fun onFetchTicksSuccess(ticks: List<Tick>) = _viewState.update {
    LogbookViewState.Content(
      username = username,
      isCurrentUser = userId == currentlyLoggedInUser?.id,
      ticks = ticks.toImmutableList(),
      totalTicks = ticks.size,
      lastTickDate = ticks.maxOfOrNull { tick -> tick.dateClimbed },
    )
  }

  private fun onFetchTicksFailure(error: Error) = _viewState.update { _ ->
    if (error is Error.Network) {
      LogbookViewState.NetworkError(username)
    } else {
      LogbookViewState.UnknownError(username)
    }
  }

  private fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  private fun onTickClick(tick: Tick) {
    tick.climbId?.let {
      navigateToClimbScreen(climbId = it)
    } ?: showNoClimbFoundSnackbar()
  }

  private fun navigateToClimbScreen(climbId: String) = viewModelScope.launch {
    val climbScreen = ClimbScreen(id = climbId)
    navigator.navigate(climbScreen)
  }

  private fun showNoClimbFoundSnackbar() = viewModelScope.launch {
    snackbarManager.showSnackbar(getString(Res.string.logbook_screen_no_climb_found_error_message))
  }

  private fun onEditTickClick(tick: Tick) {
    val tickDialog = TickDialog(
      isEditing = true,
      tickId = tick.id,
      date = tick.dateClimbed,
      climbId = tick.climbId,
      climbName = tick.name,
      climbGrade = tick.grade,
      isBoulder = tick.isBoulder,
      style = tick.style?.name,
      attemptType = tick.attemptType?.name,
      notes = tick.notes,
    )
    viewModelScope.launch { navigator.navigate(tickDialog) }
  }

  private fun onDeleteTick(tick: Tick) {
    tickRepository.scheduleDeletion(tickId = tick.id)

    viewModelScope.launch {
      snackbarManager.showSnackbar(
        message = getString(Res.string.logbook_screen_tick_deleted_message),
        action = SnackbarAction(
          label = getString(Res.string.logbook_screen_undo_button_label),
          onActionClick = { tickRepository.cancelDeletion(tick.id) },
        ),
      )
    }
  }

  private fun onRetryClick() {
    _viewState.update { LogbookViewState.Loading(username) }
    observeTicks()
  }
}
