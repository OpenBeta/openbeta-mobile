package io.openbeta.features.gallery

import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.user.UserImagePagingSourceFactory
import io.openbeta.data.user.UserRepository
import io.openbeta.file.FilePickerController
import io.openbeta.navigation.Navigator
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val galleryModule = module {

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
