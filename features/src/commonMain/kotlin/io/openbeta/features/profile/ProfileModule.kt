package io.openbeta.features.profile

import io.openbeta.data.auth.AuthenticationService
import io.openbeta.data.user.UserRepository
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val profileModule = module {

  viewModel<ProfileViewModel> { parameters ->
    ProfileViewModel(
      userId = parameters.get<String>(0),
      username = parameters.get<String>(1),
      userRepository = get<UserRepository>(),
      authenticationService = get<AuthenticationService>(),
      navigator = get<Navigator>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
