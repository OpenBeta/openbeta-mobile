package io.openbeta.features.tick

import androidx.compose.animation.togetherWith
import io.openbeta.data.tick.TickRepository
import io.openbeta.navigation.Navigator
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.animation.defaultFadeIn
import io.openbeta.ui.common.animation.defaultFadeOut
import io.openbeta.ui.common.animation.fadeOut
import io.openbeta.ui.common.animation.slideInUp
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val tickModule = module {
  navDestination<TickDialog>(
    transition = { slideInUp() togetherWith defaultFadeOut() },
    popTransition = { defaultFadeIn() togetherWith fadeOut() },
  ) { navKey, _ -> navKey.Content() }

  viewModel<TickViewModel> { parameters ->
    TickViewModel(
      args = parameters.get<TickArgs>(),
      tickRepository = get<TickRepository>(),
      navigator = get<Navigator>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
