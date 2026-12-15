package io.openbeta.features.signin

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.github.michaelbull.result.fold
import com.github.michaelbull.result.onErr
import io.openbeta.data.auth.AuthenticationService
import io.openbeta.features.signin.SignInUiAction.BackClick
import io.openbeta.features.signin.SignInUiAction.CreateAccountClick
import io.openbeta.features.signin.SignInUiAction.PasswordVisibilityClick
import io.openbeta.features.signin.SignInUiAction.SignInClick
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.ui.common.web.WebLauncher
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.common_urls_open_beta
import openbeta.features.generated.resources.sign_in_screen_forbidden_error_message
import org.jetbrains.compose.resources.getString

internal class SignInUiModel(
  private val navigator: SignInNavigator,
  private val authenticationService: AuthenticationService,
  private val snackbarManager: SnackbarManager,
  private val webLauncher: WebLauncher,
) : UiModel<SignInUiState> {

  private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

  @Composable
  override fun produceState(): SignInUiState {
    val scope = retainCoroutineScope()
    val emailState = retain { TextFieldState() }
    val passwordState = retain { TextFieldState() }
    var error by retain { mutableStateOf("") }
    var showPassword by retain { mutableStateOf(false) }
    var loading by retain { mutableStateOf(false) }

    LaunchedEffect(Unit) {
      snapshotFlow { emailState.text.toString() to passwordState.text.toString() }
        .drop(1)
        .collect { error = "" }
    }

    return SignInUiState(
      emailState = emailState,
      passwordState = passwordState,
      error = error,
      showPassword = showPassword,
      signInButtonEnabled = isSignInAllowed(
        email = emailState.text.toString(),
        password = passwordState.text.toString(),
      ),
      loading = loading,
      onAction = { action ->
        log.i { "Ui Action: $action" }

        scope.launch {
          when (action) {
            BackClick -> navigator.goBack()
            PasswordVisibilityClick -> showPassword = !showPassword
            SignInClick -> {
              loading = true
              signIn(
                email = emailState.text.toString(),
                password = passwordState.text.toString(),
              )?.let { signInError -> error = signInError }
              loading = false
            }
            CreateAccountClick -> openCreateAccount()
          }
        }
      },
    )
  }

  private suspend fun signIn(
    email: String,
    password: String,
  ): String? = authenticationService.signIn(
    email = email,
    password = password,
  ).fold(
    success = {
      navigator.goBack()
      null
    },
    failure = { error -> onSignInFailure(error) },
  )

  @Suppress("detekt:ElseCaseInsteadOfExhaustiveWhen")
  private suspend fun onSignInFailure(error: Error): String? {
    when (error) {
      is Error.HttpError.ForbiddenError -> return getString(Res.string.sign_in_screen_forbidden_error_message)
      is Error.Network -> showNetworkErrorSnackbar()
      else -> showGenericErrorSnackbar()
    }
    return null
  }

  private suspend fun openCreateAccount() {
    val url = getString(Res.string.common_urls_open_beta)
    webLauncher.openUrl(url)
      .onErr { showGenericErrorSnackbar() }
  }

  private suspend fun showGenericErrorSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }

  private suspend fun showNetworkErrorSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.common_network_error_message))
  }

  // The sign in button should only be enabled for a valid email and a non-empty password
  private fun isSignInAllowed(
    email: String,
    password: String,
  ) = email.isNotEmpty() && password.isNotEmpty() && emailRegex.matches(email)
}
