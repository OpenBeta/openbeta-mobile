package io.openbeta.data.auth.local

/**
 * Encrypted storage for tokens.
 */
interface TokensDataSource {

  /**
   * Writes [token] to encrypted storage as the current access token.
   */
  suspend fun setAccessToken(token: String)

  /**
   * Writes [token] to encrypted storage as the current refresh token.
   */
  suspend fun setRefreshToken(token: String)

  /**
   * Writes [token] to encrypted storage as the current id token.
   */
  suspend fun setIdToken(token: String)

  /**
   * @return the current access token or null if no token has been set.
   */
  suspend fun getAccessToken(): String?

  /**
   * @return the current refresh token or null if no token has been set.
   */
  suspend fun getRefreshToken(): String?

  /**
   * @return the current id token or null if no token has been set.
   */
  suspend fun getIdToken(): String?

  /**
   * Clears the refresh and access tokens from storage.
   */
  suspend fun clearTokens()

  /**
   * Writes [codeVerifier] to storage for PKCE flow.
   */
  suspend fun setCodeVerifier(codeVerifier: String)

  /**
   * @return the pending code verifier or null if none is set.
   */
  suspend fun getCodeVerifier(): String?

  /**
   * Clears the code verifier from storage.
   */
  suspend fun clearCodeVerifier()
}
