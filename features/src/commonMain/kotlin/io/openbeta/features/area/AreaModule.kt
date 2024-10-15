package io.openbeta.features.area

import io.openbeta.data.area.AreaRepository
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.share.ShareLauncher
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val areaModule = module {

  viewModel<AreaViewModel> { parameters ->
    AreaViewModel(
      args = parameters.get<AreaScreenArgs>(),
      areaRepository = get<AreaRepository>(),
      mapLauncher = get<MapLauncher>(),
      shareLauncher = get<ShareLauncher>(),
      navigator = get<Navigator>(),
    )
  }
}
