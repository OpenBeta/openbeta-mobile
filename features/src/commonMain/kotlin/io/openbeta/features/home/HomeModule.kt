package io.openbeta.features.home

import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.features.about.AboutNavKey
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.bookmarks.BookmarksNavKey
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.logbook.LogbookNavKey
import io.openbeta.features.map.MapController
import io.openbeta.features.navdrawer.NavDrawerNavigator
import io.openbeta.features.navdrawer.NavDrawerUiModel
import io.openbeta.features.profile.ProfileNavKey
import io.openbeta.features.search.SearchNavigator
import io.openbeta.features.search.SearchUiModel
import io.openbeta.features.settings.SettingsNavKey
import io.openbeta.features.signin.SignInNavKey
import io.openbeta.location.LocationService
import io.openbeta.navigation.dropUnlessResumed
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.permissions.PermissionsService
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val homeModule = module {
  navDestination<HomeNavKey> { _, backStack ->
    val onGoToArea = dropUnlessResumed { areaNavKey: AreaNavKey -> backStack.add(areaNavKey) }
    val navigator = HomeNavigator(
      onGoToArea = onGoToArea,
    )
    val searchNavigator = SearchNavigator(
      onGoToArea = onGoToArea,
      onGoToClimb = dropUnlessResumed { climbNavKey: ClimbNavKey -> backStack.add(climbNavKey) },
    )
    val navDrawerNavigator = NavDrawerNavigator(
      onGoToLogbook = dropUnlessResumed { userId: String -> backStack.add(LogbookNavKey(userId = userId)) },
      onGoToProfile = dropUnlessResumed { userId: String -> backStack.add(ProfileNavKey(userId = userId)) },
      onGoToBookmarks = dropUnlessResumed { backStack.add(BookmarksNavKey) },
      onGoToSettings = dropUnlessResumed { backStack.add(SettingsNavKey) },
      onGoToSignIn = dropUnlessResumed { backStack.add(SignInNavKey) },
      onGoToAbout = dropUnlessResumed { backStack.add(AboutNavKey) },
    )
    val uiModel = koinInject<HomeUiModel> {
      parametersOf(
        navigator,
        searchNavigator,
        navDrawerNavigator,
      )
    }

    HomeScreen(uiState = uiModel.produceState())
  }

  factory<HomeUiModel> { parameters ->
    HomeUiModel(
      navigator = parameters.get<HomeNavigator>(),
      mapSettingsRepository = get<MapSettingsRepository>(),
      snackbarManager = get<SnackbarManager>(),
      permissionsService = get<PermissionsService>(),
      mapController = get<MapController>(),
      locationService = get<LocationService>(),
      searchUiModel = get<SearchUiModel> { parametersOf(parameters.get<SearchNavigator>()) },
      navDrawerUiModel = get<NavDrawerUiModel> { parametersOf(parameters.get<NavDrawerNavigator>()) },
    )
  }
}
