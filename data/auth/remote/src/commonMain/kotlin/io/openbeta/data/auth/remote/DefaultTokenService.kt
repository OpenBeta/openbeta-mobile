package io.openbeta.data.auth.remote

import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.network.safeApiCall
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultTokenService(
  private val tokenApi: TokenApi,
  private val tokensDataSource: TokensDataSource,
  private val coroutineContext: CoroutineContext,
) : TokenService {

  private val logger = log

  override suspend fun getToken(
    username: String,
    password: String,
  ) = withContext(coroutineContext) {
    safeApiCall(
      logger = logger,
      name = "Get Token",
    ) {
      tokenApi.getToken(
        username = username,
        password = password,
      ).toToken()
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
      tokenApi.refreshToken(refreshToken = refreshToken)
        .toToken()
        .also { saveToken(it) }
    }
  }

  private suspend fun saveToken(token: Token) {
    tokensDataSource.setAccessToken(token.accessToken)
    tokensDataSource.setRefreshToken(token.refreshToken)
  }
}
