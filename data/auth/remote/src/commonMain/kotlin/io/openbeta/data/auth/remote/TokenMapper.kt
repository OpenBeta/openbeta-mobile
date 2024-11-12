package io.openbeta.data.auth.remote

import io.ktor.client.plugins.auth.providers.BearerTokens

internal fun TokenResponse.toToken() = Token(
  accessToken = data.accessToken,
  refreshToken = data.refreshToken,
  idToken = data.idToken,
)

internal fun Token.toBearerTokens() = BearerTokens(
  accessToken = accessToken,
  refreshToken = refreshToken,
)
