package io.openbeta.data.auth.remote

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import io.openbeta.util.network.toApiError
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultTokenService(
  private val tokenApi: TokenApi,
  private val logoutApi: LogoutApi,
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

      Ok(token)
    } catch (e: Exception) {
      val error = e.toApiError()
      logger.e(e) { "Error getting token: $error" }

      Err(error)
    }
  }

  @Suppress("detekt:TooGenericExceptionCaught", "detekt:SuspendFunSwallowedCancellation")
  override suspend fun refreshToken(): ErrorOr<Token?> = withContext(coroutineContext) {
    val refreshToken = tokensDataSource.getRefreshToken()
    if (refreshToken.isNullOrEmpty()) return@withContext Ok(null)

    return@withContext try {
      val request = RefreshRequest(refreshToken = refreshToken)
      val token = tokenApi.refreshToken(body = request)
        .toToken()
        .also { saveToken(it) }

      Ok(token)
    } catch (e: Exception) {
      val error = e.toApiError()
      logger.e(e) { "Error refreshing token: $error" }

      Err(error)
    }
  }

  @Suppress("detekt:TooGenericExceptionCaught", "detekt:SuspendFunSwallowedCancellation")
  override suspend fun revokeToken(): ErrorOr<Unit> = withContext(coroutineContext) {
    val refreshToken = tokensDataSource.getRefreshToken()
    if (refreshToken.isNullOrEmpty()) return@withContext Ok(Unit)

    return@withContext try {
      val request = LogoutRequest(refreshToken = refreshToken)
      logoutApi.logout(body = request)

      Ok(Unit)
    } catch (e: Exception) {
      val error = e.toApiError()
      logger.e(e) { "Error revoking token: $error" }

      Err(error)
    }
  }

  private suspend fun saveToken(token: Token) {
    tokensDataSource.setAccessToken(token.accessToken)
    tokensDataSource.setRefreshToken(token.refreshToken)
    tokensDataSource.setIdToken(token.idToken)
  }
}
