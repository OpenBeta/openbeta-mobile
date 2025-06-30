package io.openbeta.features.gallery

import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val galleryModule = module {

  viewModel<GalleryViewModel> { parameters ->
    GalleryViewModel(
      args = parameters.get(),
      navigator = get(),
      areaImagePagingSourceFactory = get<AreaImagePagingSourceFactory>(),
      climbImagePagingSourceFactory = get<ClimbImagePagingSourceFactory>(),
    )
  }
}
