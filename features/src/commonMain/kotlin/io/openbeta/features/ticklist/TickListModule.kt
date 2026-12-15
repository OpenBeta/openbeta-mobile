package io.openbeta.features.ticklist

import androidx.compose.animation.togetherWith
import io.openbeta.data.tick.TickRepository
import io.openbeta.navigation.Navigator
import io.openbeta.navigation.navDestination
import io.openbeta.ui.common.animation.defaultFadeIn
import io.openbeta.ui.common.animation.defaultFadeOut
import io.openbeta.ui.common.animation.fadeOut
import io.openbeta.ui.common.animation.scaleAndFadeIn
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val tickListModule = module {
  navDestination<TickListScreen>(
    transition = { scaleAndFadeIn() togetherWith defaultFadeOut() },
    popTransition = { defaultFadeIn() togetherWith fadeOut() },
  ) { navKey, _ -> navKey.Content() }

  viewModel<TickListViewModel> { parameters ->
    TickListViewModel(
      climbId = parameters.get<String>(),
      tickRepository = get<TickRepository>(),
      navigator = get<Navigator>(),
    )
  }
}
