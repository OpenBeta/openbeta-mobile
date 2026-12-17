package io.openbeta.features.home

import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.features.about.AboutNavKey
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.bookmarks.BookmarksNavKey
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.downloads.DownloadsNavKey
import io.openbeta.features.featureflags.FeatureFlagsNavKey
import io.openbeta.features.logbook.LogbookNavKey
import io.openbeta.features.map.CragMapNavigator
import io.openbeta.features.map.CragMapUiModel
import io.openbeta.features.navdrawer.NavDrawerNavigator
import io.openbeta.features.navdrawer.NavDrawerUiModel
import io.openbeta.features.profile.ProfileNavKey
import io.openbeta.features.search.SearchNavigator
import io.openbeta.features.search.SearchUiModel
import io.openbeta.features.settings.SettingsNavKey
import io.openbeta.features.signin.SignInNavKey
import io.openbeta.navigation.dropUnlessResumed
import io.openbeta.navigation.navDestination
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val homeModule = module {
  navDestination<HomeNavKey> { _, backStack ->
    val onGoToArea = dropUnlessResumed { areaNavKey: AreaNavKey -> backStack.add(areaNavKey) }
    val searchNavigator = SearchNavigator(
      onGoToArea = onGoToArea,
      onGoToClimb = dropUnlessResumed { climbNavKey: ClimbNavKey -> backStack.add(climbNavKey) },
    )
    val cragMapNavigator = CragMapNavigator(
      onGoToArea = onGoToArea,
    )
    val navDrawerNavigator = NavDrawerNavigator(
      onGoToLogbook = dropUnlessResumed { userId: String -> backStack.add(LogbookNavKey(userId = userId)) },
      onGoToProfile = dropUnlessResumed { userId: String -> backStack.add(ProfileNavKey(userId = userId)) },
      onGoToBookmarks = dropUnlessResumed { backStack.add(BookmarksNavKey) },
      onGoToDownloads = dropUnlessResumed { backStack.add(DownloadsNavKey) },
      onGoToSettings = dropUnlessResumed { backStack.add(SettingsNavKey) },
      onGoToSignIn = dropUnlessResumed { backStack.add(SignInNavKey) },
      onGoToAbout = dropUnlessResumed { backStack.add(AboutNavKey) },
      onGoToFeatureFlags = dropUnlessResumed { backStack.add(FeatureFlagsNavKey) },
    )
    val uiModel = koinInject<HomeUiModel> {
      parametersOf(
        searchNavigator,
        cragMapNavigator,
        navDrawerNavigator,
      )
    }

    HomeScreen(uiState = uiModel.produceState())
  }

  factory<HomeUiModel> { parameters ->
    HomeUiModel(
      searchUiModel = get<SearchUiModel> { parametersOf(parameters.get<SearchNavigator>()) },
      cragMapUiModel = get<CragMapUiModel> { parametersOf(parameters.get<CragMapNavigator>()) },
      navDrawerUiModel = get<NavDrawerUiModel> { parametersOf(parameters.get<NavDrawerNavigator>()) },
    )
  }
}
