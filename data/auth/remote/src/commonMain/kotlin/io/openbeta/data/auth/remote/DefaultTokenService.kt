package io.openbeta.data.auth.remote

import io.ktor.client.plugins.ResponseException
import io.ktor.utils.io.errors.IOException
import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.network.toHttpError
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultTokenService(
  private val tokenApi: TokenApi,
  private val tokensDataSource: TokensDataSource,
  private val coroutineContext: CoroutineContext,
) : TokenService {

  override suspend fun getToken(
    username: String,
    password: String,
  ) = withContext(coroutineContext) {
    try {
      val token = tokenApi.getToken(
        username = username,
        password = password,
      ).toToken()

      saveToken(token)

      Result.success(token)
    } catch (e: IOException) {
      log.e(e) { "Error authenticating" }

      Result.failure(Error.Network)
    } catch (e: ResponseException) {
      log.e(e) { "Error authenticating" }

      Result.failure(e.toHttpError())
    }
  }

  override suspend fun refreshToken(): Result<Token?> = withContext(coroutineContext) {
    val refreshToken = tokensDataSource.getRefreshToken()
    if (refreshToken.isNullOrEmpty()) return@withContext Result.success(null)

    try {
      val token = tokenApi.refreshToken(
        refreshToken = refreshToken,
      ).toToken()

      saveToken(token)

      Result.success(token)
    } catch (e: IOException) {
      log.e(e) { "Error refreshing token" }

      Result.failure(Error.Network)
    } catch (e: ResponseException) {
      log.e(e) { "Error refreshing token" }

      Result.failure(e.toHttpError())
    }
  }

  private suspend fun saveToken(token: Token) {
    tokensDataSource.setAccessToken(token.accessToken)
    tokensDataSource.setRefreshToken(token.refreshToken)
  }
}
