package io.openbeta.features.signin

import androidx.compose.animation.togetherWith
import io.openbeta.navigation.navDestination
import io.openbeta.ui.common.animation.defaultFadeIn
import io.openbeta.ui.common.animation.defaultFadeOut
import io.openbeta.ui.common.animation.fadeOut
import io.openbeta.ui.common.animation.scaleAndFadeIn
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val signInModule = module {
  navDestination<SignInScreen>(
    transition = { scaleAndFadeIn() togetherWith defaultFadeOut() },
    popTransition = { defaultFadeIn() togetherWith fadeOut() },
  )

  viewModelOf(::SignInViewModel)
}
