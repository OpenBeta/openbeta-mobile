package io.openbeta.features.home

import androidx.compose.runtime.Composable
import io.openbeta.features.map.CragMapUiModel
import io.openbeta.features.navdrawer.NavDrawerUiModel
import io.openbeta.features.search.SearchUiModel
import io.openbeta.ui.common.uimodel.UiModel

internal class HomeUiModel(
  private val searchUiModel: SearchUiModel,
  private val cragMapUiModel: CragMapUiModel,
  private val navDrawerUiModel: NavDrawerUiModel,
) : UiModel<HomeUiState> {

  @Composable
  override fun produceState(): HomeUiState = HomeUiState(
    search = searchUiModel.produceState(),
    map = cragMapUiModel.produceState(),
    navDrawer = navDrawerUiModel.produceState(),
  )
}
