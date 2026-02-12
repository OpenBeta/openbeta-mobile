package io.openbeta.features.ticklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.tick.Tick
import io.openbeta.data.tick.TickRepository
import io.openbeta.features.profile.ProfileScreen
import io.openbeta.features.ticklist.TickListUiAction.BackClick
import io.openbeta.features.ticklist.TickListUiAction.RetryClick
import io.openbeta.features.ticklist.TickListUiAction.UserClick
import io.openbeta.util.common.log.log
import io.openbeta.navigation.Navigator
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class TickListViewModel(
  private val climbId: String,
  private val tickRepository: TickRepository,
  private val navigator: Navigator,
) : ViewModel() {

  private val _viewState = MutableStateFlow<TickListViewState>(TickListViewState.Loading)
  val viewState = _viewState.asStateFlow()

  init {
    fetchTicks()
  }

  fun onUiAction(action: TickListUiAction) = when (action) {
    BackClick -> onBackClick()
    is UserClick -> onUserClick(action.userId)
    RetryClick -> onRetryClick()
  }

  private fun fetchTicks() = viewModelScope.launch {
    tickRepository.getTicksForClimb(climbId)
      .onSuccess(::onFetchTicksSuccess)
      .onFailure(::onFetchTicksFailure)
  }

  private fun onFetchTicksSuccess(ticks: List<Tick>) = _viewState.update {
    TickListViewState.Content(
      ticks = ticks.toImmutableList(),
    )
  }

  private fun onFetchTicksFailure(error: Error) = _viewState.update {
    if (error is Error.Network) TickListViewState.NetworkError else TickListViewState.UnknownError
  }

  private fun onUserClick(userId: String) {
    val screen = ProfileScreen(userId = userId)
    viewModelScope.launch { navigator.navigate(screen) }
  }

  private fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  private fun onRetryClick() {
    _viewState.update { TickListViewState.Loading }
    fetchTicks()
  }
}
