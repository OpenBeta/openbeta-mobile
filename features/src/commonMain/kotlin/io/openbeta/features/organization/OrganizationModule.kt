package io.openbeta.features.organization

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.scene.DialogSceneStrategy
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.web.WebLauncher
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val organizationModule = module {
  navDestination<OrganizationNavKey>(metadata = DialogSceneStrategy.dialog()) { navKey, backStack ->
    val navigator = OrganizationNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
    )
    val uiModel = koinInject<OrganizationUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    OrganizationDialog(uiState = uiModel.produceState())
  }

  factory<OrganizationUiModel> { parameters ->
    OrganizationUiModel(
      navKey = parameters.get<OrganizationNavKey>(),
      navigator = parameters.get<OrganizationNavigator>(),
      webLauncher = get<WebLauncher>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
