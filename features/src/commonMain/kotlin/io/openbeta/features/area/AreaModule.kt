package io.openbeta.features.area

import androidx.compose.animation.togetherWith
import io.openbeta.data.area.AreaDownloadService
import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.area.AreaRepository
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climbfilter.ClimbFilterRepository
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.user.UserRepository
import io.openbeta.features.area.edit.EditAreaContentArgs
import io.openbeta.features.area.edit.EditAreaContentDialog
import io.openbeta.features.area.edit.EditAreaContentViewModel
import io.openbeta.features.home.HomeScreen
import io.openbeta.features.map.MapController
import io.openbeta.file.FilePickerController
import io.openbeta.navigation.Navigator
import io.openbeta.navigation.navDestination
import io.openbeta.navigation.navKey
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.animation.defaultFadeIn
import io.openbeta.ui.common.animation.defaultFadeOut
import io.openbeta.ui.common.animation.fadeIn
import io.openbeta.ui.common.animation.fadeOut
import io.openbeta.ui.common.animation.scaleAndFadeIn
import io.openbeta.ui.common.animation.slideInUp
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.share.ShareLauncher
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val areaModule = module {
  navDestination<AreaScreen>(
    transition = { scaleAndFadeIn() togetherWith defaultFadeOut() },
    popTransition = {
      val enter = if (targetState.navKey is HomeScreen) fadeIn() else defaultFadeIn()
      enter togetherWith fadeOut()
    },
  ) { navKey, _ -> navKey.Content() }

  navDestination<EditAreaContentDialog>(
    transition = { slideInUp() togetherWith defaultFadeOut() },
    popTransition = { defaultFadeIn() togetherWith fadeOut() },
  ) { navKey, _ -> navKey.Content() }

  viewModel<AreaViewModel> { parameters ->
    AreaViewModel(
      args = parameters.get<AreaScreenArgs>(),
      areaRepository = get<AreaRepository>(),
      areaDownloadService = get<AreaDownloadService>(),
      bookmarkRepository = get<BookmarkRepository>(),
      climbFilterRepository = get<ClimbFilterRepository>(),
      userRepository = get<UserRepository>(),
      mapLauncher = get<MapLauncher>(),
      shareLauncher = get<ShareLauncher>(),
      navigator = get<Navigator>(),
      snackbarManager = get<SnackbarManager>(),
      mapController = get<MapController>(),
      imageUploadService = get<ImageUploadService>(),
      filePickerController = get<FilePickerController>(),
      areaImagePagingSourceFactory = get<AreaImagePagingSourceFactory>(),
    )
  }

  viewModel<EditAreaContentViewModel> { parameters ->
    EditAreaContentViewModel(
      args = parameters.get<EditAreaContentArgs>(),
      areaRepository = get<AreaRepository>(),
      navigator = get<Navigator>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
