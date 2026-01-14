package io.openbeta.data.auth.remote

import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.Header
import de.jensklingenberg.ktorfit.http.POST

/**
 * API for direct communication with Auth0 for PKCE OAuth flow.
 */
internal interface Auth0Api {

  /**
   * Exchange authorization code for tokens using PKCE.
   */
  @POST("oauth/token")
  suspend fun exchangeCode(
    @Header("Content-Type")
    contentType: String = "application/json",
    @Body
    body: CodeExchangeRequest,
  ): TokenResponse

  /**
   * Refresh tokens using a refresh token.
   */
  @POST("oauth/token")
  suspend fun refreshToken(
    @Header("Content-Type")
    contentType: String = "application/json",
    @Body
    body: Auth0RefreshRequest,
  ): TokenResponse
}
