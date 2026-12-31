package io.openbeta.features.profile

import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.auth.AuthenticationService
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.user.UserRepository
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.gallery.GalleryNavKey
import io.openbeta.features.home.homeMenuPopTransition
import io.openbeta.features.home.homeMenuTransition
import io.openbeta.features.imageviewer.ImageViewerNavKey
import io.openbeta.features.logbook.LogbookNavKey
import io.openbeta.file.FilePickerController
import io.openbeta.navigation.dropUnlessResumed
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.share.ShareLauncher
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import io.openbeta.features.gallery.Source as GallerySource

internal val profileModule = module {
  navDestination<ProfileNavKey>(
    transition = homeMenuTransition,
    popTransition = homeMenuPopTransition,
  ) { navKey, backStack ->
    val navigator = ProfileNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
      onGoToImageViewer = dropUnlessResumed { imageViewerScreen: ImageViewerNavKey ->
        backStack.add(imageViewerScreen)
      },
      onGoToArea = dropUnlessResumed { areaScreen: AreaNavKey -> backStack.add(areaScreen) },
      onGoToClimb = dropUnlessResumed { climbScreen: ClimbNavKey -> backStack.add(climbScreen) },
      onGoToGallery = dropUnlessResumed { userId: String ->
        backStack.add(
          GalleryNavKey(
            id = userId,
            source = GallerySource.User.name,
          ),
        )
      },
      onGoToLogbook = dropUnlessResumed { userId: String -> backStack.add(LogbookNavKey(userId = userId)) },
    )
    val uiModel = koinInject<ProfileUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    ProfileScreen(uiState = uiModel.produceState())
  }

  factory<ProfileUiModel> { parameters ->
    ProfileUiModel(
      navKey = parameters.get<ProfileNavKey>(),
      navigator = parameters.get<ProfileNavigator>(),
      userRepository = get<UserRepository>(),
      authenticationService = get<AuthenticationService>(),
      snackbarManager = get<SnackbarManager>(),
      shareLauncher = get<ShareLauncher>(),
      imageUploadService = get<ImageUploadService>(),
      filePickerController = get<FilePickerController>(),
    )
  }
}
