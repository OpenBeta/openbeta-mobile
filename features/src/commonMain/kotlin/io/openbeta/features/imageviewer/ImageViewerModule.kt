package io.openbeta.features.imageviewer

import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.user.UserImagePagingSourceFactory
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val imageViewerModule = module {

  viewModel<ImageViewerViewModel> { parameters ->
    ImageViewerViewModel(
      args = parameters.get(),
      navigator = get(),
      areaImagePagingSourceFactory = get<AreaImagePagingSourceFactory>(),
      climbImagePagingSourceFactory = get<ClimbImagePagingSourceFactory>(),
      userImagePagingSourceFactory = get<UserImagePagingSourceFactory>(),
    )
  }
}
