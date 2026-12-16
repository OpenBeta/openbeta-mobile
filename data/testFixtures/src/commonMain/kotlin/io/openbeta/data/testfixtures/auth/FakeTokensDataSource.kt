package io.openbeta.data.testfixtures.auth

import io.openbeta.data.auth.local.TokensDataSource

/**
 * In-memory [TokensDataSource] that has no tokens until they are set.
 */
class FakeTokensDataSource : TokensDataSource {

  private var accessToken: String? = null
  private var refreshToken: String? = null
  private var idToken: String? = null

  override suspend fun setAccessToken(token: String) {
    accessToken = token
  }

  override suspend fun setRefreshToken(token: String) {
    refreshToken = token
  }

  override suspend fun setIdToken(token: String) {
    idToken = token
  }

  override suspend fun getAccessToken() = accessToken

  override suspend fun getRefreshToken() = refreshToken

  override suspend fun getIdToken() = idToken

  override suspend fun clearTokens() {
    accessToken = null
    refreshToken = null
    idToken = null
  }
}
