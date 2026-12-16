package io.openbeta.data.user

import androidx.paging.PagingSource
import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.media.FakeImageUploadService
import io.openbeta.data.media.Image
import io.openbeta.data.testfixtures.local.FakeUserLocalDataSource
import io.openbeta.data.testfixtures.remote.FakeUserImageRemoteDataSource
import io.openbeta.data.testfixtures.remote.FakeUserRemoteDataSource
import io.openbeta.data.testfixtures.remote.userQueryProfile
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import io.openbeta.data.local.user.User as LocalUser

class UserUpdaterTest {

  private val localDataSource = FakeUserLocalDataSource()
  private val remoteDataSource = FakeUserRemoteDataSource()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val userRepository = DefaultUserRepository(
    localDataSource = localDataSource,
    remoteDataSource = remoteDataSource,
    imageRemoteDataSource = FakeUserImageRemoteDataSource(),
    imageUploadService = FakeImageUploadService(),
    coroutineContext = testDispatcher,
    userImagePagingSourceFactory = UnusedUserImagePagingSourceFactory,
  )
  private val storedUser = LocalUser(
    id = "id",
    name = "Old Name",
    username = "climber",
    bio = "Old bio",
    profileImage = null,
  )

  @Test
  fun storedUserIsRefreshedFromRemote() = runTest(testDispatcher) {
    localDataSource.setUser(storedUser)
    remoteDataSource.setUserById(
      "id",
      Ok(
        userQueryProfile(
          userUuid = "id",
          username = "climber",
          displayName = "New Name",
          bio = "New bio",
          avatar = null,
        ),
      ),
    )

    UserUpdater(
      userRepository = userRepository,
      userLocalDataSource = localDataSource,
      coroutineContext = testDispatcher,
    )

    localDataSource.user.test {
      assertEquals(
        Ok(
          storedUser.copy(
            name = "New Name",
            bio = "New bio",
          ),
        ),
        awaitItem(),
      )
    }
  }

  @Test
  fun storedUserIsKeptWhenRemoteFails() = runTest(testDispatcher) {
    localDataSource.setUser(storedUser)
    remoteDataSource.setUserById("id", Err(Error.Network))

    UserUpdater(
      userRepository = userRepository,
      userLocalDataSource = localDataSource,
      coroutineContext = testDispatcher,
    )

    localDataSource.user.test {
      assertEquals(Ok(storedUser), awaitItem())
    }
  }

  @Test
  fun nothingIsStoredWithoutSignedInUser() = runTest(testDispatcher) {
    remoteDataSource.setUserById("id", Ok(userQueryProfile(userUuid = "id")))

    UserUpdater(
      userRepository = userRepository,
      userLocalDataSource = localDataSource,
      coroutineContext = testDispatcher,
    )

    localDataSource.user.test {
      assertEquals(Ok(null), awaitItem())
    }
  }

  private object UnusedUserImagePagingSourceFactory : UserImagePagingSourceFactory {
    override fun createPagingSource(userId: String): PagingSource<String, Image> = error("Not used")
  }
}
