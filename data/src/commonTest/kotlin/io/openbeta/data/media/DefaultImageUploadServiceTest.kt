package io.openbeta.data.media

import androidx.paging.PagingSource
import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.ktor.utils.io.ByteReadChannel
import io.openbeta.data.remote.media.MediaRemoteDataSource
import io.openbeta.data.remote.media.SignedUrlResponse
import io.openbeta.data.remote.media.SignedUrlService
import io.openbeta.data.testfixtures.local.FakeUserLocalDataSource
import io.openbeta.data.testfixtures.remote.FakeUserRemoteDataSource
import io.openbeta.data.user.DefaultUserRepository
import io.openbeta.data.user.User
import io.openbeta.data.user.UserImagePagingSourceFactory
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.io.Buffer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class DefaultImageUploadServiceTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val signedUrlService = FakeSignedUrlService()
  private val userRemoteDataSource = FakeUserRemoteDataSource()
  private val userRepository = DefaultUserRepository(
    localDataSource = FakeUserLocalDataSource(),
    remoteDataSource = userRemoteDataSource,
    coroutineContext = testDispatcher,
    userImagePagingSourceFactory = UnusedUserImagePagingSourceFactory,
  )
  private val service = DefaultImageUploadService(
    signedUrlService = signedUrlService,
    mediaRemoteDataSource = UnusedMediaRemoteDataSource,
    userRepository = userRepository,
    coroutineContext = testDispatcher,
  )
  private val user = User(
    id = "id",
    name = "Climber",
    username = "climber",
    bio = "Bio",
    profileImage = null,
  )

  @Test
  fun uploadedProfileImageIsSetOnUser() = runTest(testDispatcher) {
    userRepository.setCurrentUser(user)

    service.uploadResults.test {
      service.uploadProfileImage(Buffer())

      assertEquals(Ok(Unit), awaitItem())
    }
    assertEquals(listOf("https://signed"), signedUrlService.uploadedUrls)
    assertEquals(mapOf("id" to "/u/id/image.jpg"), userRemoteDataSource.profileImagePaths)
    assertFalse(service.uploadInProgress.value)
  }

  @Test
  fun failedProfileImageUploadKeepsProfileImage() = runTest(testDispatcher) {
    userRepository.setCurrentUser(user)
    signedUrlService.uploadError = Error.Network

    service.uploadResults.test {
      service.uploadProfileImage(Buffer())

      assertEquals(Err(Error.Network), awaitItem())
    }
    assertEquals(emptyMap(), userRemoteDataSource.profileImagePaths)
  }

  private class FakeSignedUrlService : SignedUrlService {

    val uploadedUrls = mutableListOf<String>()
    var uploadError: Error? = null

    override suspend fun getSignedUrl(): ErrorOr<SignedUrlResponse> = Ok(
      SignedUrlResponse(
        url = "https://signed",
        fullFileName = "/u/id/image.jpg",
      ),
    )

    override suspend fun uploadFile(
      signedUrl: String,
      body: ByteReadChannel,
    ): ErrorOr<Unit> {
      uploadError?.let { return Err(it) }
      uploadedUrls += signedUrl
      return Ok(Unit)
    }
  }

  private object UnusedMediaRemoteDataSource : MediaRemoteDataSource {
    override suspend fun addImage(
      userId: String,
      url: String,
      entityId: String,
      entityType: Int,
    ): ErrorOr<Unit> = error("Not used")
  }

  private object UnusedUserImagePagingSourceFactory : UserImagePagingSourceFactory {
    override fun createPagingSource(userId: String): PagingSource<ImagePageKey, Image> = error("Not used")
  }
}
