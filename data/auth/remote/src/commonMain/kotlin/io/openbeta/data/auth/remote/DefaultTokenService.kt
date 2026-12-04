package io.openbeta.data.auth.remote

import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.network.toApiError
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultTokenService(
  private val tokenApi: TokenApi,
  private val tokensDataSource: TokensDataSource,
  private val coroutineContext: CoroutineContext,
) : TokenService {

  private val logger = log

  @Suppress("detekt:TooGenericExceptionCaught", "detekt:SuspendFunSwallowedCancellation")
  override suspend fun getToken(
    username: String,
    password: String,
  ) = withContext(coroutineContext) {
    return@withContext try {
      val request = TokenRequest(
        username = username,
        password = password,
      )
      val token = tokenApi.getToken(body = request)
        .toToken()
        .also { saveToken(it) }

      Result.success(token)
    } catch (e: Exception) {
      val error = e.toApiError()
      logger.e(e) { "Error getting token: $error" }

      Result.failure(error)
    }
  }

  @Suppress("detekt:TooGenericExceptionCaught", "detekt:SuspendFunSwallowedCancellation")
  override suspend fun refreshToken(): Result<Token?> = withContext(coroutineContext) {
    val refreshToken = tokensDataSource.getRefreshToken()
    if (refreshToken.isNullOrEmpty()) return@withContext Result.success(null)

    return@withContext try {
      val request = RefreshRequest(refreshToken = refreshToken)
      val token = tokenApi.refreshToken(body = request)
        .toToken()
        .also { saveToken(it) }

      Result.success(token)
    } catch (e: Exception) {
      val error = e.toApiError()
      logger.e(e) { "Error refreshing token: $error" }

      Result.failure(error)
    }
  }

  private suspend fun saveToken(token: Token) {
    tokensDataSource.setAccessToken(token.accessToken)
    tokensDataSource.setRefreshToken(token.refreshToken)
    tokensDataSource.setIdToken(token.idToken)
  }
}
