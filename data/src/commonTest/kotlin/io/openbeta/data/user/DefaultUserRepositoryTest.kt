package io.openbeta.data.user

import androidx.paging.PagingSource
import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.media.Image
import io.openbeta.data.media.ImagePageKey
import io.openbeta.data.media.MEDIA_BASE_URL
import io.openbeta.data.testfixtures.local.FakeUserLocalDataSource
import io.openbeta.data.testfixtures.remote.FakeUserRemoteDataSource
import io.openbeta.data.testfixtures.remote.userFragment
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DefaultUserRepositoryTest {

  private val localDataSource = FakeUserLocalDataSource()
  private val remoteDataSource = FakeUserRemoteDataSource()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val repository = DefaultUserRepository(
    localDataSource = localDataSource,
    remoteDataSource = remoteDataSource,
    coroutineContext = testDispatcher,
    userImagePagingSourceFactory = UnusedUserImagePagingSourceFactory,
  )
  private val user = User(
    id = "id",
    name = "Climber",
    username = "climber",
    bio = "Bio",
    profileImage = null,
  )

  @Test
  fun getUserWithIdMapsRemoteUser() = runTest(testDispatcher) {
    remoteDataSource.setUserById("id", Ok(remoteUser()))

    assertEquals(Ok(user), repository.getUserWithId("id").first())
  }

  @Test
  fun getUserWithUsernameMapsRemoteUser() = runTest(testDispatcher) {
    remoteDataSource.setUserByUsername("climber", Ok(remoteUser()))

    assertEquals(Ok(user), repository.getUserWithUsername("climber"))
  }

  @Test
  fun currentlyLoggedInUserFollowsSignInAndOut() = runTest(testDispatcher) {
    remoteDataSource.setUserById("id", Ok(remoteUser()))

    repository.currentlyLoggedInUser.test {
      assertNull(awaitItem())

      assertEquals(Ok(Unit), repository.setCurrentUser("id"))
      assertEquals(user, awaitItem())

      assertEquals(Ok(Unit), repository.deleteUser())
      assertNull(awaitItem())
    }
  }

  @Test
  fun setCurrentUserReturnsRemoteError() = runTest(testDispatcher) {
    repository.currentlyLoggedInUser.test {
      assertNull(awaitItem())

      assertEquals(Err(Error.HttpError.NotFoundError), repository.setCurrentUser("missing"))
      expectNoEvents()
    }
  }

  @Test
  fun writeErrorIsReturned() = runTest(testDispatcher) {
    localDataSource.writeError = Error.DbError.WriteError

    assertEquals(Err(Error.DbError.WriteError), repository.setCurrentUser(user))
  }

  @Test
  fun updateProfileImageUpdatesRemoteAndCurrentUser() = runTest(testDispatcher) {
    repository.setCurrentUser(user)

    assertEquals(Ok(Unit), repository.updateProfileImage("/u/id/image.jpg"))
    assertEquals(mapOf("id" to "/u/id/image.jpg"), remoteDataSource.profileImagePaths)
    assertEquals(
      User(
        id = "id",
        name = "Display Name",
        username = "username",
        bio = "Bio",
        profileImage = "$MEDIA_BASE_URL/u/id/image.jpg",
      ),
      repository.currentlyLoggedInUser.value,
    )
  }

  @Test
  fun updateProfileImageErrorKeepsCurrentUser() = runTest(testDispatcher) {
    repository.setCurrentUser(user)
    remoteDataSource.updateError = Error.Network

    assertEquals(Err(Error.Network), repository.updateProfileImage("/u/id/image.jpg"))
    assertEquals(user, repository.currentlyLoggedInUser.value)
  }

  @Test
  fun updateProfileImageIsForbiddenWhenSignedOut() = runTest(testDispatcher) {
    assertEquals(
      Err(Error.HttpError.ForbiddenError),
      repository.updateProfileImage("/u/id/image.jpg"),
    )
  }

  @Test
  fun updateProfileUpdatesCurrentUser() = runTest(testDispatcher) {
    repository.setCurrentUser(user)

    assertEquals(
      Ok(Unit),
      repository.updateProfile(
        name = "New Name",
        username = "new-username",
        bio = "New bio",
      ),
    )
    assertEquals(
      User(
        id = "id",
        name = "New Name",
        username = "new-username",
        bio = "New bio",
        profileImage = "$MEDIA_BASE_URL/avatar.jpg",
      ),
      repository.currentlyLoggedInUser.value,
    )
  }

  @Test
  fun updateProfileErrorKeepsCurrentUser() = runTest(testDispatcher) {
    repository.setCurrentUser(user)
    remoteDataSource.updateError = Error.UsernameError.Taken

    assertEquals(
      Err(Error.UsernameError.Taken),
      repository.updateProfile(
        name = "New Name",
        username = "taken",
        bio = "New bio",
      ),
    )
    assertEquals(user, repository.currentlyLoggedInUser.value)
  }

  @Test
  fun updateProfileIsForbiddenWhenSignedOut() = runTest(testDispatcher) {
    assertEquals(
      Err(Error.HttpError.ForbiddenError),
      repository.updateProfile(
        name = "New Name",
        username = null,
        bio = "New bio",
      ),
    )
  }

  private fun remoteUser() = userFragment(
    userUuid = "id",
    username = "climber",
    displayName = "Climber",
    avatar = null,
  )

  private object UnusedUserImagePagingSourceFactory : UserImagePagingSourceFactory {
    override fun createPagingSource(userId: String): PagingSource<ImagePageKey, Image> = error("Not used")
  }
}
