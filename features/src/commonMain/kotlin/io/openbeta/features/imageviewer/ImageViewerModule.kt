package io.openbeta.features.imageviewer

import io.openbeta.data.media.ImageRepository
import io.openbeta.ui.common.snackbar.SnackbarManager
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val imageViewerModule = module {

  viewModel<ImageViewerViewModel> { parameters ->
    ImageViewerViewModel(
      args = parameters.get(),
      imageRepository = get<ImageRepository>(),
      navigator = get(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
