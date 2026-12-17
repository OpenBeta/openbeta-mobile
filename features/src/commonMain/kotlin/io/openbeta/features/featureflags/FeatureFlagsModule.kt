package io.openbeta.features.featureflags

import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.features.home.homeMenuPopTransition
import io.openbeta.features.home.homeMenuTransition
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val featureFlagsModule = module {
  navDestination<FeatureFlagsNavKey>(
    transition = homeMenuTransition,
    popTransition = homeMenuPopTransition,
  ) { _, backStack ->
    val navigator = FeatureFlagsNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
    )
    val uiModel = koinInject<FeatureFlagsUiModel> { parametersOf(navigator) }

    FeatureFlagsScreen(uiState = uiModel.produceState())
  }

  factory<FeatureFlagsUiModel> { parameters ->
    FeatureFlagsUiModel(
      navigator = parameters.get<FeatureFlagsNavigator>(),
      featureFlagRepository = get<FeatureFlagRepository>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
