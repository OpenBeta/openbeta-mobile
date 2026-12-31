package io.openbeta.features.area

import androidx.compose.animation.togetherWith
import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.area.AreaDownloadService
import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.area.AreaRepository
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.data.climbfilter.ClimbFilterRepository
import io.openbeta.data.user.UserRepository
import io.openbeta.features.addimage.AddImagePicker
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
import io.openbeta.navigation.dropUnlessResumed
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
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
    transition = { scaleAndFadeIn() togetherWith fadeOut() },
    popTransition = { fadeIn() togetherWith fadeOut() },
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
      // Android returns the picked image before the screen is resumed, so dropUnlessResumed would ignore it.
      onGoToAddImage = { addImageNavKey -> backStack.add(addImageNavKey) },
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
    transition = { slideInUp() togetherWith fadeOut() },
    popTransition = { fadeIn() togetherWith fadeOut() },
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
      imagePagingSourceFactory = get<AreaImagePagingSourceFactory>(),
      addImagePicker = get<AddImagePicker>(),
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
