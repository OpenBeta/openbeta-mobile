package io.openbeta.features.about

import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.features.home.homeMenuPopTransition
import io.openbeta.features.home.homeMenuTransition
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.web.WebLauncher
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val aboutModule = module {
  navDestination<AboutNavKey>(
    transition = homeMenuTransition,
    popTransition = homeMenuPopTransition,
  ) { _, backStack ->
    val navigator = AboutNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
    )
    val uiModel = koinInject<AboutUiModel> { parametersOf(navigator) }

    AboutScreen(uiState = uiModel.produceState())
  }

  factory<AboutUiModel> { parameters ->
    AboutUiModel(
      navigator = parameters.get<AboutNavigator>(),
      webLauncher = get<WebLauncher>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
