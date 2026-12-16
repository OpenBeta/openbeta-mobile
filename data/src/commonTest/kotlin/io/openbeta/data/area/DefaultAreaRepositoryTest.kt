package io.openbeta.data.area

import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.testfixtures.remote.FakeAreaRemoteDataSource
import io.openbeta.data.testfixtures.remote.areaFragment
import io.openbeta.data.testfixtures.remote.areaQueryArea
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultAreaRepositoryTest {

  private val remoteDataSource = FakeAreaRemoteDataSource()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val repository = DefaultAreaRepository(
    remoteDataSource = remoteDataSource,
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
}
