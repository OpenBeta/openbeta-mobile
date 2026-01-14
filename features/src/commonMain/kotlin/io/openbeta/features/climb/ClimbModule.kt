package io.openbeta.features.climb

import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.user.UserRepository
import io.openbeta.features.climb.edit.EditClimbContentArgs
import io.openbeta.features.climb.edit.EditClimbContentViewModel
import io.openbeta.file.FilePickerController
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.share.ShareLauncher
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val climbModule = module {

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
