package io.openbeta.data.auth.remote

import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.util.common.error.Error.AuthError
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.network.safeApiCall
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultTokenService(
  private val auth0Api: Auth0Api,
  private val tokensDataSource: TokensDataSource,
  private val coroutineContext: CoroutineContext,
) : TokenService {

  private val logger = log

  override suspend fun startAuthFlow(): String {
    val pkcePair = Pkce.generatePkcePair()
    tokensDataSource.setCodeVerifier(pkcePair.codeVerifier)
    return OAuthConfig.buildAuthorizationUrl(pkcePair.codeChallenge)
  }

  override suspend fun exchangeCodeForToken(code: String): Result<Token> = withContext(coroutineContext) {
    val codeVerifier = tokensDataSource.getCodeVerifier()
      ?: return@withContext Result.failure(AuthError.InvalidAuthState)

    // Clear the pending verifier
    tokensDataSource.clearCodeVerifier()

    safeApiCall(
      logger = logger,
      name = "Exchange Code for Token",
    ) {
      val request = CodeExchangeRequest(
        clientId = OAuthConfig.CLIENT_ID,
        code = code,
        codeVerifier = codeVerifier,
        redirectUri = OAuthConfig.REDIRECT_URI,
      )
      auth0Api.exchangeCode(body = request)
        .toToken()
        .also { saveToken(it) }
    }
  }

  override suspend fun refreshToken(): Result<Token?> = withContext(coroutineContext) {
    val refreshToken = tokensDataSource.getRefreshToken()
    if (refreshToken.isNullOrEmpty()) return@withContext Result.success(null)

    safeApiCall(
      logger = logger,
      name = "Refresh Token",
    ) {
      val request = Auth0RefreshRequest(
        clientId = OAuthConfig.CLIENT_ID,
        refreshToken = refreshToken,
      )
      auth0Api.refreshToken(body = request)
        .toToken()
        .also { saveToken(it) }
    }
  }

  private suspend fun saveToken(token: Token) {
    tokensDataSource.setAccessToken(token.accessToken)
    tokensDataSource.setRefreshToken(token.refreshToken)
    tokensDataSource.setIdToken(token.idToken)
  }
}
