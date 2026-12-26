package io.openbeta.features.home

import androidx.compose.animation.togetherWith
import io.openbeta.navigation.NavTransitionSpec
import io.openbeta.navigation.navKey
import io.openbeta.ui.common.animation.fadeIn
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
    scaleAndFadeIn() togetherWith fadeOut()
  }
}

internal val homeMenuPopTransition: NavTransitionSpec = {
  if (targetState.navKey is HomeNavKey) {
    slideInLeft() togetherWith slideOutLeft()
  } else {
    fadeIn() togetherWith fadeOut()
  }
}
