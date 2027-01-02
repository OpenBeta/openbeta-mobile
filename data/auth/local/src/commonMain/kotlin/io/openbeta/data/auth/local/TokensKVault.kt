package io.openbeta.data.auth.local

import com.liftric.kvault.KVault
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

private const val ACCESS_TOKEN_KEY = "access-token"
private const val REFRESH_TOKEN_KEY = "refresh-token"
private const val ID_TOKEN_KEY = "id-token"

/**
 * Implementation of [TokensDataSource] backed by the KVault library. This delegates to Keystore on Android and Keychain
 * on iOS.
 */
internal class TokensKVault(
  private val kVault: KVault,
  private val coroutineContext: CoroutineContext,
) : TokensDataSource {

  private val mutex = Mutex()
  private var accessToken: String? = null
  private var refreshToken: String? = null
  private var idToken: String? = null

  override suspend fun setAccessToken(token: String) = withContext(coroutineContext) {
    mutex.withLock {
      kVault.set(
        key = ACCESS_TOKEN_KEY,
        stringValue = token,
      )
      accessToken = token
    }
  }

  override suspend fun setRefreshToken(token: String) = withContext(coroutineContext) {
    mutex.withLock {
      kVault.set(
        key = REFRESH_TOKEN_KEY,
        stringValue = token,
      )
      refreshToken = token
    }
  }

  override suspend fun setIdToken(token: String) = withContext(coroutineContext) {
    mutex.withLock {
      kVault.set(
        key = ID_TOKEN_KEY,
        stringValue = token,
      )
      idToken = token
    }
  }

  override suspend fun getAccessToken() = withContext(coroutineContext) {
    mutex.withLock {
      accessToken ?: kVault.string(ACCESS_TOKEN_KEY).also { accessToken = it }
    }
  }

  override suspend fun getRefreshToken() = withContext(coroutineContext) {
    mutex.withLock {
      refreshToken ?: kVault.string(REFRESH_TOKEN_KEY).also { refreshToken = it }
    }
  }

  override suspend fun getIdToken() = withContext(coroutineContext) {
    mutex.withLock {
      idToken ?: kVault.string(ID_TOKEN_KEY).also { idToken = it }
    }
  }

  override suspend fun clearTokens() = withContext(coroutineContext) {
    mutex.withLock {
      kVault.deleteObject(ID_TOKEN_KEY)
      kVault.deleteObject(ACCESS_TOKEN_KEY)
      kVault.deleteObject(REFRESH_TOKEN_KEY)
      accessToken = null
      refreshToken = null
      idToken = null
    }
  }
}
