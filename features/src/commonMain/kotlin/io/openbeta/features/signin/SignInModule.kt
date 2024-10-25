package io.openbeta.features.signin

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val signInModule = module {

  viewModelOf(::SignInViewModel)
}
