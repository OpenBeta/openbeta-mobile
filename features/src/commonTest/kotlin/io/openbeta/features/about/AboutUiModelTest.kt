package io.openbeta.features.about

import app.cash.turbine.test
import io.openbeta.features.about.AboutUiAction.BackClick
import io.openbeta.features.about.AboutUiAction.DiscordClick
import io.openbeta.features.about.AboutUiAction.DonateClick
import io.openbeta.features.about.AboutUiAction.GithubClick
import io.openbeta.features.about.AboutUiAction.InstagramClick
import io.openbeta.features.testfixtures.FakeWebLauncher
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.notification.snackbar.SnackbarEvent
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AboutUiModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val webLauncher = FakeWebLauncher()
  private val snackbarManager = SnackbarManager()
  private var goBackCount = 0
  private val uiModel = AboutUiModel(
    navigator = AboutNavigator(onGoBack = { goBackCount++ }),
    webLauncher = webLauncher,
    snackbarManager = snackbarManager,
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
  fun backClickGoesBack() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(BackClick)

      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun instagramClickOpensInstagram() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(InstagramClick)

      assertEquals(listOf("https://instagram.com/openbetaproject"), webLauncher.openedUrls)
    }
  }

  @Test
  fun discordClickOpensDiscord() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(DiscordClick)

      assertEquals(listOf("https://discord.com/invite/a6vuuTQxS8"), webLauncher.openedUrls)
    }
  }

  @Test
  fun githubClickOpensGithub() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(GithubClick)

      assertEquals(listOf("https://github.com/OpenBeta"), webLauncher.openedUrls)
    }
  }

  @Test
  fun donateClickOpensDonate() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(DonateClick)

      assertEquals(listOf("https://opencollective.com/openbeta"), webLauncher.openedUrls)
    }
  }

  @Test
  fun openUrlErrorShowsSnackbar() = runTest(testDispatcher) {
    webLauncher.error = Error.AppNotFoundError

    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(InstagramClick)

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
    }
  }
}
