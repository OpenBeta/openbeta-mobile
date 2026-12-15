package io.openbeta.features.gallery

import androidx.compose.animation.togetherWith
import androidx.navigation3.runtime.NavKey
import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.user.UserImagePagingSourceFactory
import io.openbeta.data.user.UserRepository
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.profile.ProfileScreen
import io.openbeta.file.FilePickerController
import io.openbeta.navigation.Navigator
import io.openbeta.navigation.navDestination
import io.openbeta.navigation.navKey
import io.openbeta.ui.common.animation.defaultFadeIn
import io.openbeta.ui.common.animation.defaultFadeOut
import io.openbeta.ui.common.animation.slideInLeft
import io.openbeta.ui.common.animation.slideInRight
import io.openbeta.ui.common.animation.slideOutLeft
import io.openbeta.ui.common.animation.slideOutRight
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val galleryModule = module {
  navDestination<GalleryScreen>(
    transition = {
      val exit = if (initialState.navKey.isGalleryParent()) slideOutLeft() else defaultFadeOut()
      slideInLeft() togetherWith exit
    },
    popTransition = {
      val enter = if (targetState.navKey.isGalleryParent()) slideInRight() else defaultFadeIn()
      enter togetherWith slideOutRight()
    },
  ) { navKey, _ -> navKey.Content() }

  viewModel<GalleryViewModel> { parameters ->
    GalleryViewModel(
      args = parameters.get<GalleryScreenArgs>(),
      userRepository = get<UserRepository>(),
      areaImagePagingSourceFactory = get<AreaImagePagingSourceFactory>(),
      climbImagePagingSourceFactory = get<ClimbImagePagingSourceFactory>(),
      userImagePagingSourceFactory = get<UserImagePagingSourceFactory>(),
      imageUploadService = get<ImageUploadService>(),
      navigator = get<Navigator>(),
      filePickerController = get<FilePickerController>(),
    )
  }
}

private fun NavKey?.isGalleryParent() = this is AreaScreen || this is ClimbScreen || this is ProfileScreen
