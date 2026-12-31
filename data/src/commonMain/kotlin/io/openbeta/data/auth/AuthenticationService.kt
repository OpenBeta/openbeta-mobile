package io.openbeta.data.auth

import io.openbeta.util.common.result.ErrorOr

/**
 * Service for signing in or out.
 */
interface AuthenticationService {

  /**
   * Signs the user in with [email] and [password].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun signIn(
    email: String,
    password: String,
  ): ErrorOr<Unit>

  /**
   * Requests a new challenge to sign with a passkey.
   *
   * @return an [ErrorOr] with the challenge.
   */
  suspend fun getPasskeyChallenge(): ErrorOr<PasskeyChallenge>

  /**
   * Signs the user in with a signed passkey challenge.
   *
   * @param session The [PasskeyChallenge.session] of the signed challenge.
   * @param responseJson WebAuthn authentication response as JSON.
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun signInWithPasskey(
    session: String,
    responseJson: String,
  ): ErrorOr<Unit>

  /**
   * Signs the user out, revokes their refresh token and deletes all tokens and user data.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun signOut(): ErrorOr<Unit>
}
