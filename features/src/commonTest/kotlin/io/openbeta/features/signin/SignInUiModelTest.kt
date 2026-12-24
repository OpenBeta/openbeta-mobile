package io.openbeta.features.signin

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import io.openbeta.features.signin.SignInUiAction.BackClick
import io.openbeta.features.signin.SignInUiAction.CreateAccountClick
import io.openbeta.features.signin.SignInUiAction.PasswordVisibilityClick
import io.openbeta.features.signin.SignInUiAction.SignInClick
import io.openbeta.features.testfixtures.FakeAuthenticationService
import io.openbeta.features.testfixtures.FakeAuthenticationService.SignIn
import io.openbeta.features.testfixtures.FakeWebLauncher
import io.openbeta.features.testfixtures.awaitState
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
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.sign_in_screen_forbidden_error_message
import org.jetbrains.compose.resources.StringResource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class SignInUiModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val authenticationService = FakeAuthenticationService()
  private val snackbarManager = SnackbarManager()
  private val webLauncher = FakeWebLauncher()
  private var goBackCount = 0
  private val uiModel = SignInUiModel(
    navigator = SignInNavigator(onGoBack = { goBackCount++ }),
    authenticationService = authenticationService,
    snackbarManager = snackbarManager,
    webLauncher = webLauncher,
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
  fun formStartsEmpty() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val uiState = awaitItem()

      assertEquals("", uiState.emailState.text.toString())
      assertEquals("", uiState.passwordState.text.toString())
      assertNull(uiState.error)
      assertFalse(uiState.showPassword)
      assertFalse(uiState.signInButtonEnabled)
      assertFalse(uiState.loading)
    }
  }

  @Test
  fun signInButtonIsOnlyEnabledForValidEmailAndPassword() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      val uiState = awaitItem()

      uiState.emailState.setTextAndPlaceCursorAtEnd("climber@openbeta.io")
      assertFalse(expectMostRecentItem().signInButtonEnabled)

      uiState.passwordState.setTextAndPlaceCursorAtEnd("password")
      assertTrue(expectMostRecentItem().signInButtonEnabled)

      uiState.emailState.setTextAndPlaceCursorAtEnd("climber")
      assertFalse(expectMostRecentItem().signInButtonEnabled)
    }
  }

  @Test
  fun passwordVisibilityClickTogglesPasswordVisibility() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(PasswordVisibilityClick)
      val visibleState = awaitItem()
      assertTrue(visibleState.showPassword)

      visibleState.onAction(PasswordVisibilityClick)
      assertFalse(awaitItem().showPassword)
    }
  }

  @Test
  fun signInClickSignsInAndGoesBack() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      enterCredentials().onAction(SignInClick)

      assertEquals(
        listOf(
          SignIn(
            email = "climber@openbeta.io",
            password = "password",
          ),
        ),
        authenticationService.signIns,
      )
      assertEquals(1, goBackCount)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun signingInShowsLoading() = runTest(testDispatcher) {
    authenticationService.signInDelay = 1.seconds

    uiModel.uiStates().test {
      enterCredentials().onAction(SignInClick)

      awaitState { it.loading }
      awaitState { !it.loading }
    }
  }

  @Test
  fun forbiddenErrorIsShownUntilCredentialsChange() = runTest(testDispatcher) {
    authenticationService.error = Error.HttpError.ForbiddenError

    uiModel.uiStates().test {
      enterCredentials().onAction(SignInClick)

      val errorState = awaitState {
        it.error == Res.string.sign_in_screen_forbidden_error_message && !it.loading
      }
      assertEquals(0, goBackCount)

      errorState.passwordState.setTextAndPlaceCursorAtEnd("other password")
      awaitState { it.error == null }
    }
  }

  @Test
  fun networkErrorShowsNetworkErrorSnackbar() = assertSnackbarAfterSignInError(
    error = Error.Network,
    message = Res.string.common_network_error_message,
  )

  @Test
  fun otherErrorShowsGenericErrorSnackbar() = assertSnackbarAfterSignInError(
    error = Error.HttpError.ServerError,
    message = Res.string.common_generic_error_message,
  )

  @Test
  fun createAccountClickOpensOpenBeta() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(CreateAccountClick)

      assertEquals(listOf("https://openbeta.io"), webLauncher.openedUrls)
    }
  }

  @Test
  fun createAccountErrorShowsSnackbar() = runTest(testDispatcher) {
    webLauncher.error = Error.AppNotFoundError

    uiModel.uiStates().test {
      val uiState = awaitItem()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(CreateAccountClick)

        assertEquals(SnackbarEvent(Res.string.common_generic_error_message), awaitItem())
      }
    }
  }

  @Test
  fun backClickGoesBack() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      awaitItem().onAction(BackClick)

      assertEquals(1, goBackCount)
    }
  }

  private fun assertSnackbarAfterSignInError(
    error: Error,
    message: StringResource,
  ) = runTest(testDispatcher) {
    authenticationService.error = error

    uiModel.uiStates().test {
      val uiState = enterCredentials()

      snackbarManager.snackbarEvents.test {
        uiState.onAction(SignInClick)

        assertEquals(SnackbarEvent(message), awaitItem())
      }
      assertEquals(0, goBackCount)
      cancelAndIgnoreRemainingEvents()
    }
  }

  private suspend fun ReceiveTurbine<SignInUiState>.enterCredentials(): SignInUiState {
    val uiState = awaitItem()
    uiState.emailState.setTextAndPlaceCursorAtEnd("climber@openbeta.io")
    uiState.passwordState.setTextAndPlaceCursorAtEnd("password")
    return awaitState { it.signInButtonEnabled }
  }
}
