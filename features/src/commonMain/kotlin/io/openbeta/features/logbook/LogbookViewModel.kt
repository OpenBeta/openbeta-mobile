package io.openbeta.features.logbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.tick.BoulderingStyles
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickRepository
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.tick.TickDialog
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.logbook_screen_no_climb_found_error_message

internal class LogbookViewModel(
  private val userId: String,
  private val tickRepository: TickRepository,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
) : ViewModel(), LogbookActionsHandler {

  private val _viewState = MutableStateFlow<LogbookViewState>(LogbookViewState.Loading)
  val viewState = _viewState.asStateFlow()

  init {
    fetchTicks()
  }

  private fun fetchTicks() = viewModelScope.launch {
    tickRepository.getTicksForUser(userId)
      .onSuccess(::onFetchTicksSuccess)
      .onFailure(::onFetchTicksFailure)
  }

  private fun onFetchTicksSuccess(ticks: List<Tick>) = _viewState.update {
    LogbookViewState.Content(
      ticks = ticks.toImmutableList(),
    )
  }

  private fun onFetchTicksFailure(error: Error) = _viewState.update {
    if (error is Error.Network) LogbookViewState.NetworkError else LogbookViewState.UnknownError
  }

  override fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  override fun onTickClick(tick: Tick) {
    tick.climbId?.let {
      navigateToClimbScreen(climbId = it)
    } ?: showNoClimbFoundSnackbar()
  }

  private fun navigateToClimbScreen(climbId: String) = viewModelScope.launch {
    val climbScreen = ClimbScreen(id = climbId)
    navigator.navigate(climbScreen)
  }

  private fun showNoClimbFoundSnackbar() = viewModelScope.launch {
    snackbarManager.showSnackbar(Res.string.logbook_screen_no_climb_found_error_message)
  }

  override fun onEditTickClick(tick: Tick) {
    val tickDialog = TickDialog(
      isEditing = true,
      tickId = tick.id,
      date = tick.dateClimbed,
      climbId = tick.climbId,
      climbName = tick.name,
      climbGrade = tick.grade,
      isBoulder = BoulderingStyles.contains(tick.style),
      style = tick.style,
      attemptType = tick.attemptType,
      notes = tick.notes,
    )
    viewModelScope.launch { navigator.navigate(tickDialog) }
  }

  override fun onRetryClick() {
    _viewState.update { LogbookViewState.Loading }
    fetchTicks()
  }
}
