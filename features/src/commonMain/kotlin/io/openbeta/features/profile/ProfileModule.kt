package io.openbeta.features.profile

import io.openbeta.data.auth.AuthenticationService
import io.openbeta.data.user.UserRepository
import io.openbeta.features.home.homeMenuPopTransition
import io.openbeta.features.home.homeMenuTransition
import io.openbeta.navigation.Navigator
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.share.ShareLauncher
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val profileModule = module {
  navDestination<ProfileScreen>(
    transition = homeMenuTransition,
    popTransition = homeMenuPopTransition,
  ) { navKey, _ -> navKey.Content() }

  viewModel<ProfileViewModel> { parameters ->
    ProfileViewModel(
      userId = parameters.get<String>(),
      userRepository = get<UserRepository>(),
      authenticationService = get<AuthenticationService>(),
      navigator = get<Navigator>(),
      snackbarManager = get<SnackbarManager>(),
      shareLauncher = get<ShareLauncher>(),
    )
  }
}
