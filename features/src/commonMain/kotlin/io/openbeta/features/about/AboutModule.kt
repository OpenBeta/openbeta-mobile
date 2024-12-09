package io.openbeta.features.about

import io.openbeta.navigation.Navigator
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal val aboutModule = module {
  viewModel {
    AboutViewModel(
      navigator = get<Navigator>(),
    )
  }
}
