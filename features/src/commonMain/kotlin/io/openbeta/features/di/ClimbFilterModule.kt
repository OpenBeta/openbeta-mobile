package io.openbeta.features.di

import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.climbfilter.ClimbFilterRepository
import io.openbeta.features.climbfilter.ClimbFilterBottomSheet
import io.openbeta.features.climbfilter.ClimbFilterNavKey
import io.openbeta.features.climbfilter.ClimbFilterNavigator
import io.openbeta.features.climbfilter.ClimbFilterUiModel
import io.openbeta.navigation.BottomSheetSceneStrategy
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val climbFilterModule = module {
  navDestination<ClimbFilterNavKey>(metadata = BottomSheetSceneStrategy.bottomSheet()) { navKey, backStack ->
    val navigator = ClimbFilterNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
    )
    val uiModel = koinInject<ClimbFilterUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    ClimbFilterBottomSheet(uiState = uiModel.produceState())
  }

  factory<ClimbFilterUiModel> { parameters ->
    ClimbFilterUiModel(
      navKey = parameters.get<ClimbFilterNavKey>(),
      navigator = parameters.get<ClimbFilterNavigator>(),
      climbFilterRepository = get<ClimbFilterRepository>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
