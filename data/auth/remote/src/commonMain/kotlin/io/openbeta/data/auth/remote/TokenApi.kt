package io.openbeta.data.auth.remote

import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.Header
import de.jensklingenberg.ktorfit.http.POST

/**
 * Api for authentication and refreshing of tokens.
 */
internal interface TokenApi {

  @POST("api/mobile/login")
  suspend fun getToken(
    @Header("Content-Type")
    contentType: String = "application/json",
    @Header("Secret")
    secret: String = BuildKonfig.AUTH_SECRET,
    @Body
    body: TokenRequest,
  ): TokenResponse

  @POST("api/mobile/refreshToken")
  suspend fun refreshToken(
    @Header("Content-Type")
    contentType: String = "application/json",
    @Header("Secret")
    secret: String = BuildKonfig.AUTH_SECRET,
    @Body
    body: RefreshRequest,
  ): TokenResponse
}
