package io.openbeta.data.auth.remote

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

internal class FakePasskeyApi : PasskeyApi {

  val tokenRequests = mutableListOf<PasskeyTokenRequest>()

  var error: Throwable? = null

  override suspend fun getChallenge(
    contentType: String,
    body: PasskeyChallengeRequest,
  ): PasskeyChallengeResponse {
    error?.let { throw it }
    return PasskeyChallengeResponse(
      authSession = "session",
      publicKeyParams = JsonObject(mapOf("challenge" to JsonPrimitive("challenge"))),
    )
  }

  override suspend fun getToken(
    contentType: String,
    body: PasskeyTokenRequest,
  ): TokenResponse {
    tokenRequests += body
    error?.let { throw it }
    return TokenResponse(
      accessToken = "access",
      refreshToken = "refresh",
      idToken = "id",
      tokenType = "Bearer",
      expiresIn = 3_600,
    )
  }
}
