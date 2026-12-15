package io.openbeta.features.organization

import androidx.navigation3.scene.DialogSceneStrategy
import io.openbeta.navigation.Navigator
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.web.WebLauncher
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val organizationModule = module {
  navDestination<OrganizationDialog>(metadata = DialogSceneStrategy.dialog()) { navKey, _ -> navKey.Content() }

  viewModel<OrganizationViewModel> { parameters ->
    OrganizationViewModel(
      args = parameters.get<OrganizationScreenArgs>(),
      navigator = get<Navigator>(),
      webLauncher = get<WebLauncher>(),
      snackbarManager = get<SnackbarManager>(),
    )
  }
}
