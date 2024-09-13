package io.openbeta.features.gallery

import org.koin.dsl.module

internal val galleryModule = module {

  factory<GalleryScreenModel> { parameters ->
    GalleryScreenModel(
      args = parameters.get(),
      navigator = get(),
    )
  }
}
