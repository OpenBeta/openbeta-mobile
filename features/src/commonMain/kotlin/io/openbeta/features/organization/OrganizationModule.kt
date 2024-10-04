package io.openbeta.features.organization

import io.openbeta.navigation.Navigator
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val organizationModule = module {

  viewModel<OrganizationViewModel> { parameters ->
    OrganizationViewModel(
      args = parameters.get<OrganizationScreenArgs>(),
      navigator = get<Navigator>(),
    )
  }
}
