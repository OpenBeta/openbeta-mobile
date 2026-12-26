package io.openbeta.features.home

import app.cash.turbine.test
import io.openbeta.data.search.SearchResults
import io.openbeta.features.map.CragMapNavigator
import io.openbeta.features.map.CragMapUiModel
import io.openbeta.features.map.MapController
import io.openbeta.features.navdrawer.NavDrawerNavigator
import io.openbeta.features.navdrawer.NavDrawerUiModel
import io.openbeta.features.search.SearchContent
import io.openbeta.features.search.SearchNavigator
import io.openbeta.features.search.SearchUiModel
import io.openbeta.features.testfixtures.FakeAppStoreLauncher
import io.openbeta.features.testfixtures.FakeEmailLauncher
import io.openbeta.features.testfixtures.FakeFeatureFlagRepository
import io.openbeta.features.testfixtures.FakeLocationService
import io.openbeta.features.testfixtures.FakeMapSettingsRepository
import io.openbeta.features.testfixtures.FakeNetworkMonitor
import io.openbeta.features.testfixtures.FakePermissionsService
import io.openbeta.features.testfixtures.FakeSearchHistoryRepository
import io.openbeta.features.testfixtures.FakeSearchService
import io.openbeta.features.testfixtures.FakeSettingsRepository
import io.openbeta.features.testfixtures.FakeUserRepository
import io.openbeta.features.testfixtures.FakeVersionProvider
import io.openbeta.features.testfixtures.FakeWebLauncher
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.features.testfixtures.user
import io.openbeta.notification.snackbar.SnackbarManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HomeUiModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val mapSettingsRepository = FakeMapSettingsRepository()
  private val userRepository = FakeUserRepository()
  private val uiModel = HomeUiModel(
    searchUiModel = SearchUiModel(
      navigator = SearchNavigator(
        onGoToArea = {},
        onGoToClimb = {},
      ),
      searchService = FakeSearchService(
        SearchResults(
          areaSearchResults = emptyList(),
          climbSearchResults = emptyList(),
        ),
      ),
      searchHistoryRepository = FakeSearchHistoryRepository(listOf("eldorado")),
      networkMonitor = FakeNetworkMonitor(),
    ),
    cragMapUiModel = CragMapUiModel(
      navigator = CragMapNavigator(onGoToArea = {}),
      mapSettingsRepository = mapSettingsRepository,
      settingsRepository = FakeSettingsRepository(),
      snackbarManager = SnackbarManager(),
      permissionsService = FakePermissionsService().apply { locationPermissionDenied = true },
      mapController = MapController(),
      locationService = FakeLocationService(),
    ),
    navDrawerUiModel = NavDrawerUiModel(
      navigator = NavDrawerNavigator(
        onGoToLogbook = {},
        onGoToProfile = {},
        onGoToBookmarks = {},
        onGoToDownloads = {},
        onGoToSettings = {},
        onGoToSignIn = {},
        onGoToAbout = {},
        onGoToFeatureFlags = {},
      ),
      userRepository = userRepository,
      webLauncher = FakeWebLauncher(),
      appStoreLauncher = FakeAppStoreLauncher(),
      emailLauncher = FakeEmailLauncher(),
      snackbarManager = SnackbarManager(),
      versionProvider = FakeVersionProvider("1.0.0"),
      featureFlagRepository = FakeFeatureFlagRepository(),
    ),
  )

  @BeforeTest
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @AfterTest
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun searchMapAndNavDrawerStatesAreCombined() = runTest(testDispatcher) {
    mapSettingsRepository.satelliteEnabled.value = true
    userRepository.currentlyLoggedInUser.value = user()

    uiModel.uiStates().test {
      val uiState = awaitItem()

      assertEquals(SearchContent.ShowingHistory(listOf("eldorado")), uiState.search.content)
      assertTrue(uiState.map.satelliteEnabled)
      assertEquals(user(), uiState.navDrawer.user)
      assertEquals("1.0.0", uiState.navDrawer.version)
    }
  }
}
