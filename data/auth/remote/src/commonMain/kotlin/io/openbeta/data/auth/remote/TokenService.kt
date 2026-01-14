package io.openbeta.data.auth.remote

import io.openbeta.util.common.result.Result

/**
 * Service get or refresh tokens
 */
interface TokenService {

  /**
   * Generates a PKCE pair and returns the authorization URL to open in a browser.
   * The code verifier is stored internally for later use in [exchangeCodeForToken].
   */
  suspend fun startAuthFlow(): String

  /**
   * Exchanges an authorization code for tokens using PKCE.
   * Uses the code verifier stored from [startAuthFlow].
   *
   * @param code The authorization code received from the OAuth callback
   * @return a [Result] with the token if successful
   */
  suspend fun exchangeCodeForToken(code: String): Result<Token>

  /**
   * Refreshes the access token and saves the refreshed token in storage.
   *
   * @return a [Result] with the refreshed token, or returns a [Result] with null if there is no saved token to refresh
   * with.
   */
  suspend fun refreshToken(): Result<Token?>
}
