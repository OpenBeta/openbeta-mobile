package io.openbeta.data.auth.remote

import io.openbeta.util.common.result.Result

/**
 * Service get or refresh tokens.
 */
interface TokenService {

  /**
   * Authenticate with username and password and return the token. This saves the resulting token in storage.
   */
  suspend fun getToken(
    username: String,
    password: String,
  ): Result<Token>

  /**
   * Refreshes the access token and saves the refreshed token in storage.
   *
   * @return a [Result] with the refreshed token, or returns a [Result] with null if there is no saved token to refresh.
   * with.
   */
  suspend fun refreshToken(): Result<Token?>
}
