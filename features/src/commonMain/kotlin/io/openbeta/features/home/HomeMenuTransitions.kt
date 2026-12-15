package io.openbeta.features.home

import androidx.compose.animation.togetherWith
import io.openbeta.navigation.NavTransitionSpec
import io.openbeta.navigation.navKey
import io.openbeta.ui.common.animation.defaultFadeIn
import io.openbeta.ui.common.animation.defaultFadeOut
import io.openbeta.ui.common.animation.fadeOut
import io.openbeta.ui.common.animation.scaleAndFadeIn
import io.openbeta.ui.common.animation.slideInLeft
import io.openbeta.ui.common.animation.slideInRight
import io.openbeta.ui.common.animation.slideOutLeft
import io.openbeta.ui.common.animation.slideOutRight

internal val homeMenuTransition: NavTransitionSpec = {
  if (initialState.navKey is HomeNavKey) {
    slideInRight() togetherWith slideOutRight()
  } else {
    scaleAndFadeIn() togetherWith defaultFadeOut()
  }
}

internal val homeMenuPopTransition: NavTransitionSpec = {
  if (targetState.navKey is HomeNavKey) {
    slideInLeft() togetherWith slideOutLeft()
  } else {
    defaultFadeIn() togetherWith fadeOut()
  }
}
