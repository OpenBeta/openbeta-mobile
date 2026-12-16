package io.openbeta.data.auth.remote

internal class FakeTokenApi : TokenApi {

  val tokenRequests = mutableListOf<TokenRequest>()
  val refreshRequests = mutableListOf<RefreshRequest>()

  var response = TokenResponse(
    accessToken = "access",
    refreshToken = "refresh",
    idToken = "id",
    tokenType = "Bearer",
    expiresIn = 3_600,
  )

  var error: Throwable? = null

  override suspend fun getToken(
    contentType: String,
    secret: String,
    body: TokenRequest,
  ): TokenResponse {
    tokenRequests += body
    error?.let { throw it }
    return response
  }

  override suspend fun refreshToken(
    contentType: String,
    secret: String,
    body: RefreshRequest,
  ): TokenResponse {
    refreshRequests += body
    error?.let { throw it }
    return response
  }
}
