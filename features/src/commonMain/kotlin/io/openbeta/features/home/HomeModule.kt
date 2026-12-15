package io.openbeta.features.home

import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.data.search.SearchHistoryRepository
import io.openbeta.data.search.SearchService
import io.openbeta.data.user.UserRepository
import io.openbeta.features.about.AboutNavKey
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.bookmarks.BookmarksNavKey
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.logbook.LogbookNavKey
import io.openbeta.features.map.MapController
import io.openbeta.features.profile.ProfileNavKey
import io.openbeta.features.settings.SettingsNavKey
import io.openbeta.features.signin.SignInNavKey
import io.openbeta.location.LocationService
import io.openbeta.navigation.dropUnlessResumed
import io.openbeta.navigation.navDestination
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.appstore.AppStoreLauncher
import io.openbeta.ui.common.email.EmailLauncher
import io.openbeta.ui.common.permissions.PermissionsService
import io.openbeta.ui.common.web.WebLauncher
import io.openbeta.util.common.version.VersionProvider
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val homeModule = module {
  navDestination<HomeNavKey> { _, backStack ->
    val navigator = HomeNavigator(
      onGoToArea = dropUnlessResumed { areaNavKey: AreaNavKey -> backStack.add(areaNavKey) },
      onGoToClimb = dropUnlessResumed { climbNavKey: ClimbNavKey -> backStack.add(climbNavKey) },
      onGoToLogbook = dropUnlessResumed { userId: String -> backStack.add(LogbookNavKey(userId = userId)) },
      onGoToProfile = dropUnlessResumed { userId: String -> backStack.add(ProfileNavKey(userId = userId)) },
      onGoToBookmarks = dropUnlessResumed { backStack.add(BookmarksNavKey) },
      onGoToSettings = dropUnlessResumed { backStack.add(SettingsNavKey) },
      onGoToSignIn = dropUnlessResumed { backStack.add(SignInNavKey) },
      onGoToAbout = dropUnlessResumed { backStack.add(AboutNavKey) },
    )
    val uiModel = koinInject<HomeUiModel> { parametersOf(navigator) }

    HomeScreen(uiState = uiModel.produceState())
  }

  factory<HomeUiModel> { parameters ->
    HomeUiModel(
      navigator = parameters.get<HomeNavigator>(),
      searchService = get<SearchService>(),
      searchHistoryRepository = get<SearchHistoryRepository>(),
      mapSettingsRepository = get<MapSettingsRepository>(),
      snackbarManager = get<SnackbarManager>(),
      permissionsService = get<PermissionsService>(),
      userRepository = get<UserRepository>(),
      webLauncher = get<WebLauncher>(),
      mapController = get<MapController>(),
      appStoreLauncher = get<AppStoreLauncher>(),
      emailLauncher = get<EmailLauncher>(),
      locationService = get<LocationService>(),
      versionProvider = get<VersionProvider>(),
    )
  }
}
