package io.openbeta.features.gallery

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val galleryModule = module {

  viewModel<GalleryViewModel> { parameters ->
    GalleryViewModel(
      args = parameters.get(),
      navigator = get(),
    )
  }
}
