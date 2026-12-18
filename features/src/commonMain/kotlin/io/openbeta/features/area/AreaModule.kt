package io.openbeta.features.area

import androidx.compose.animation.togetherWith
import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.area.AreaDownloadService
import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.area.AreaRepository
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climbfilter.ClimbFilterRepository
import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.user.UserRepository
import io.openbeta.features.area.edit.EditAreaContentDialog
import io.openbeta.features.area.edit.EditAreaContentNavKey
import io.openbeta.features.area.edit.EditAreaContentNavigator
import io.openbeta.features.area.edit.EditAreaContentUiModel
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.climbfilter.ClimbFilterNavKey
import io.openbeta.features.downloads.DownloadsNavKey
import io.openbeta.features.gallery.GalleryNavKey
import io.openbeta.features.home.HomeNavKey
import io.openbeta.features.imageviewer.ImageViewerNavKey
import io.openbeta.features.map.MapController
import io.openbeta.features.organization.OrganizationNavKey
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

internal val areaModule = module {
  navDestination<AreaNavKey>(
    transition = { scaleAndFadeIn() togetherWith defaultFadeOut() },
    popTransition = {
      val enter = if (targetState.navKey is HomeNavKey) fadeIn() else defaultFadeIn()
      enter togetherWith fadeOut()
    },
  ) { navKey, backStack ->
    val navigator = AreaNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
      onGoToHome = dropUnlessResumed {
        val homeIndex = backStack.indexOfLast { it is HomeNavKey }
        if (homeIndex != -1) repeat(backStack.size - homeIndex) { backStack.removeLastOrNull() }
        backStack.add(HomeNavKey())
      },
      onGoToArea = dropUnlessResumed { areaNavKey: AreaNavKey -> backStack.add(areaNavKey) },
      onGoToClimb = dropUnlessResumed { climbScreen: ClimbNavKey -> backStack.add(climbScreen) },
      onGoToOrganization = dropUnlessResumed { organizationNavKey: OrganizationNavKey ->
        backStack.add(organizationNavKey)
      },
      onGoToClimbFilter = dropUnlessResumed { isBoulderingArea: Boolean ->
        backStack.add(ClimbFilterNavKey(isBoulderingArea = isBoulderingArea))
      },
      onGoToGallery = dropUnlessResumed { areaId: String ->
        backStack.add(
          GalleryNavKey(
            id = areaId,
            source = GallerySource.Area.name,
          ),
        )
      },
      onGoToImageViewer = dropUnlessResumed { imageViewerNavKey: ImageViewerNavKey ->
        backStack.add(imageViewerNavKey)
      },
      onGoToEditAreaContent = dropUnlessResumed { editAreaContentNavKey: EditAreaContentNavKey ->
        backStack.add(editAreaContentNavKey)
      },
      onGoToDownloads = dropUnlessResumed { backStack.add(DownloadsNavKey) },
    )
    val uiModel = koinInject<AreaUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    AreaScreen(uiState = uiModel.produceState())
  }

  navDestination<EditAreaContentNavKey>(
    transition = { slideInUp() togetherWith defaultFadeOut() },
    popTransition = { defaultFadeIn() togetherWith fadeOut() },
  ) { navKey, backStack ->
    val navigator = EditAreaContentNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
    )
    val uiModel = koinInject<EditAreaContentUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    EditAreaContentDialog(uiState = uiModel.produceState())
  }

  factory<AreaUiModel> { parameters ->
    AreaUiModel(
      navKey = parameters.get<AreaNavKey>(),
      navigator = parameters.get<AreaNavigator>(),
      areaRepository = get<AreaRepository>(),
      areaDownloadService = get<AreaDownloadService>(),
      bookmarkRepository = get<BookmarkRepository>(),
      climbFilterRepository = get<ClimbFilterRepository>(),
      userRepository = get<UserRepository>(),
      mapLauncher = get<MapLauncher>(),
      shareLauncher = get<ShareLauncher>(),
      snackbarManager = get<SnackbarManager>(),
      mapController = get<MapController>(),
      imageUploadService = get<ImageUploadService>(),
      filePickerController = get<FilePickerController>(),
      imagePagingSourceFactory = get<AreaImagePagingSourceFactory>(),
      featureFlagRepository = get<FeatureFlagRepository>(),
    )
  }

  factory<EditAreaContentUiModel> { parameters ->
    EditAreaContentUiModel(
      navKey = parameters.get<EditAreaContentNavKey>(),
      navigator = parameters.get<EditAreaContentNavigator>(),
      areaRepository = get<AreaRepository>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
