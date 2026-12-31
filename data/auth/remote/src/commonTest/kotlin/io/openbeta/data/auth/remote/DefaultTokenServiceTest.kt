package io.openbeta.data.auth.remote

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.testfixtures.auth.FakeTokensDataSource
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DefaultTokenServiceTest {

  private val tokenApi = FakeTokenApi()
  private val logoutApi = FakeLogoutApi()
  private val passkeyApi = FakePasskeyApi()
  private val tokensDataSource = FakeTokensDataSource()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val tokenService = DefaultTokenService(
    tokenApi = tokenApi,
    logoutApi = logoutApi,
    passkeyApi = passkeyApi,
    tokensDataSource = tokensDataSource,
    coroutineContext = testDispatcher,
  )

  @Test
  fun getTokenReturnsAndSavesToken() = runTest(testDispatcher) {
    val result = tokenService.getToken(
      username = "climber",
      password = "secret",
    )

    assertEquals(
      Ok(
        Token(
          accessToken = "access",
          refreshToken = "refresh",
          idToken = "id",
        ),
      ),
      result,
    )
    assertEquals(
      listOf(
        TokenRequest(
          username = "climber",
          password = "secret",
        ),
      ),
      tokenApi.tokenRequests,
    )
    assertEquals("access", tokensDataSource.getAccessToken())
    assertEquals("refresh", tokensDataSource.getRefreshToken())
    assertEquals("id", tokensDataSource.getIdToken())
  }

  @Test
  fun getTokenFailureReturnsApiError() = runTest(testDispatcher) {
    tokenApi.error = IOException("offline")

    assertEquals(
      Err(Error.Network),
      tokenService.getToken(
        username = "climber",
        password = "secret",
      ),
    )
    assertNull(tokensDataSource.getAccessToken())
  }

  @Test
  fun getPasskeyChallengeReturnsRequestAsJson() = runTest(testDispatcher) {
    assertEquals(
      Ok(
        PasskeyChallenge(
          session = "session",
          requestJson = """{"challenge":"challenge"}""",
        ),
      ),
      tokenService.getPasskeyChallenge(),
    )
  }

  @Test
  fun getPasskeyChallengeFailureReturnsApiError() = runTest(testDispatcher) {
    passkeyApi.error = IOException("offline")

    assertEquals(Err(Error.Network), tokenService.getPasskeyChallenge())
  }

  @Test
  fun getTokenWithPasskeyReturnsAndSavesToken() = runTest(testDispatcher) {
    val result = tokenService.getTokenWithPasskey(
      session = "session",
      responseJson = """{"id":"passkey"}""",
    )

    assertEquals(
      Ok(
        Token(
          accessToken = "access",
          refreshToken = "refresh",
          idToken = "id",
        ),
      ),
      result,
    )
    assertEquals(
      listOf(
        PasskeyTokenRequest(
          authSession = "session",
          authnResponse = JsonObject(mapOf("id" to JsonPrimitive("passkey"))),
        ),
      ),
      passkeyApi.tokenRequests,
    )
    assertEquals("access", tokensDataSource.getAccessToken())
    assertEquals("refresh", tokensDataSource.getRefreshToken())
    assertEquals("id", tokensDataSource.getIdToken())
  }

  @Test
  fun getTokenWithPasskeyFailureReturnsApiError() = runTest(testDispatcher) {
    passkeyApi.error = IOException("offline")

    assertEquals(
      Err(Error.Network),
      tokenService.getTokenWithPasskey(
        session = "session",
        responseJson = "{}",
      ),
    )
    assertNull(tokensDataSource.getAccessToken())
  }

  @Test
  fun refreshTokenWithoutSavedTokenReturnsNull() = runTest(testDispatcher) {
    assertEquals(Ok(null), tokenService.refreshToken())
    assertEquals(emptyList(), tokenApi.refreshRequests)
  }

  @Test
  fun refreshTokenReturnsAndSavesToken() = runTest(testDispatcher) {
    tokensDataSource.setRefreshToken("old-refresh")
    tokenApi.response = tokenApi.response.copy(
      accessToken = "new-access",
      refreshToken = "new-refresh",
    )

    val result = tokenService.refreshToken()

    assertEquals(
      Ok(
        Token(
          accessToken = "new-access",
          refreshToken = "new-refresh",
          idToken = "id",
        ),
      ),
      result,
    )
    assertEquals(listOf(RefreshRequest(refreshToken = "old-refresh")), tokenApi.refreshRequests)
    assertEquals("new-access", tokensDataSource.getAccessToken())
    assertEquals("new-refresh", tokensDataSource.getRefreshToken())
  }

  @Test
  fun refreshTokenFailureReturnsApiError() = runTest(testDispatcher) {
    tokensDataSource.setRefreshToken("old-refresh")
    tokenApi.error = IOException("offline")

    assertEquals(Err(Error.Network), tokenService.refreshToken())
    assertEquals("old-refresh", tokensDataSource.getRefreshToken())
  }

  @Test
  fun revokeTokenWithoutSavedTokenDoesNothing() = runTest(testDispatcher) {
    assertEquals(Ok(Unit), tokenService.revokeToken())
    assertEquals(emptyList(), logoutApi.logoutRequests)
  }

  @Test
  fun revokeTokenSendsSavedRefreshToken() = runTest(testDispatcher) {
    tokensDataSource.setRefreshToken("refresh")

    assertEquals(Ok(Unit), tokenService.revokeToken())
    assertEquals(listOf(LogoutRequest(refreshToken = "refresh")), logoutApi.logoutRequests)
  }

  @Test
  fun revokeTokenFailureReturnsApiError() = runTest(testDispatcher) {
    tokensDataSource.setRefreshToken("refresh")
    logoutApi.error = IOException("offline")

    assertEquals(Err(Error.Network), tokenService.revokeToken())
  }

  @Test
  fun tokenMapsToBearerTokens() {
    val bearerTokens = Token(
      accessToken = "access",
      refreshToken = "refresh",
      idToken = "id",
    ).toBearerTokens()

    assertEquals("access", bearerTokens.accessToken)
    assertEquals("refresh", bearerTokens.refreshToken)
  }
}
