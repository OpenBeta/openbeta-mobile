package io.openbeta.data.auth.remote

import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.Header
import de.jensklingenberg.ktorfit.http.POST

/**
 * Auth0 api for authentication with a passkey.
 */
internal interface PasskeyApi {

  @POST("passkey/challenge")
  suspend fun getChallenge(
    @Header("Content-Type")
    contentType: String = "application/json",
    @Body
    body: PasskeyChallengeRequest = PasskeyChallengeRequest(),
  ): PasskeyChallengeResponse

  @POST("oauth/token")
  suspend fun getToken(
    @Header("Content-Type")
    contentType: String = "application/json",
    @Body
    body: PasskeyTokenRequest,
  ): TokenResponse
}
