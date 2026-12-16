package io.openbeta.data.climb

import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.media.FakeImageUploadService
import io.openbeta.data.media.toDomainModel
import io.openbeta.data.paging.Page
import io.openbeta.data.testfixtures.remote.FakeClimbImageRemoteDataSource
import io.openbeta.data.testfixtures.remote.FakeClimbRemoteDataSource
import io.openbeta.data.testfixtures.remote.climbFragment
import io.openbeta.data.testfixtures.remote.climbImagesPage
import io.openbeta.data.testfixtures.remote.climbQueryClimb
import io.openbeta.data.testfixtures.remote.mediaEntityTag
import io.openbeta.data.testfixtures.remote.mediaFragment
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private val climbTag = mediaEntityTag(
  id = "climb-tag",
  targetId = "climb",
  type = 0,
)
private val areaTag = mediaEntityTag(
  id = "area-tag",
  targetId = "area",
  type = 1,
)
private val image = mediaFragment(
  id = "image",
  entityTags = listOf(climbTag, areaTag),
)

class DefaultClimbRepositoryTest {

  private val remoteDataSource = FakeClimbRemoteDataSource()
  private val imageRemoteDataSource = FakeClimbImageRemoteDataSource()
  private val imageUploadService = FakeImageUploadService()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val repository = DefaultClimbRepository(
    remoteDataSource = remoteDataSource,
    imageRemoteDataSource = imageRemoteDataSource,
    imageUploadService = imageUploadService,
    coroutineContext = testDispatcher,
  )

  @Test
  fun getClimbFollowsRemoteClimb() = runTest(testDispatcher) {
    val fragment = climbFragment(
      uuid = "climb",
      name = "Bolt Line",
    )
    remoteDataSource.setClimb("climb", Ok(climbQueryClimb(fragment)))

    repository.getClimb("climb").test {
      assertEquals(Ok(fragment.toDomainModel()), awaitItem())

      remoteDataSource.setClimb("climb", Err(Error.Network))
      assertEquals(Err(Error.Network), awaitItem())
    }
  }

  @Test
  fun getClimbReturnsRemoteError() = runTest(testDispatcher) {
    remoteDataSource.setClimb("climb", Err(Error.Network))

    repository.getClimb("climb").test {
      assertEquals(Err(Error.Network), awaitItem())
    }
  }

  @Test
  fun updatesAreSentToRemote() = runTest(testDispatcher) {
    assertEquals(
      Ok(Unit),
      repository.updateClimbDescription(
        id = "climb",
        description = "Fun",
      ),
    )
    assertEquals(
      Ok(Unit),
      repository.updateClimbLocation(
        id = "climb",
        location = "Left",
      ),
    )
    assertEquals(
      Ok(Unit),
      repository.updateClimbProtection(
        id = "climb",
        protection = "Bolts",
      ),
    )

    assertEquals(listOf("climb" to "Fun"), remoteDataSource.descriptionUpdates)
    assertEquals(listOf("climb" to "Left"), remoteDataSource.locationUpdates)
    assertEquals(listOf("climb" to "Bolts"), remoteDataSource.protectionUpdates)
  }

  @Test
  fun updateErrorIsReturned() = runTest(testDispatcher) {
    remoteDataSource.updateResult = Err(Error.HttpError.ForbiddenError)

    assertEquals(
      Err(Error.HttpError.ForbiddenError),
      repository.updateClimbDescription(
        id = "climb",
        description = "Fun",
      ),
    )
  }

  @Test
  fun getImagesLoadsPageOfClimbImages() = runTest(testDispatcher) {
    imageRemoteDataSource.pages[null] = Ok(
      climbImagesPage(
        images = listOf(image),
        hasNextPage = true,
      ),
    )

    assertEquals(
      Ok(
        Page(
          items = listOf(image.toDomainModel(targetId = "climb")),
          nextKey = "image",
        ),
      ),
      repository.getImages("climb").load(null),
    )
  }

  @Test
  fun uploadedImageTaggedWithClimbIsCreated() = runTest(testDispatcher) {
    repository.getImages("climb").createdItems.test {
      imageUploadService.uploadResults.emit(Ok(image.toDomainModel()))

      assertEquals(image.toDomainModel(targetId = "climb"), awaitItem())
    }
  }

  @Test
  fun uploadedImageNotTaggedWithClimbIsNotCreated() = runTest(testDispatcher) {
    repository.getImages("other").createdItems.test {
      imageUploadService.uploadResults.emit(Ok(image.toDomainModel()))
      imageUploadService.uploadResults.emit(Err(Error.Network))

      expectNoEvents()
    }
  }
}
