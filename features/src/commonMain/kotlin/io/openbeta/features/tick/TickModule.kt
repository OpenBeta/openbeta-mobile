package io.openbeta.features.tick

import androidx.compose.animation.togetherWith
import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.tick.TickRepository
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.animation.defaultFadeIn
import io.openbeta.ui.common.animation.defaultFadeOut
import io.openbeta.ui.common.animation.fadeOut
import io.openbeta.ui.common.animation.slideInUp
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val tickModule = module {
  navDestination<TickNavKey>(
    transition = { slideInUp() togetherWith defaultFadeOut() },
    popTransition = { defaultFadeIn() togetherWith fadeOut() },
  ) { navKey, backStack ->
    val navigator = TickNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
    )
    val uiModel = koinInject<TickUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    TickDialog(uiState = uiModel.produceState())
  }

  factory<TickUiModel> { parameters ->
    TickUiModel(
      navKey = parameters.get<TickNavKey>(),
      navigator = parameters.get<TickNavigator>(),
      tickRepository = get<TickRepository>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
