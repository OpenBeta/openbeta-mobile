package io.openbeta.features.logbook

import io.openbeta.data.tick.TickRepository
import io.openbeta.data.user.UserRepository
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val logbookModule = module {

  viewModel<LogbookViewModel> { parameters ->
    LogbookViewModel(
      userId = parameters.get<String>(0),
      username = parameters.get<String?>(1),
      tickRepository = get<TickRepository>(),
      userRepository = get<UserRepository>(),
      navigator = get<Navigator>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
