package io.openbeta.data.auth.local

import com.liftric.kvault.KVault

private const val ACCESS_TOKEN_KEY = "access-token"
private const val REFRESH_TOKEN_KEY = "refresh-token"
private const val ID_TOKEN_KEY = "id-token"
private const val CODE_VERIFIER_KEY = "code-verifier"

/**
 * Implementation of [TokensDataSource] backed by the KVault library. This delegates to Keystore on Android and Keychain
 * on iOS.
 */
internal class TokensKVault(
  private val kVault: KVault,
) : TokensDataSource {

  override suspend fun setAccessToken(token: String) {
    kVault.set(
      key = ACCESS_TOKEN_KEY,
      stringValue = token,
    )
  }

  override suspend fun setRefreshToken(token: String) {
    kVault.set(
      key = REFRESH_TOKEN_KEY,
      stringValue = token,
    )
  }

  override suspend fun setIdToken(token: String) {
    kVault.set(
      key = ID_TOKEN_KEY,
      stringValue = token,
    )
  }

  override suspend fun getAccessToken() = kVault.string(ACCESS_TOKEN_KEY)

  override suspend fun getRefreshToken() = kVault.string(REFRESH_TOKEN_KEY)

  override suspend fun getIdToken() = kVault.string(ID_TOKEN_KEY)

  override suspend fun clearTokens() {
    kVault.deleteObject(ID_TOKEN_KEY)
    kVault.deleteObject(ACCESS_TOKEN_KEY)
    kVault.deleteObject(REFRESH_TOKEN_KEY)
  }

  override suspend fun setCodeVerifier(codeVerifier: String) {
    kVault.set(
      key = CODE_VERIFIER_KEY,
      stringValue = codeVerifier,
    )
  }

  override suspend fun getCodeVerifier() = kVault.string(CODE_VERIFIER_KEY)

  override suspend fun clearCodeVerifier() {
    kVault.deleteObject(CODE_VERIFIER_KEY)
  }
}
