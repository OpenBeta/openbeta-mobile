package io.openbeta.features.organization

import app.cash.turbine.test
import io.openbeta.features.organization.OrganizationUiAction.DismissRequest
import io.openbeta.features.organization.OrganizationUiAction.FacebookClick
import io.openbeta.features.organization.OrganizationUiAction.InstagramClick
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

class OrganizationUiModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val webLauncher = FakeWebLauncher()
  private val snackbarManager = SnackbarManager()
  private var goBackCount = 0
  private val uiModel = OrganizationUiModel(
    navKey = OrganizationNavKey(
      name = "Organization",
      websiteUrl = "https://organization.com",
      description = "Description",
      facebookUrl = "https://facebook.com/organization",
      instagramUrl = "https://instagram.com/organization",
    ),
    navigator = OrganizationNavigator(onGoBack = { goBackCount++ }),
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
  fun organizationIsShown() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val uiState = awaitItem()

      assertEquals(
        OrganizationUiState(
          name = "Organization",
          websiteUrl = "https://organization.com",
          description = "Description",
          facebookUrl = "https://facebook.com/organization",
          instagramUrl = "https://instagram.com/organization",
          onAction = uiState.onAction,
        ),
        uiState,
      )
    }
  }

  @Test
  fun dismissRequestGoesBack() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(DismissRequest)

      assertEquals(1, goBackCount)
    }
  }

  @Test
  fun facebookClickOpensFacebook() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(FacebookClick)

      assertEquals(listOf("https://facebook.com/organization"), webLauncher.openedUrls)
    }
  }

  @Test
  fun instagramClickOpensInstagram() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(InstagramClick)

      assertEquals(listOf("https://instagram.com/organization"), webLauncher.openedUrls)
    }
  }

  @Test
  fun openUrlErrorShowsSnackbar() = runTest(testDispatcher) {
    webLauncher.error = Error.AppNotFoundError

    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(FacebookClick)

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
    }
  }
}
