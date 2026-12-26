package io.openbeta.features.climb

import androidx.compose.animation.togetherWith
import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.user.UserRepository
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.edit.EditClimbContentDialog
import io.openbeta.features.climb.edit.EditClimbContentNavKey
import io.openbeta.features.climb.edit.EditClimbContentNavigator
import io.openbeta.features.climb.edit.EditClimbContentUiModel
import io.openbeta.features.climb.edit.EditClimbDescriptionDialog
import io.openbeta.features.climb.edit.EditClimbDescriptionNavKey
import io.openbeta.features.climb.edit.EditClimbDescriptionNavigator
import io.openbeta.features.climb.edit.EditClimbDescriptionUiModel
import io.openbeta.features.gallery.GalleryNavKey
import io.openbeta.features.home.HomeNavKey
import io.openbeta.features.imageviewer.ImageViewerNavKey
import io.openbeta.features.tick.TickNavKey
import io.openbeta.features.ticklist.TickListNavKey
import io.openbeta.file.FilePickerController
import io.openbeta.navigation.dropUnlessResumed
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
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import io.openbeta.features.gallery.Source as GallerySource

internal val climbModule = module {
  navDestination<ClimbNavKey>(
    transition = { scaleAndFadeIn() togetherWith defaultFadeOut() },
    popTransition = {
      val enter = if (targetState.navKey is HomeNavKey) fadeIn() else defaultFadeIn()
      enter togetherWith fadeOut()
    },
  ) { navKey, backStack ->
    val navigator = ClimbNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
      onGoToTick = dropUnlessResumed { tickNavKey: TickNavKey -> backStack.add(tickNavKey) },
      onGoToTickList = dropUnlessResumed { climbId: String -> backStack.add(TickListNavKey(climbId = climbId)) },
      onGoToArea = dropUnlessResumed { areaScreen: AreaNavKey -> backStack.add(areaScreen) },
      onGoToGallery = dropUnlessResumed { climbId: String ->
        backStack.add(
          GalleryNavKey(
            id = climbId,
            source = GallerySource.Climb.name,
          ),
        )
      },
      onGoToImageViewer = dropUnlessResumed { imageViewerScreen: ImageViewerNavKey ->
        backStack.add(imageViewerScreen)
      },
      onGoToEditClimbContent = dropUnlessResumed { editClimbContentNavKey: EditClimbContentNavKey ->
        backStack.add(editClimbContentNavKey)
      },
      onGoToEditClimbDescription = dropUnlessResumed { editClimbDescriptionNavKey: EditClimbDescriptionNavKey ->
        backStack.add(editClimbDescriptionNavKey)
      },
    )
    val uiModel = koinInject<ClimbUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    ClimbScreen(uiState = uiModel.produceState())
  }

  navDestination<EditClimbContentNavKey>(
    transition = { slideInUp() togetherWith defaultFadeOut() },
    popTransition = { defaultFadeIn() togetherWith fadeOut() },
  ) { navKey, backStack ->
    val navigator = EditClimbContentNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
    )
    val uiModel = koinInject<EditClimbContentUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    EditClimbContentDialog(uiState = uiModel.produceState())
  }

  navDestination<EditClimbDescriptionNavKey>(
    transition = { slideInUp() togetherWith defaultFadeOut() },
    popTransition = { defaultFadeIn() togetherWith fadeOut() },
  ) { navKey, backStack ->
    val navigator = EditClimbDescriptionNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
    )
    val uiModel = koinInject<EditClimbDescriptionUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    EditClimbDescriptionDialog(uiState = uiModel.produceState())
  }

  factory<ClimbUiModel> { parameters ->
    ClimbUiModel(
      navKey = parameters.get<ClimbNavKey>(),
      navigator = parameters.get<ClimbNavigator>(),
      climbRepository = get<ClimbRepository>(),
      bookmarkRepository = get<BookmarkRepository>(),
      mapLauncher = get<MapLauncher>(),
      shareLauncher = get<ShareLauncher>(),
      snackbarManager = get<SnackbarManager>(),
      userRepository = get<UserRepository>(),
      imageUploadService = get<ImageUploadService>(),
      filePickerController = get<FilePickerController>(),
      imagePagingSourceFactory = get<ClimbImagePagingSourceFactory>(),
      featureFlagRepository = get<FeatureFlagRepository>(),
    )
  }

  factory<EditClimbContentUiModel> { parameters ->
    EditClimbContentUiModel(
      navKey = parameters.get<EditClimbContentNavKey>(),
      navigator = parameters.get<EditClimbContentNavigator>(),
      climbRepository = get<ClimbRepository>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }

  factory<EditClimbDescriptionUiModel> { parameters ->
    EditClimbDescriptionUiModel(
      navKey = parameters.get<EditClimbDescriptionNavKey>(),
      navigator = parameters.get<EditClimbDescriptionNavigator>(),
      climbRepository = get<ClimbRepository>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
