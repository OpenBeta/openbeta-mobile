package io.openbeta.features.signin

import androidx.compose.animation.togetherWith
import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.auth.AuthenticationService
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.animation.fadeIn
import io.openbeta.ui.common.animation.fadeOut
import io.openbeta.ui.common.animation.scaleAndFadeIn
import io.openbeta.ui.common.web.WebLauncher
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val signInModule = module {
  navDestination<SignInNavKey>(
    transition = { scaleAndFadeIn() togetherWith fadeOut() },
    popTransition = { fadeIn() togetherWith fadeOut() },
  ) { _, backStack ->
    val navigator = SignInNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
    )
    val uiModel = koinInject<SignInUiModel> { parametersOf(navigator) }

    SignInScreen(uiState = uiModel.produceState())
  }

  factory<SignInUiModel> { parameters ->
    SignInUiModel(
      navigator = parameters.get<SignInNavigator>(),
      authenticationService = get<AuthenticationService>(),
      snackbarManager = get<SnackbarManager>(),
      webLauncher = get<WebLauncher>(),
    )
  }
}
