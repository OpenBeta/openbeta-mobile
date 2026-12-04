package io.openbeta.features.signin

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.auth.AuthenticationService
import io.openbeta.features.signin.SignInUiAction.BackClick
import io.openbeta.features.signin.SignInUiAction.CreateAccountClick
import io.openbeta.features.signin.SignInUiAction.PasswordVisibilityClick
import io.openbeta.features.signin.SignInUiAction.SignInClick
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.web.WebLauncher
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.common_urls_open_beta
import openbeta.features.generated.resources.sign_in_screen_forbidden_error_message
import org.jetbrains.compose.resources.getString

internal class SignInViewModel(
  private val authenticationService: AuthenticationService,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
  private val webLauncher: WebLauncher,
) : ViewModel() {

  private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

  private val _viewState = MutableStateFlow(SignInViewState())
  val viewState = _viewState.asStateFlow()

  val emailState = TextFieldState()
  val passwordState = TextFieldState()

  init {
    observeEmailAndPassword()
  }

  fun onUiAction(action: SignInUiAction) {
    log.i { "Ui Action: $action" }
    when (action) {
      BackClick -> onBackClick()
      PasswordVisibilityClick -> onPasswordVisibilityClick()
      SignInClick -> onSignInClick()
      CreateAccountClick -> onCreateAccountClick()
    }
  }

  private fun observeEmailAndPassword() = combine(
    snapshotFlow { emailState.text.toString() },
    snapshotFlow { passwordState.text.toString() },
  ) { email, password ->
    _viewState.update { state ->
      val signInButtonEnabled = isSignInAllowed(
        email = email,
        password = password,
      )
      state.copy(
        signInButtonEnabled = signInButtonEnabled,
        error = "",
      )
    }
  }.launchIn(viewModelScope)

  private fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  private fun onPasswordVisibilityClick() = _viewState.update { state ->
    state.copy(
      showPassword = !state.showPassword,
    )
  }

  private fun onSignInClick() {
    _viewState.update { state ->
      state.copy(
        loading = true,
      )
    }
    signIn()
  }

  private fun signIn() = viewModelScope.launch {
    authenticationService.signIn(
      email = emailState.text.toString(),
      password = passwordState.text.toString(),
    ).onSuccess { onSignInSuccess() }
      .onFailure(::onSignInFailure)

    _viewState.update {
      it.copy(loading = false)
    }
  }

  private fun onSignInSuccess() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  @Suppress("detekt:ElseCaseInsteadOfExhaustiveWhen")
  private fun onSignInFailure(error: Error) = viewModelScope.launch {
    when (error) {
      is Error.HttpError.ForbiddenError -> showForbiddenError()
      is Error.Network -> showNetworkErrorSnackbar()
      else -> showGenericErrorSnackbar()
    }
  }

  private suspend fun showForbiddenError() = _viewState.update {
    it.copy(error = getString(Res.string.sign_in_screen_forbidden_error_message))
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

  private fun onCreateAccountClick() {
    viewModelScope.launch {
      val url = getString(Res.string.common_urls_open_beta)
      webLauncher.openUrl(url)
        .onFailure { showGenericErrorSnackbar() }
    }
  }
}
