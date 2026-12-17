package io.openbeta.features.downloads

import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.area.AreaDownloadService
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.home.homeMenuPopTransition
import io.openbeta.features.home.homeMenuTransition
import io.openbeta.navigation.dropUnlessResumed
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val downloadsModule = module {
  navDestination<DownloadsNavKey>(
    transition = homeMenuTransition,
    popTransition = homeMenuPopTransition,
  ) { _, backStack ->
    val navigator = DownloadsNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
      onGoToArea = dropUnlessResumed { screen: AreaNavKey -> backStack.add(screen) },
    )
    val uiModel = koinInject<DownloadsUiModel> { parametersOf(navigator) }

    DownloadsScreen(uiState = uiModel.produceState())
  }

  factory<DownloadsUiModel> { parameters ->
    DownloadsUiModel(
      navigator = parameters.get<DownloadsNavigator>(),
      areaDownloadService = get<AreaDownloadService>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
