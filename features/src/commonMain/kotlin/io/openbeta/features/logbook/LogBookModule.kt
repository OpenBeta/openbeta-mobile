package io.openbeta.features.logbook

import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.tick.TickRepository
import io.openbeta.data.user.UserRepository
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.home.homeMenuPopTransition
import io.openbeta.features.home.homeMenuTransition
import io.openbeta.features.tick.TickNavKey
import io.openbeta.navigation.dropUnlessResumed
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val logbookModule = module {
  navDestination<LogbookNavKey>(
    transition = homeMenuTransition,
    popTransition = homeMenuPopTransition,
  ) { navKey, backStack ->
    val navigator = LogbookNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
      onGoToClimb = dropUnlessResumed { climbId: String -> backStack.add(ClimbNavKey(id = climbId)) },
      onGoToTick = dropUnlessResumed { tickNavKey: TickNavKey -> backStack.add(tickNavKey) },
    )
    val uiModel = koinInject<LogbookUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    LogbookScreen(uiState = uiModel.produceState())
  }

  factory<LogbookUiModel> { parameters ->
    LogbookUiModel(
      navKey = parameters.get<LogbookNavKey>(),
      navigator = parameters.get<LogbookNavigator>(),
      tickRepository = get<TickRepository>(),
      userRepository = get<UserRepository>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
