package io.openbeta.features.area

import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.area.AreaRepository
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climbfilter.ClimbFilterRepository
import io.openbeta.data.user.UserRepository
import io.openbeta.features.area.edit.EditAreaDescriptionArgs
import io.openbeta.features.area.edit.EditAreaDescriptionViewModel
import io.openbeta.features.map.MapController
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.ui.common.snackbar.SnackbarManager
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val areaModule = module {

  viewModel<AreaViewModel> { parameters ->
    AreaViewModel(
      args = parameters.get<AreaScreenArgs>(),
      areaRepository = get<AreaRepository>(),
      bookmarkRepository = get<BookmarkRepository>(),
      climbFilterRepository = get<ClimbFilterRepository>(),
      userRepository = get<UserRepository>(),
      mapLauncher = get<MapLauncher>(),
      shareLauncher = get<ShareLauncher>(),
      navigator = get<Navigator>(),
      snackbarManager = get<SnackbarManager>(),
      mapController = get<MapController>(),
      areaImagePagingSourceFactory = get<AreaImagePagingSourceFactory>(),
    )
  }

  viewModel<EditAreaDescriptionViewModel> { parameters ->
    EditAreaDescriptionViewModel(
      args = parameters.get<EditAreaDescriptionArgs>(),
      areaRepository = get<AreaRepository>(),
      navigator = get<Navigator>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
