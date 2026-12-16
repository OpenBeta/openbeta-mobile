package io.openbeta.data.area

import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.media.FakeImageUploadService
import io.openbeta.data.media.toDomainModel
import io.openbeta.data.paging.Page
import io.openbeta.data.testfixtures.remote.FakeAreaImageRemoteDataSource
import io.openbeta.data.testfixtures.remote.FakeAreaRemoteDataSource
import io.openbeta.data.testfixtures.remote.areaFragment
import io.openbeta.data.testfixtures.remote.areaImagesPage
import io.openbeta.data.testfixtures.remote.areaQueryArea
import io.openbeta.data.testfixtures.remote.mediaEntityTag
import io.openbeta.data.testfixtures.remote.mediaFragment
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private val areaTag = mediaEntityTag(
  id = "area-tag",
  targetId = "area",
  type = 1,
)
private val climbTag = mediaEntityTag(
  id = "climb-tag",
  targetId = "climb",
  type = 0,
)
private val image = mediaFragment(
  id = "image",
  entityTags = listOf(areaTag, climbTag),
)

class DefaultAreaRepositoryTest {

  private val remoteDataSource = FakeAreaRemoteDataSource()
  private val imageRemoteDataSource = FakeAreaImageRemoteDataSource()
  private val imageUploadService = FakeImageUploadService()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val repository = DefaultAreaRepository(
    remoteDataSource = remoteDataSource,
    imageRemoteDataSource = imageRemoteDataSource,
    imageUploadService = imageUploadService,
    coroutineContext = testDispatcher,
  )

  @Test
  fun getAreaFollowsRemoteArea() = runTest(testDispatcher) {
    val area = areaQueryArea(
      areaFragment(
        uuid = "area",
        areaName = "Main Wall",
      ),
    )
    remoteDataSource.setArea("area", Ok(area))

    repository.getArea("area").test {
      assertEquals(Ok(area.toDomainModel()), awaitItem())

      remoteDataSource.setArea("area", Err(Error.Network))
      assertEquals(Err(Error.Network), awaitItem())
    }
  }

  @Test
  fun getAreaReturnsRemoteError() = runTest(testDispatcher) {
    repository.getArea("missing").test {
      assertEquals(Err(Error.HttpError.NotFoundError), awaitItem())
    }
  }

  @Test
  fun updatesAreSentToRemote() = runTest(testDispatcher) {
    assertEquals(
      Ok(Unit),
      repository.updateAreaDescription(
        id = "area",
        description = "Steep",
      ),
    )
    assertEquals(
      Ok(Unit),
      repository.updateAreaLocation(
        id = "area",
        location = "Up the trail",
      ),
    )

    assertEquals(listOf("area" to "Steep"), remoteDataSource.descriptionUpdates)
    assertEquals(listOf("area" to "Up the trail"), remoteDataSource.locationUpdates)
  }

  @Test
  fun updateErrorIsReturned() = runTest(testDispatcher) {
    remoteDataSource.updateResult = Err(Error.Network)

    assertEquals(
      Err(Error.Network),
      repository.updateAreaLocation(
        id = "area",
        location = "Up the trail",
      ),
    )
  }

  @Test
  fun getImagesLoadsPageOfAreaImages() = runTest(testDispatcher) {
    imageRemoteDataSource.pages[null] = Ok(
      areaImagesPage(
        images = listOf(image),
        hasNextPage = true,
      ),
    )

    assertEquals(
      Ok(
        Page(
          items = listOf(image.toDomainModel(targetId = "area")),
          nextKey = "image",
        ),
      ),
      repository.getImages("area").load(null),
    )
  }

  @Test
  fun uploadedImageTaggedWithAreaIsCreated() = runTest(testDispatcher) {
    repository.getImages("area").createdItems.test {
      imageUploadService.uploadResults.emit(Ok(image.toDomainModel()))

      assertEquals(image.toDomainModel(targetId = "area"), awaitItem())
    }
  }

  @Test
  fun uploadedImageNotTaggedWithAreaIsNotCreated() = runTest(testDispatcher) {
    repository.getImages("other").createdItems.test {
      imageUploadService.uploadResults.emit(Ok(image.toDomainModel()))
      imageUploadService.uploadResults.emit(Err(Error.Network))

      expectNoEvents()
    }
  }
}
