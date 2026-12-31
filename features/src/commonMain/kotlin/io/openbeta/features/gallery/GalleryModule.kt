package io.openbeta.features.gallery

import androidx.compose.animation.togetherWith
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.NavKey
import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.user.UserImagePagingSourceFactory
import io.openbeta.data.user.UserRepository
import io.openbeta.features.addimage.AddImagePicker
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.imageviewer.ImageViewerNavKey
import io.openbeta.features.profile.ProfileNavKey
import io.openbeta.navigation.dropUnlessResumed
import io.openbeta.navigation.navDestination
import io.openbeta.navigation.navKey
import io.openbeta.ui.common.animation.fadeIn
import io.openbeta.ui.common.animation.fadeOut
import io.openbeta.ui.common.animation.slideInLeft
import io.openbeta.ui.common.animation.slideInRight
import io.openbeta.ui.common.animation.slideOutLeft
import io.openbeta.ui.common.animation.slideOutRight
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val galleryModule = module {
  navDestination<GalleryNavKey>(
    transition = {
      val exit = if (initialState.navKey.isGalleryParent()) slideOutLeft() else fadeOut()
      slideInLeft() togetherWith exit
    },
    popTransition = {
      val enter = if (targetState.navKey.isGalleryParent()) slideInRight() else fadeIn()
      enter togetherWith slideOutRight()
    },
  ) { navKey, backStack ->
    val navigator = GalleryNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
      // Android returns the picked image before the screen is resumed, so dropUnlessResumed would ignore it.
      onGoToAddImage = { addImageNavKey -> backStack.add(addImageNavKey) },
      onGoToImageViewer = dropUnlessResumed { imageViewerNavKey: ImageViewerNavKey ->
        backStack.add(imageViewerNavKey)
      },
    )
    val uiModel = koinInject<GalleryUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    GalleryScreen(uiState = uiModel.produceState())
  }

  factory<GalleryUiModel> { parameters ->
    GalleryUiModel(
      navKey = parameters.get<GalleryNavKey>(),
      navigator = parameters.get<GalleryNavigator>(),
      userRepository = get<UserRepository>(),
      areaImagePagingSourceFactory = get<AreaImagePagingSourceFactory>(),
      climbImagePagingSourceFactory = get<ClimbImagePagingSourceFactory>(),
      userImagePagingSourceFactory = get<UserImagePagingSourceFactory>(),
      addImagePicker = get<AddImagePicker>(),
    )
  }
}

private fun NavKey?.isGalleryParent() = this is AreaNavKey || this is ClimbNavKey || this is ProfileNavKey
