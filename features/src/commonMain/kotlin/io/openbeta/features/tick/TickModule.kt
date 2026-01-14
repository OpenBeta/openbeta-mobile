package io.openbeta.features.tick

import io.openbeta.data.tick.TickRepository
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val tickModule = module {
  viewModel<TickViewModel> { parameters ->
    TickViewModel(
      args = parameters.get<TickArgs>(),
      tickRepository = get<TickRepository>(),
      navigator = get<Navigator>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
