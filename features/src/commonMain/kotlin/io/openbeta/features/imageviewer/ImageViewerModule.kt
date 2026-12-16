package io.openbeta.features.imageviewer

import androidx.compose.animation.togetherWith
import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.area.AreaImagePagingSourceFactory
import io.openbeta.data.climb.ClimbImagePagingSourceFactory
import io.openbeta.data.user.UserImagePagingSourceFactory
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.profile.ProfileNavKey
import io.openbeta.navigation.dropUnlessResumed
import io.openbeta.navigation.navDestination
import io.openbeta.ui.common.animation.defaultFadeIn
import io.openbeta.ui.common.animation.defaultFadeOut
import io.openbeta.ui.common.animation.fadeOut
import io.openbeta.ui.common.animation.scaleAndFadeIn
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val imageViewerModule = module {
  navDestination<ImageViewerNavKey>(
    transition = { scaleAndFadeIn() togetherWith defaultFadeOut() },
    popTransition = { defaultFadeIn() togetherWith fadeOut() },
  ) { navKey, backStack ->
    val navigator = ImageViewerNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
      onGoToArea = dropUnlessResumed { areaNavKey: AreaNavKey -> backStack.add(areaNavKey) },
      onGoToClimb = dropUnlessResumed { climbScreen: ClimbNavKey -> backStack.add(climbScreen) },
      onGoToProfile = dropUnlessResumed { userId: String -> backStack.add(ProfileNavKey(userId = userId)) },
    )
    val uiModel = koinInject<ImageViewerUiModel> {
      parametersOf(
        navKey,
        navigator,
      )
    }

    ImageViewerScreen(uiState = uiModel.produceState())
  }

  factory<ImageViewerUiModel> { parameters ->
    ImageViewerUiModel(
      navKey = parameters.get<ImageViewerNavKey>(),
      navigator = parameters.get<ImageViewerNavigator>(),
      areaImagePagingSourceFactory = get<AreaImagePagingSourceFactory>(),
      climbImagePagingSourceFactory = get<ClimbImagePagingSourceFactory>(),
      userImagePagingSourceFactory = get<UserImagePagingSourceFactory>(),
    )
  }
}
