package io.openbeta.data.testfixtures.auth

import com.github.michaelbull.result.Ok
import io.openbeta.data.auth.remote.PasskeyChallenge
import io.openbeta.data.auth.remote.Token
import io.openbeta.data.auth.remote.TokenService
import io.openbeta.util.common.result.ErrorOr

/**
 * [TokenService] that returns the same token for every request.
 */
class FakeTokenService : TokenService {

  /**
   * Result of every sign in.
   */
  var tokenResult: ErrorOr<Token> = Ok(
    Token(
      accessToken = "access",
      refreshToken = "refresh",
      idToken = "id",
    ),
  )

  /**
   * Result of every passkey challenge request.
   */
  var passkeyChallengeResult: ErrorOr<PasskeyChallenge> = Ok(
    PasskeyChallenge(
      session = "session",
      requestJson = "{}",
    ),
  )

  /**
   * Result of every token refresh.
   */
  var refreshResult: ErrorOr<Token?> = Ok(null)

  /**
   * Result of every token revocation.
   */
  var revokeResult: ErrorOr<Unit> = Ok(Unit)

  /**
   * Number of token revocations.
   */
  var revocations = 0
    private set

  /**
   * Username and password of every sign in.
   */
  val signIns = mutableListOf<Pair<String, String>>()

  /**
   * Session and response of every passkey sign in.
   */
  val passkeySignIns = mutableListOf<Pair<String, String>>()

  override suspend fun getToken(
    username: String,
    password: String,
  ): ErrorOr<Token> {
    signIns += username to password
    return tokenResult
  }

  override suspend fun getPasskeyChallenge(): ErrorOr<PasskeyChallenge> = passkeyChallengeResult

  override suspend fun getTokenWithPasskey(
    session: String,
    responseJson: String,
  ): ErrorOr<Token> {
    passkeySignIns += session to responseJson
    return tokenResult
  }

  override suspend fun refreshToken(): ErrorOr<Token?> = refreshResult

  override suspend fun revokeToken(): ErrorOr<Unit> {
    revocations++
    return revokeResult
  }
}
