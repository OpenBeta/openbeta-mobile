package io.openbeta.features.home

import io.openbeta.features.navdrawer.NavDrawerUiState
import io.openbeta.features.search.SearchUiState
import io.openbeta.ui.common.uimodel.UiState

internal data class HomeUiState(
  val search: SearchUiState,
  val satelliteEnabled: Boolean,
  val displayCurrentLocation: Boolean,
  val navDrawer: NavDrawerUiState,
  val onAction: (HomeUiAction) -> Unit,
) : UiState
