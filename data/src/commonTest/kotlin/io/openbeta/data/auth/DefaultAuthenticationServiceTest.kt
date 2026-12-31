package io.openbeta.data.auth

import androidx.paging.PagingSource
import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.auth.remote.Token
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImagePageKey
import io.openbeta.data.remote.UserQuery
import io.openbeta.data.remote.user.IdTokenParser
import io.openbeta.data.testfixtures.auth.FakeTokenService
import io.openbeta.data.testfixtures.auth.FakeTokensDataSource
import io.openbeta.data.testfixtures.local.FakeUserLocalDataSource
import io.openbeta.data.testfixtures.remote.FakeUserRemoteDataSource
import io.openbeta.data.user.DefaultUserRepository
import io.openbeta.data.user.UserImagePagingSourceFactory
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import io.openbeta.data.local.user.User as LocalUser

class DefaultAuthenticationServiceTest {

  private val tokenService = FakeTokenService()
  private val tokensDataSource = FakeTokensDataSource()
  private val userLocalDataSource = FakeUserLocalDataSource()
  private val userRemoteDataSource = FakeUserRemoteDataSource()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val userRepository = DefaultUserRepository(
    localDataSource = userLocalDataSource,
    remoteDataSource = userRemoteDataSource,
    coroutineContext = testDispatcher,
    userImagePagingSourceFactory = UnusedUserImagePagingSourceFactory,
  )
  private val authenticationService = DefaultAuthenticationService(
    tokenService = tokenService,
    idTokenParser = IdTokenParser(Json),
    tokensDataSource = tokensDataSource,
    userRepository = userRepository,
    coroutineContext = testDispatcher,
  )

  @Test
  fun signInSetsUserFromIdToken() = runTest(testDispatcher) {
    tokenService.tokenResult = Ok(
      Token(
        accessToken = "access",
        refreshToken = "refresh",
        idToken = idToken("id"),
      ),
    )
    userRemoteDataSource.setUserById("id", Ok(remoteUser("id")))

    userRepository.currentlyLoggedInUser.test {
      assertNull(awaitItem())

      assertEquals(
        Ok(Unit),
        authenticationService.signIn(
          email = "a@b.c",
          password = "secret",
        ),
      )
      assertEquals("id", awaitItem()?.id)
    }
    assertEquals(listOf("a@b.c" to "secret"), tokenService.signIns)
  }

  @Test
  fun signInReturnsTokenError() = runTest(testDispatcher) {
    tokenService.tokenResult = Err(Error.HttpError.ForbiddenError)

    assertEquals(
      Err(Error.HttpError.ForbiddenError),
      authenticationService.signIn(
        email = "a@b.c",
        password = "wrong",
      ),
    )
  }

  @Test
  fun getPasskeyChallengeReturnsChallenge() = runTest(testDispatcher) {
    assertEquals(
      Ok(
        PasskeyChallenge(
          session = "session",
          requestJson = "{}",
        ),
      ),
      authenticationService.getPasskeyChallenge(),
    )
  }

  @Test
  fun getPasskeyChallengeReturnsError() = runTest(testDispatcher) {
    tokenService.passkeyChallengeResult = Err(Error.Network)

    assertEquals(Err(Error.Network), authenticationService.getPasskeyChallenge())
  }

  @Test
  fun signInWithPasskeySetsUserFromIdToken() = runTest(testDispatcher) {
    tokenService.tokenResult = Ok(
      Token(
        accessToken = "access",
        refreshToken = "refresh",
        idToken = idToken("id"),
      ),
    )
    userRemoteDataSource.setUserById("id", Ok(remoteUser("id")))

    userRepository.currentlyLoggedInUser.test {
      assertNull(awaitItem())

      assertEquals(
        Ok(Unit),
        authenticationService.signInWithPasskey(
          session = "session",
          responseJson = "{}",
        ),
      )
      assertEquals("id", awaitItem()?.id)
    }
    assertEquals(listOf("session" to "{}"), tokenService.passkeySignIns)
  }

  @Test
  fun signInWithPasskeyReturnsTokenError() = runTest(testDispatcher) {
    tokenService.tokenResult = Err(Error.HttpError.ForbiddenError)

    assertEquals(
      Err(Error.HttpError.ForbiddenError),
      authenticationService.signInWithPasskey(
        session = "session",
        responseJson = "{}",
      ),
    )
  }

  @Test
  fun signOutDeletesUserAndTokens() = runTest(testDispatcher) {
    tokensDataSource.setAccessToken("access")
    userLocalDataSource.setUser(
      LocalUser(
        id = "id",
        name = "",
        username = "",
        bio = "",
        profileImage = null,
      ),
    )

    userRepository.currentlyLoggedInUser.test {
      assertEquals("id", awaitItem()?.id)

      assertEquals(Ok(Unit), authenticationService.signOut())
      assertNull(awaitItem())
    }
    assertNull(tokensDataSource.getAccessToken())
  }

  @Test
  fun signOutRevokesToken() = runTest(testDispatcher) {
    assertEquals(Ok(Unit), authenticationService.signOut())
    assertEquals(1, tokenService.revocations)
  }

  @Test
  fun signOutDeletesTokensWhenRevocationFails() = runTest(testDispatcher) {
    tokensDataSource.setAccessToken("access")
    tokenService.revokeResult = Err(Error.Network)

    assertEquals(Ok(Unit), authenticationService.signOut())
    assertNull(tokensDataSource.getAccessToken())
  }

  @Test
  fun signOutKeepsTokensWhenUserIsNotDeleted() = runTest(testDispatcher) {
    tokensDataSource.setAccessToken("access")
    userLocalDataSource.writeError = Error.DbError.WriteError

    assertEquals(Err(Error.DbError.WriteError), authenticationService.signOut())
    assertEquals("access", tokensDataSource.getAccessToken())
    assertEquals(0, tokenService.revocations)
  }

  private fun idToken(userId: String): String {
    val base64 = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT)
    val body = """{"https://tacos.openbeta.io/user_metadata":{"uuid":"$userId"}}"""
    return listOf("{}", body, "signature").joinToString(".") { base64.encode(it.encodeToByteArray()) }
  }

  private fun remoteUser(id: String) = UserQuery.GetUserPublicProfileByUuid(
    __typename = "UserPublicProfile",
    avatar = null,
    bio = null,
    displayName = null,
    userUuid = id,
    username = "climber",
    website = null,
  )

  private object UnusedUserImagePagingSourceFactory : UserImagePagingSourceFactory {
    override fun createPagingSource(userId: String): PagingSource<ImagePageKey, Image> = error("Not used")
  }
}
