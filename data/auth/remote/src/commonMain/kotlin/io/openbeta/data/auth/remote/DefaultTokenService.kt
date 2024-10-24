package io.openbeta.data.auth.remote

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.utils.io.errors.IOException
import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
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
    } catch (e: ClientRequestException) {
      log.e(e) { "Error authenticating" }

      Result.failure(Error.HttpError)
    } catch (e: ServerResponseException) {
      log.e(e) { "Error authenticating" }

      Result.failure(Error.HttpError)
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
    } catch (e: ClientRequestException) {
      log.e(e) { "Error refreshing token" }

      Result.failure(Error.HttpError)
    } catch (e: ServerResponseException) {
      log.e(e) { "Error refreshing token" }

      Result.failure(Error.HttpError)
    }
  }

  private suspend fun saveToken(token: Token) {
    tokensDataSource.setAccessToken(token.accessToken)
    tokensDataSource.setRefreshToken(token.refreshToken)
  }
}
