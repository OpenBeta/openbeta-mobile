package io.openbeta.deeplink

import io.openbeta.data.auth.AuthenticationService
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess

/**
 * Handles OAuth authorization code callbacks.
 */
class AuthCallbackHandler(
  private val authenticationService: AuthenticationService,
) {

  /**
   * Handles an OAuth authorization code callback.
   *
   * @param code The authorization code received from the OAuth callback
   * @return true if the authentication was successful, false otherwise
   */
  suspend fun handleAuthCode(code: String): Boolean {
    log.i { "Auth callback received with code: ${code.take(10)}..." }

    var success = false
    authenticationService.completeSignIn(code)
      .onSuccess {
        log.i { "Authentication successful" }
        success = true
      }
      .onFailure { error ->
        log.e { "Authentication failed: $error" }
        success = false
      }

    return success
  }
}
