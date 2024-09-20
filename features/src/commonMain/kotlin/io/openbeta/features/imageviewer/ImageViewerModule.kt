package io.openbeta.features.imageviewer

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val imageViewerModule = module {

  viewModel<ImageViewerViewModel> { parameters ->
    ImageViewerViewModel(
      args = parameters.get(),
      navigator = get(),
    )
  }
}
