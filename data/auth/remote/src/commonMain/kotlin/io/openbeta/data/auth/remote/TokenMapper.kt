package io.openbeta.data.auth.remote

import io.ktor.client.plugins.auth.providers.BearerTokens

internal fun TokenResponse.toToken() = Token(
  accessToken = accessToken,
  refreshToken = refreshToken,
  idToken = idToken,
)

internal fun PasskeyChallengeResponse.toPasskeyChallenge() = PasskeyChallenge(
  session = authSession,
  requestJson = publicKeyParams.toString(),
)

internal fun Token.toBearerTokens() = BearerTokens(
  accessToken = accessToken,
  refreshToken = refreshToken,
)
