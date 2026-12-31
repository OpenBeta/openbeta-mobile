package io.openbeta.features.settings

import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.features.home.homeMenuPopTransition
import io.openbeta.features.home.homeMenuTransition
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val settingsModule = module {
  navDestination<SettingsNavKey>(
    transition = homeMenuTransition,
    popTransition = homeMenuPopTransition,
  ) { _, backStack ->
    val navigator = SettingsNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
    )
    val uiModel = koinInject<SettingsUiModel> { parametersOf(navigator) }

    SettingsScreen(uiState = uiModel.produceState())
  }

  factory<SettingsUiModel> { parameters ->
    SettingsUiModel(
      navigator = parameters.get<SettingsNavigator>(),
      settingsRepository = get<SettingsRepository>(),
      mapSettingsRepository = get<MapSettingsRepository>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
