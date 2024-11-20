package io.openbeta.features.logbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickRepository
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.navigation.Navigator
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class LogbookViewModel(
  private val userId: String,
  private val tickRepository: TickRepository,
  private val navigator: Navigator,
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
    val climbScreen = ClimbScreen(id = tick.climbId)
    viewModelScope.launch { navigator.navigate(climbScreen) }
  }

  override fun onRetryClick() {
    _viewState.update { LogbookViewState.Loading }
    fetchTicks()
  }
}
