package io.openbeta.features.imageviewer

import org.koin.dsl.module

internal val imageViewerModule = module {

  factory<ImageViewerScreenModel> { parameters ->
    ImageViewerScreenModel(
      args = parameters.get(),
      navigator = get(),
    )
  }
}
