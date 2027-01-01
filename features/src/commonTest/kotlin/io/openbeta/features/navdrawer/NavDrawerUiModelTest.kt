package io.openbeta.features.navdrawer

import app.cash.turbine.test
import io.openbeta.features.navdrawer.NavDrawerUiAction.AboutClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.BookmarksClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.DownloadsClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.FeatureFlagsClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.FeedbackClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.ForumsClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.LogBookClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.ProfileClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.RateAppClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.SettingsClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.SignInClick
import io.openbeta.features.navdrawer.NavDrawerUiAction.VersionClick
import io.openbeta.features.profile.ProfileNavKey
import io.openbeta.features.testfixtures.FakeAppStoreLauncher
import io.openbeta.features.testfixtures.FakeEmailLauncher
import io.openbeta.features.testfixtures.FakeEmailLauncher.Email
import io.openbeta.features.testfixtures.FakeFeatureFlagRepository
import io.openbeta.features.testfixtures.FakeUserRepository
import io.openbeta.features.testfixtures.FakeVersionProvider
import io.openbeta.features.testfixtures.FakeWebLauncher
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.features.testfixtures.user
import io.openbeta.notification.snackbar.SnackbarEvent
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_feedback_email_subject
import openbeta.features.generated.resources.common_generic_error_message
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NavDrawerUiModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val userRepository = FakeUserRepository()
  private val webLauncher = FakeWebLauncher()
  private val appStoreLauncher = FakeAppStoreLauncher()
  private val emailLauncher = FakeEmailLauncher()
  private val snackbarManager = SnackbarManager()
  private val featureFlagRepository = FakeFeatureFlagRepository()
  private val logbookUserIds = mutableListOf<String>()
  private val profileNavKeys = mutableListOf<ProfileNavKey>()
  private var goToBookmarksCount = 0
  private var goToDownloadsCount = 0
  private var goToSettingsCount = 0
  private var goToSignInCount = 0
  private var goToAboutCount = 0
  private var goToFeatureFlagsCount = 0
  private val uiModel = NavDrawerUiModel(
    navigator = NavDrawerNavigator(
      onGoToLogbook = { logbookUserIds += it },
      onGoToProfile = { profileNavKeys += it },
      onGoToBookmarks = { goToBookmarksCount++ },
      onGoToDownloads = { goToDownloadsCount++ },
      onGoToSettings = { goToSettingsCount++ },
      onGoToSignIn = { goToSignInCount++ },
      onGoToAbout = { goToAboutCount++ },
      onGoToFeatureFlags = { goToFeatureFlagsCount++ },
    ),
    userRepository = userRepository,
    webLauncher = webLauncher,
    appStoreLauncher = appStoreLauncher,
    emailLauncher = emailLauncher,
    snackbarManager = snackbarManager,
    versionProvider = FakeVersionProvider("1.2.3"),
    featureFlagRepository = featureFlagRepository,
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
  fun userIsNullWhenSignedOut() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertNull(awaitItem().user)
    }
  }

  @Test
  fun userIsShownWhenSignedIn() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem()

      userRepository.currentlyLoggedInUser.value = user()

      assertEquals(user(), awaitItem().user)
    }
  }

  @Test
  fun versionIsShown() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertEquals("1.2.3", awaitItem().version)
    }
  }

  @Test
  fun featureFlagsAreShownOnceUnlocked() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertFalse(awaitItem().showFeatureFlags)

      featureFlagRepository.featureFlagsUnlocked.value = true

      assertTrue(awaitItem().showFeatureFlags)
    }
  }

  @Test
  fun aboutClickGoesToAbout() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(AboutClick)

      assertEquals(1, goToAboutCount)
    }
  }

  @Test
  fun bookmarksClickGoesToBookmarks() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(BookmarksClick)

      assertEquals(1, goToBookmarksCount)
    }
  }

  @Test
  fun downloadsClickGoesToDownloads() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(DownloadsClick)

      assertEquals(1, goToDownloadsCount)
    }
  }

  @Test
  fun settingsClickGoesToSettings() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(SettingsClick)

      assertEquals(1, goToSettingsCount)
    }
  }

  @Test
  fun signInClickGoesToSignIn() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(SignInClick)

      assertEquals(1, goToSignInCount)
    }
  }

  @Test
  fun featureFlagsClickGoesToFeatureFlags() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(FeatureFlagsClick)

      assertEquals(1, goToFeatureFlagsCount)
    }
  }

  @Test
  fun logBookClickGoesToLogbookOfUser() = runTest(testDispatcher) {
    userRepository.currentlyLoggedInUser.value = user("user")

    uiModel.uiStates().test {
      awaitItem().onAction(LogBookClick)

      assertEquals(listOf("user"), logbookUserIds)
    }
  }

  @Test
  fun profileClickGoesToProfileOfUser() = runTest(testDispatcher) {
    userRepository.currentlyLoggedInUser.value = user("user").copy(profileImage = "https://image")

    uiModel.uiStates().test {
      awaitItem().onAction(ProfileClick)

      assertEquals(
        listOf(
          ProfileNavKey(
            userId = "user",
            name = "User",
            username = "username",
            profileImage = "https://image",
          ),
        ),
        profileNavKeys,
      )
    }
  }

  @Test
  fun forumsClickOpensForums() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(ForumsClick)

      assertEquals(listOf("https://community.openbeta.io"), webLauncher.openedUrls)
    }
  }

  @Test
  fun feedbackClickLaunchesEmail() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(FeedbackClick)

      assertEquals(
        listOf(
          Email(
            subject = Res.string.common_feedback_email_subject,
            recipient = "mobile@mail.openbeta.io",
          ),
        ),
        emailLauncher.emails,
      )
    }
  }

  @Test
  fun rateAppClickLaunchesAppStore() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(RateAppClick)

      assertEquals(1, appStoreLauncher.launchCount)
    }
  }

  @Test
  fun seventhVersionClickUnlocksFeatureFlags() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val uiState = awaitItem()

      repeat(6) { uiState.onAction(VersionClick) }
      assertFalse(featureFlagRepository.featureFlagsUnlocked.value)

      uiState.onAction(VersionClick)
      assertTrue(awaitItem().showFeatureFlags)
    }
  }

  @Test
  fun forumsErrorShowsSnackbar() = runTest(testDispatcher) {
    webLauncher.error = Error.AppNotFoundError

    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(ForumsClick)

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
    }
  }

  @Test
  fun feedbackErrorShowsSnackbar() = runTest(testDispatcher) {
    emailLauncher.error = Error.AppNotFoundError

    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(FeedbackClick)

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
    }
  }

  @Test
  fun unlockFeatureFlagsErrorShowsSnackbar() = runTest(testDispatcher) {
    featureFlagRepository.writeError = Error.DbError.WriteError

    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        repeat(7) { uiState.onAction(VersionClick) }

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
    }
  }
}
