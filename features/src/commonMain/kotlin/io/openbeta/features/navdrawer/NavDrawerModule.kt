package io.openbeta.features.navdrawer

import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.data.user.UserRepository
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.appstore.AppStoreLauncher
import io.openbeta.ui.common.email.EmailLauncher
import io.openbeta.ui.common.web.WebLauncher
import io.openbeta.util.common.version.VersionProvider
import org.koin.dsl.module

internal val navDrawerModule = module {
  factory<NavDrawerUiModel> { parameters ->
    NavDrawerUiModel(
      navigator = parameters.get<NavDrawerNavigator>(),
      userRepository = get<UserRepository>(),
      webLauncher = get<WebLauncher>(),
      appStoreLauncher = get<AppStoreLauncher>(),
      emailLauncher = get<EmailLauncher>(),
      snackbarManager = get<SnackbarManager>(),
      versionProvider = get<VersionProvider>(),
      featureFlagRepository = get<FeatureFlagRepository>(),
    )
  }
}
