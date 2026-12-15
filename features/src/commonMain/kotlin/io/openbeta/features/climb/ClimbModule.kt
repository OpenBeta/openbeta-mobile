package io.openbeta.features.climb

import androidx.compose.animation.togetherWith
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.user.UserRepository
import io.openbeta.features.climb.edit.EditClimbContentArgs
import io.openbeta.features.climb.edit.EditClimbContentDialog
import io.openbeta.features.climb.edit.EditClimbContentViewModel
import io.openbeta.features.home.HomeScreen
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

internal val climbModule = module {
  navDestination<ClimbScreen>(
    transition = { scaleAndFadeIn() togetherWith defaultFadeOut() },
    popTransition = {
      val enter = if (targetState.navKey is HomeScreen) fadeIn() else defaultFadeIn()
      enter togetherWith fadeOut()
    },
  ) { navKey, _ -> navKey.Content() }

  navDestination<EditClimbContentDialog>(
    transition = { slideInUp() togetherWith defaultFadeOut() },
    popTransition = { defaultFadeIn() togetherWith fadeOut() },
  ) { navKey, _ -> navKey.Content() }

  viewModel<ClimbViewModel> { parameters ->
    ClimbViewModel(
      args = parameters.get<ClimbScreenArgs>(),
      climbRepository = get<ClimbRepository>(),
      bookmarkRepository = get<BookmarkRepository>(),
      mapLauncher = get<MapLauncher>(),
      shareLauncher = get<ShareLauncher>(),
      navigator = get<Navigator>(),
      snackbarManager = get<SnackbarManager>(),
      userRepository = get<UserRepository>(),
      imageUploadService = get<ImageUploadService>(),
      filePickerController = get<FilePickerController>(),
      imagePagingSourceFactory = get<ClimbImagePagingSourceFactory>(),
    )
  }

  viewModel<EditClimbContentViewModel> { parameters ->
    EditClimbContentViewModel(
      args = parameters.get<EditClimbContentArgs>(),
      climbRepository = get<ClimbRepository>(),
      navigator = get<Navigator>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
