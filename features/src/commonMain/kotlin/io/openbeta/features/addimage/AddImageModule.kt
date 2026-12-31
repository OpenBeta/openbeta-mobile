package io.openbeta.features.addimage

import androidx.compose.animation.togetherWith
import io.openbeta.data.media.ImageUploadService
import io.openbeta.file.FilePickerController
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.animation.fadeIn
import io.openbeta.ui.common.animation.fadeOut
import io.openbeta.ui.common.animation.scaleAndFadeIn
import io.openbeta.util.coroutines.di.IoContext
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext

internal val addImageModule = module {
  navDestination<AddImageNavKey>(
    transition = { scaleAndFadeIn() togetherWith fadeOut() },
    popTransition = { fadeIn() togetherWith fadeOut() },
  ) { navKey, backStack ->
    val navigator = AddImageNavigator(
      // The screen may not be resumed yet when loading the image fails, so dropUnlessResumed could ignore going back.
      onGoBack = { backStack.remove(navKey) },
    )
    val uiModel = koinInject<AddImageUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    AddImageScreen(uiState = uiModel.produceState())
  }

  single<AddImagePicker> { AddImagePicker(filePickerController = get<FilePickerController>()) }

  factory<AddImageUiModel> { parameters ->
    AddImageUiModel(
      navKey = parameters.get<AddImageNavKey>(),
      navigator = parameters.get<AddImageNavigator>(),
      addImagePicker = get<AddImagePicker>(),
      imageUploadService = get<ImageUploadService>(),
      snackbarManager = get<SnackbarManager>(),
      ioContext = get<CoroutineContext>(IoContext),
    )
  }
}
