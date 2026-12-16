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
   * Signs the user out, revokes their refresh token and deletes all tokens and user data.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun signOut(): ErrorOr<Unit>
}
