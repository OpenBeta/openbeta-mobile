package io.openbeta.data.user

import androidx.paging.PagingSource
import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.media.FakeImageUploadService
import io.openbeta.data.media.Image
import io.openbeta.data.media.toDomainModel
import io.openbeta.data.paging.Page
import io.openbeta.data.remote.UserByUsernameQuery
import io.openbeta.data.remote.UserQuery
import io.openbeta.data.testfixtures.local.FakeUserLocalDataSource
import io.openbeta.data.testfixtures.remote.FakeUserImageRemoteDataSource
import io.openbeta.data.testfixtures.remote.FakeUserRemoteDataSource
import io.openbeta.data.testfixtures.remote.mediaFragment
import io.openbeta.data.testfixtures.remote.userImagesPage
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private val image = mediaFragment(
  id = "image",
  userId = "id",
)
private val otherUsersImage = mediaFragment(
  id = "other-image",
  userId = "other",
)

class DefaultUserRepositoryTest {

  private val localDataSource = FakeUserLocalDataSource()
  private val remoteDataSource = FakeUserRemoteDataSource()
  private val imageRemoteDataSource = FakeUserImageRemoteDataSource()
  private val imageUploadService = FakeImageUploadService()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val repository = DefaultUserRepository(
    localDataSource = localDataSource,
    remoteDataSource = remoteDataSource,
    imageRemoteDataSource = imageRemoteDataSource,
    imageUploadService = imageUploadService,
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

    assertEquals(Ok(user), repository.getUserWithId("id"))
  }

  @Test
  fun getUserWithUsernameMapsRemoteUser() = runTest(testDispatcher) {
    remoteDataSource.setUserByUsername("climber", Ok(remoteProfile()))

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
  fun getImagesLoadsPageOfUserImages() = runTest(testDispatcher) {
    imageRemoteDataSource.pages[null] = Ok(
      userImagesPage(
        images = listOf(image),
        hasNextPage = true,
      ),
    )

    assertEquals(
      Ok(
        Page(
          items = listOf(image.toDomainModel(targetId = "id")),
          nextKey = "image",
        ),
      ),
      repository.getImages("id").load(null),
    )
  }

  @Test
  fun imageUploadedByUserIsCreated() = runTest(testDispatcher) {
    repository.getImages("id").createdItems.test {
      imageUploadService.uploadResults.emit(Ok(otherUsersImage.toDomainModel()))
      imageUploadService.uploadResults.emit(Err(Error.Network))
      imageUploadService.uploadResults.emit(Ok(image.toDomainModel()))

      assertEquals(image.toDomainModel(), awaitItem())
    }
  }

  private fun remoteUser() = UserQuery.GetUserPublicProfileByUuid(
    __typename = "UserPublicProfile",
    avatar = null,
    bio = "Bio",
    displayName = "Climber",
    userUuid = "id",
    username = "climber",
    website = null,
  )

  private fun remoteProfile() = UserByUsernameQuery.Profile(
    __typename = "UserPublicProfile",
    avatar = null,
    bio = "Bio",
    displayName = "Climber",
    userUuid = "id",
    username = "climber",
    website = null,
  )

  private object UnusedUserImagePagingSourceFactory : UserImagePagingSourceFactory {
    override fun createPagingSource(userId: String): PagingSource<String, Image> = error("Not used")
  }
}
