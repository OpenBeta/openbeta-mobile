package io.openbeta.features.signin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.auth.AuthenticationService
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.web.WebLauncher
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import org.jetbrains.compose.resources.getString

internal class SignInViewModel(
  private val authenticationService: AuthenticationService,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
  private val webLauncher: WebLauncher,
) : ViewModel(), SignInActionHandler {

  private val _viewState = MutableStateFlow(SignInViewState())
  val viewState = _viewState.asStateFlow()

  override fun onBackClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  override fun onSignInClick() {
    viewModelScope.launch {
      // Start OAuth PKCE flow - opens browser to Auth0 login page
      val authUrl = authenticationService.startSignIn()
      webLauncher.openUrl(authUrl)
    }
  }

  /**
   * Called when the OAuth callback is received with an authorization code.
   * This is triggered by the deep link handler.
   */
  fun handleAuthCallback(code: String) {
    _viewState.update { it.copy(loading = true) }

    viewModelScope.launch {
      authenticationService.completeSignIn(code)
        .onSuccess { onSignInSuccess() }
        .onFailure(::onSignInFailure)

      _viewState.update { it.copy(loading = false) }
    }
  }

  private fun onSignInSuccess() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  private fun onSignInFailure(error: Error) = viewModelScope.launch {
    when (error) {
      is Error.Network -> showNetworkErrorSnackbar()
      else -> showGenericErrorSnackbar()
    }
  }

  private suspend fun showGenericErrorSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
  }

  private suspend fun showNetworkErrorSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.common_network_error_message))
  }
}
