package io.openbeta.data.auth

import io.openbeta.util.common.result.Result

/**
 * Service for signing in or out.
 */
interface AuthenticationService {

  /**
   * Starts the OAuth PKCE flow and returns the authorization URL to open in a browser.
   */
  suspend fun startSignIn(): String

  /**
   * Completes the OAuth PKCE flow by exchanging the authorization code for tokens.
   *
   * @param code The authorization code received from the OAuth callback
   */
  suspend fun completeSignIn(code: String): Result<Unit>

  /**
   * Signs the user out and deletes all tokens and user data.
   */
  suspend fun signOut(): Result<Unit>
}
