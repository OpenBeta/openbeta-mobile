package io.openbeta.features.climb

import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.data.media.ImageRepository
import io.openbeta.data.user.UserRepository
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.ui.common.snackbar.SnackbarManager
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val climbModule = module {

  viewModel<ClimbViewModel> { parameters ->
    ClimbViewModel(
      args = parameters.get<ClimbScreenArgs>(),
      climbRepository = get<ClimbRepository>(),
      bookmarkRepository = get<BookmarkRepository>(),
      imageRepository = get<ImageRepository>(),
      mapLauncher = get<MapLauncher>(),
      shareLauncher = get<ShareLauncher>(),
      navigator = get<Navigator>(),
      snackbarManager = get<SnackbarManager>(),
      userRepository = get<UserRepository>(),
      imagePagingSourceFactory = get<ClimbImagePagingSourceFactory>(),
    )
  }
}
