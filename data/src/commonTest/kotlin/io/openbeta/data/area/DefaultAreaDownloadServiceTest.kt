package io.openbeta.data.area

import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.local.download.DownloadedClimb
import io.openbeta.data.location.Location
import io.openbeta.data.map.MapDownloader
import io.openbeta.data.remote.media.ImageDownloadService
import io.openbeta.data.testfixtures.local.FakeDownloadedAreaLocalDataSource
import io.openbeta.data.testfixtures.remote.FakeAreaRemoteDataSource
import io.openbeta.data.testfixtures.remote.areaFragment
import io.openbeta.data.testfixtures.remote.areaQueryArea
import io.openbeta.data.testfixtures.remote.bulkAreaFragment
import io.openbeta.data.testfixtures.remote.climbFragment
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private val mainWallFragment = areaFragment(
  uuid = "area",
  areaName = "Main Wall",
  pathTokens = listOf("USA", "Colorado", "Main Wall"),
  ancestors = listOf("usa", "colorado", "area"),
  totalClimbs = 1,
  leaf = false,
)

private val area = areaQueryArea(mainWallFragment).toDomainModel()

private val bulkAreas = listOf(
  bulkAreaFragment(mainWallFragment),
  bulkAreaFragment(
    areaFragment = areaFragment(
      uuid = "sector",
      areaName = "Sector",
      pathTokens = listOf("USA", "Colorado", "Main Wall", "Sector"),
      ancestors = listOf("usa", "colorado", "area", "sector"),
      totalClimbs = 1,
      lat = 40.5,
      lng = -105.5,
    ),
    climbs = listOf(
      climbFragment(
        uuid = "climb",
        name = "Climb",
        pathTokens = null,
      ),
    ),
  ),
)

private val downloadedArea = DownloadedArea(
  id = "area",
  name = "Main Wall",
  path = listOf("USA", "Colorado", "Main Wall"),
)

class DefaultAreaDownloadServiceTest {

  private val remoteDataSource = FakeAreaRemoteDataSource().apply { downloadResult = Ok(bulkAreas) }
  private val downloadedAreaLocalDataSource = FakeDownloadedAreaLocalDataSource()
  private val imageDownloadService = FakeImageDownloadService()
  private val mapDownloader = FakeMapDownloader()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val service = DefaultAreaDownloadService(
    areaRemoteDataSource = remoteDataSource,
    downloadedAreaLocalDataSource = downloadedAreaLocalDataSource,
    imageDownloadService = imageDownloadService,
    mapDownloader = mapDownloader,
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
  fun mapDownloadFollowsLeafAreasOfDownloadsAndRemovals() = runTest(testDispatcher) {
    mapDownloader.downloadedAreas.test {
      assertEquals(emptyMap(), awaitItem())

      service.downloadArea(
        area = area,
        includeImages = false,
      )
      assertEquals(
        mapOf(
          "area" to listOf(
            Location(
              latitude = 40.5,
              longitude = -105.5,
            ),
          ),
        ),
        awaitItem(),
      )

      service.removeDownloadedArea("area")
      assertEquals(emptyMap(), awaitItem())
    }
  }

  @Test
  fun subAreasAndClimbsAreSavedWithDownload() = runTest(testDispatcher) {
    downloadedAreaLocalDataSource.savedDownloadedClimbs.test {
      assertEquals(emptyList(), awaitItem())

      service.downloadArea(
        area = area,
        includeImages = false,
      )
      assertEquals(
        listOf(
          DownloadedClimb(
            id = "climb",
            name = "Climb",
            path = listOf("USA", "Colorado", "Main Wall", "Sector"),
            grade = "5.10a",
            types = listOf("SPORT"),
            ancestorIds = listOf("usa", "colorado", "area", "sector"),
          ),
        ),
        awaitItem(),
      )
    }
    service.isAreaDownloaded(listOf("sector")).test {
      assertEquals(Ok(true), awaitItem())
    }
  }

  @Test
  fun failedDownloadIsNotRecorded() = runTest(testDispatcher) {
    remoteDataSource.downloadResult = Err(Error.Network)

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
  fun isAreaDownloadedIncludesDownloadedAncestors() = runTest(testDispatcher) {
    service.isAreaDownloaded(listOf("usa", "colorado", "area", "child")).test {
      assertEquals(Ok(false), awaitItem())

      service.downloadArea(
        area = area,
        includeImages = false,
      )
      assertEquals(Ok(true), awaitItem())
    }
  }

  @Test
  fun downloadingAreaIdsFollowDownloads() = runTest(testDispatcher) {
    service.downloadingAreaIds.test {
      assertEquals(emptySet(), awaitItem())

      service.downloadArea(
        area = area,
        includeImages = true,
      )
      assertEquals(setOf("area"), awaitItem())

      imageDownloadService.finishDownload()
      assertEquals(emptySet(), awaitItem())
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

  private val downloadFinished = CompletableDeferred<Unit>()

  fun finishDownload() {
    downloadFinished.complete(Unit)
  }

  override suspend fun download(urls: List<String>) = downloadFinished.await()
}

private class FakeMapDownloader : MapDownloader {

  val downloadedAreas = MutableStateFlow(emptyMap<String, List<Location>>())

  override suspend fun downloadArea(
    areaId: String,
    leafLocations: List<Location>,
  ) {
    downloadedAreas.update { areas -> areas + (areaId to leafLocations) }
  }

  override suspend fun removeArea(areaId: String) {
    downloadedAreas.update { areas -> areas - areaId }
  }
}
