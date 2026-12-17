package io.openbeta.data.area

import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.media.ImageDownloadService
import io.openbeta.data.testfixtures.local.FakeDownloadedAreaLocalDataSource
import io.openbeta.data.testfixtures.remote.FakeAreaRemoteDataSource
import io.openbeta.data.testfixtures.remote.areaFragment
import io.openbeta.data.testfixtures.remote.areaQueryArea
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private val area = areaQueryArea(
  areaFragment(
    uuid = "area",
    areaName = "Main Wall",
    pathTokens = listOf("USA", "Colorado", "Main Wall"),
    ancestors = listOf("usa", "colorado", "area"),
  ),
).toDomainModel()

private val downloadedArea = DownloadedArea(
  id = "area",
  name = "Main Wall",
  path = listOf("USA", "Colorado", "Main Wall"),
)

class DefaultAreaDownloadServiceTest {

  private val remoteDataSource = FakeAreaRemoteDataSource()
  private val downloadedAreaLocalDataSource = FakeDownloadedAreaLocalDataSource()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val service = DefaultAreaDownloadService(
    areaRemoteDataSource = remoteDataSource,
    downloadedAreaLocalDataSource = downloadedAreaLocalDataSource,
    imageDownloadService = FakeImageDownloadService(),
    coroutineContext = testDispatcher,
  )

  @Test
  fun downloadedAreasFollowDownloadsAndRemovals() = runTest(testDispatcher) {
    service.downloadedAreas.test {
      assertEquals(Ok(emptyList()), awaitItem())

      service.downloadArea(
        area = area,
        includeImages = false,
      )
      assertEquals(Ok(listOf(downloadedArea)), awaitItem())

      assertEquals(Ok(Unit), service.removeDownloadedArea("area"))
      assertEquals(Ok(emptyList()), awaitItem())
    }
  }

  @Test
  fun failedDownloadIsNotRecorded() = runTest(testDispatcher) {
    remoteDataSource.updateResult = Err(Error.Network)

    service.downloadResults.test {
      service.downloadArea(
        area = area,
        includeImages = false,
      )

      assertEquals(Err(Error.Network), awaitItem())
    }
    service.downloadedAreas.test {
      assertEquals(Ok(emptyList()), awaitItem())
    }
  }

  @Test
  fun recordingFailureFailsDownload() = runTest(testDispatcher) {
    downloadedAreaLocalDataSource.writeError = Error.DbError.WriteError

    service.downloadResults.test {
      service.downloadArea(
        area = area,
        includeImages = false,
      )

      assertEquals(Err(Error.DbError.WriteError), awaitItem())
    }
  }

  @Test
  fun downloadedAreasReturnReadError() = runTest(testDispatcher) {
    downloadedAreaLocalDataSource.readError = Error.DbError.ReadError

    service.downloadedAreas.test {
      assertEquals(Err(Error.DbError.ReadError), awaitItem())
    }
  }
}

private class FakeImageDownloadService : ImageDownloadService {

  override suspend fun download(urls: List<String>) = Unit
}
