package io.openbeta.data.auth.remote

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.testfixtures.auth.FakeTokenService
import io.openbeta.data.testfixtures.auth.FakeTokensDataSource
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private val refreshedToken = Token(
  accessToken = "new-access",
  refreshToken = "new-refresh",
  idToken = "new-id",
)

class BearerTokenProviderTest {

  private val tokensDataSource = FakeTokensDataSource()
  private val tokenService = FakeTokenService()
  private val bearerTokenProvider = BearerTokenProvider(
    tokensDataSource = tokensDataSource,
    tokenService = tokenService,
  )

  @Test
  fun savedTokensAreLoaded() = runTest {
    tokensDataSource.setAccessToken("access")
    tokensDataSource.setRefreshToken("refresh")

    val tokens = bearerTokenProvider.loadTokens()

    assertEquals("access", tokens?.accessToken)
    assertEquals("refresh", tokens?.refreshToken)
  }

  @Test
  fun nothingIsLoadedWithoutAnAccessToken() = runTest {
    tokensDataSource.setRefreshToken("refresh")

    assertNull(bearerTokenProvider.loadTokens())
  }

  @Test
  fun nothingIsLoadedWithoutARefreshToken() = runTest {
    tokensDataSource.setAccessToken("access")
    tokensDataSource.setRefreshToken("")

    assertNull(bearerTokenProvider.loadTokens())
  }

  @Test
  fun refreshedTokensAreReturned() = runTest {
    tokenService.refreshResult = Ok(refreshedToken)

    val tokens = bearerTokenProvider.refreshTokens()

    assertEquals("new-access", tokens?.accessToken)
    assertEquals("new-refresh", tokens?.refreshToken)
  }

  @Test
  fun nothingIsReturnedWithoutATokenToRefresh() = runTest {
    tokenService.refreshResult = Ok(null)

    assertNull(bearerTokenProvider.refreshTokens())
  }

  @Test
  fun nothingIsReturnedWhenRefreshFails() = runTest {
    tokenService.refreshResult = Err(Error.Network)

    assertNull(bearerTokenProvider.refreshTokens())
  }
}
