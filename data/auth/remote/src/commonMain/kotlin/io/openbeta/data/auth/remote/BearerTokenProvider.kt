package io.openbeta.data.auth.remote

import com.github.michaelbull.result.get
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.openbeta.data.auth.local.TokensDataSource

internal class BearerTokenProvider(
  private val tokensDataSource: TokensDataSource,
  private val tokenService: TokenService,
) {

  suspend fun loadTokens(): BearerTokens? {
    val accessToken = tokensDataSource.getAccessToken()
    val refreshToken = tokensDataSource.getRefreshToken()

    if (accessToken.isNullOrEmpty() || refreshToken.isNullOrEmpty()) return null

    return BearerTokens(
      accessToken = accessToken,
      refreshToken = refreshToken,
    )
  }

  suspend fun refreshTokens() = tokenService.refreshToken()
    .get()
    ?.toBearerTokens()
}
