package io.openbeta.data.auth

import io.openbeta.util.common.result.ErrorOr

/**
 * Service for signing in or out.
 */
interface AuthenticationService {

  /**
   * Signs the user in with [email] and [password].
   */
  suspend fun signIn(
    email: String,
    password: String,
  ): ErrorOr<Unit>

  /**
   * Signs the user out and deletes all tokens and user data.
   */
  suspend fun signOut(): ErrorOr<Unit>
}
