package io.openbeta.features.ticklist

import androidx.compose.animation.togetherWith
import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.tick.TickRepository
import io.openbeta.features.profile.ProfileNavKey
import io.openbeta.navigation.dropUnlessResumed
import io.openbeta.navigation.navDestination
import io.openbeta.ui.common.animation.defaultFadeIn
import io.openbeta.ui.common.animation.defaultFadeOut
import io.openbeta.ui.common.animation.fadeOut
import io.openbeta.ui.common.animation.scaleAndFadeIn
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val tickListModule = module {
  navDestination<TickListNavKey>(
    transition = { scaleAndFadeIn() togetherWith defaultFadeOut() },
    popTransition = { defaultFadeIn() togetherWith fadeOut() },
  ) { navKey, backStack ->
    val navigator = TickListNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
      onGoToProfile = dropUnlessResumed { userId: String -> backStack.add(ProfileNavKey(userId = userId)) },
    )
    val uiModel = koinInject<TickListUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    TickListScreen(uiState = uiModel.produceState())
  }

  factory<TickListUiModel> { parameters ->
    TickListUiModel(
      navKey = parameters.get<TickListNavKey>(),
      navigator = parameters.get<TickListNavigator>(),
      tickRepository = get<TickRepository>(),
    )
  }
}
