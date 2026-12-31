package io.openbeta.data.auth.remote

import io.openbeta.util.common.result.ErrorOr

/**
 * Service to get, refresh or revoke tokens.
 */
interface TokenService {

  /**
   * Authenticate with username and password and return the token. This saves the resulting token in storage.
   *
   * @return an [ErrorOr] with the token.
   */
  suspend fun getToken(
    username: String,
    password: String,
  ): ErrorOr<Token>

  /**
   * Requests a new challenge to sign with a passkey.
   *
   * @return an [ErrorOr] with the challenge.
   */
  suspend fun getPasskeyChallenge(): ErrorOr<PasskeyChallenge>

  /**
   * Authenticate with a signed passkey challenge and return the token. This saves the resulting token in storage.
   *
   * @param session The [PasskeyChallenge.session] of the signed challenge.
   * @param responseJson WebAuthn authentication response as JSON.
   * @return an [ErrorOr] with the token.
   */
  suspend fun getTokenWithPasskey(
    session: String,
    responseJson: String,
  ): ErrorOr<Token>

  /**
   * Refreshes the access token and saves the refreshed token in storage.
   *
   * @return an [ErrorOr] with the refreshed token, or with null if there is no saved token to refresh.
   */
  suspend fun refreshToken(): ErrorOr<Token?>

  /**
   * Revokes the saved refresh token so it can no longer be used to get new tokens.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun revokeToken(): ErrorOr<Unit>
}
