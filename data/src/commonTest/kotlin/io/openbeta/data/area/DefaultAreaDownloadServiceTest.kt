package io.openbeta.data.area

import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.local.download.DownloadedClimb
import io.openbeta.data.media.MEDIA_BASE_URL
import io.openbeta.data.remote.area.CachedMedia
import io.openbeta.data.remote.media.ImageDownloadService
import io.openbeta.data.testfixtures.local.FakeDownloadedAreaLocalDataSource
import io.openbeta.data.testfixtures.remote.FakeAreaRemoteDataSource
import io.openbeta.data.testfixtures.remote.areaFragment
import io.openbeta.data.testfixtures.remote.areaQueryArea
import io.openbeta.data.testfixtures.remote.bulkAreaFragment
import io.openbeta.data.testfixtures.remote.climbFragment
import io.openbeta.util.common.date.toLocalDate
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import io.openbeta.data.local.download.DownloadedArea as LocalDownloadedArea

private val downloadTime = Instant.parse("2024-01-31T12:00:00Z")

private val mainWallFragment = areaFragment(
  uuid = "area",
  areaName = "Main Wall",
  imageByteSum = 2_048,
  pathTokens = listOf("USA", "Colorado", "Main Wall"),
  ancestors = listOf("usa", "colorado", "area"),
  totalClimbs = 1,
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

private val otherDownloadedArea = LocalDownloadedArea(
  id = "other",
  name = "Other",
  path = listOf("USA", "Other"),
  ancestorIds = listOf(
    "usa",
    "other",
  ),
  totalClimbs = 0,
  imageByteSum = 0,
  includesImages = false,
  lastUpdated = 0,
)

private val downloadedArea = DownloadedArea(
  id = "area",
  name = "Main Wall",
  path = listOf("USA", "Colorado", "Main Wall"),
  ancestorIds = listOf("usa", "colorado", "area"),
  imageByteSum = 2_048,
  includesImages = false,
  lastUpdated = downloadTime.toEpochMilliseconds().toLocalDate(),
)

class DefaultAreaDownloadServiceTest {

  private val remoteDataSource = FakeAreaRemoteDataSource().apply { downloadResult = Ok(bulkAreas) }
  private val downloadedAreaLocalDataSource = FakeDownloadedAreaLocalDataSource()
  private val imageDownloadService = FakeImageDownloadService()
  private val testDispatcher = UnconfinedTestDispatcher()
  private var now = downloadTime
  private val service = DefaultAreaDownloadService(
    areaRemoteDataSource = remoteDataSource,
    downloadedAreaLocalDataSource = downloadedAreaLocalDataSource,
    imageDownloadService = imageDownloadService,
    coroutineContext = testDispatcher,
    clock = object : Clock {
      override fun now() = now
    },
  )

  @Test
  fun downloadedAreasFollowDownloadsAndRemovals() = runTest(testDispatcher) {
    service.downloadedAreas.test {
      assertEquals(Ok(emptyList()), awaitItem())

      service.downloadArea(
        id = area.id,
        ancestorIds = area.ancestorIds,
        includeImages = false,
      )
      assertEquals(Ok(listOf(downloadedArea)), awaitItem())

      assertEquals(Ok(Unit), service.removeDownloadedArea("area"))
      assertEquals(Ok(emptyList()), awaitItem())
    }
  }

  @Test
  fun downloadingAgainReplacesDownload() = runTest(testDispatcher) {
    service.downloadArea(
      id = area.id,
      ancestorIds = area.ancestorIds,
      includeImages = false,
    )
    remoteDataSource.downloadResult = Ok(listOf(bulkAreaFragment(mainWallFragment.copy(areaName = "Renamed"))))

    service.downloadArea(
      id = area.id,
      ancestorIds = area.ancestorIds,
      includeImages = false,
    )

    assertEquals(List(2) { listOf("usa", "colorado", "area") }, remoteDataSource.downloads)
    assertEquals(emptyList(), downloadedAreaLocalDataSource.savedDownloadedClimbs.value)
    service.downloadedAreas.test {
      assertEquals(Ok(listOf(downloadedArea.copy(name = "Renamed"))), awaitItem())
    }
  }

  @Test
  fun downloadingAgainChangesLastUpdated() = runTest(testDispatcher) {
    service.downloadArea(
      id = area.id,
      ancestorIds = area.ancestorIds,
      includeImages = false,
    )
    now = downloadTime + 2.days

    service.downloadArea(
      id = area.id,
      ancestorIds = area.ancestorIds,
      includeImages = false,
    )

    service.downloadedAreas.test {
      assertEquals(
        Ok(listOf(downloadedArea.copy(lastUpdated = now.toEpochMilliseconds().toLocalDate()))),
        awaitItem(),
      )
    }
  }

  @Test
  fun downloadingAgainKeepsAlphabeticalOrder() = runTest(testDispatcher) {
    service.downloadArea(
      id = area.id,
      ancestorIds = area.ancestorIds,
      includeImages = false,
    )
    downloadedAreaLocalDataSource.putDownload(
      downloadedAreas = listOf(otherDownloadedArea),
      downloadedClimbs = emptyList(),
    )

    service.downloadArea(
      id = area.id,
      ancestorIds = area.ancestorIds,
      includeImages = false,
    )

    service.downloadedAreas.test {
      assertEquals(
        Ok(
          listOf(
            downloadedArea,
            otherDownloadedArea.toDomainModel(),
          ),
        ),
        awaitItem(),
      )
    }
  }

  @Test
  fun imagesAreOnlyDownloadedWhenIncluded() = runTest(testDispatcher) {
    service.downloadArea(
      id = area.id,
      ancestorIds = area.ancestorIds,
      includeImages = false,
    )
    assertEquals(emptySet(), service.downloadingAreaIds.value)

    service.downloadArea(
      id = area.id,
      ancestorIds = area.ancestorIds,
      includeImages = true,
    )
    assertEquals(setOf("area"), service.downloadingAreaIds.value)

    imageDownloadService.finishDownload()
    service.downloadedAreas.test {
      assertEquals(Ok(listOf(downloadedArea.copy(includesImages = true))), awaitItem())
    }
  }

  @Test
  fun failedDownloadKeepsExistingDownload() = runTest(testDispatcher) {
    service.downloadArea(
      id = area.id,
      ancestorIds = area.ancestorIds,
      includeImages = false,
    )
    remoteDataSource.downloadResult = Err(Error.Network)

    service.downloadArea(
      id = area.id,
      ancestorIds = area.ancestorIds,
      includeImages = false,
    )

    service.downloadedAreas.test {
      assertEquals(Ok(listOf(downloadedArea)), awaitItem())
    }
  }

  @Test
  fun removingDownloadRemovesAreaAndMediaOnlyTaggedInRemovedAreasFromCache() = runTest(testDispatcher) {
    downloadedAreaLocalDataSource.putDownload(
      downloadedAreas = listOf(otherDownloadedArea),
      downloadedClimbs = emptyList(),
    )
    remoteDataSource.cachedMedia = listOf(
      CachedMedia(
        id = "orphaned",
        mediaUrl = "/orphaned.jpg",
        targetIds = setOf(
          "climb",
          "not-downloaded",
        ),
      ),
      CachedMedia(
        id = "shared",
        mediaUrl = "/shared.jpg",
        targetIds = setOf(
          "climb",
          "other",
        ),
      ),
    )

    assertEquals(Ok(Unit), service.removeDownloadedArea("area"))
    assertEquals(listOf("area" to listOf("orphaned")), remoteDataSource.cacheRemovals)
    assertEquals(listOf("$MEDIA_BASE_URL/orphaned.jpg"), imageDownloadService.removedUrls)
  }

  @Test
  fun failedRemovalKeepsAreaInCache() = runTest(testDispatcher) {
    downloadedAreaLocalDataSource.writeError = Error.DbError.WriteError

    assertEquals(Err(Error.DbError.WriteError), service.removeDownloadedArea("area"))
    assertEquals(emptyList(), remoteDataSource.cacheRemovals)
    assertEquals(emptyList(), imageDownloadService.removedUrls)
  }

  @Test
  fun subAreasAndClimbsAreSavedWithDownload() = runTest(testDispatcher) {
    downloadedAreaLocalDataSource.savedDownloadedClimbs.test {
      assertEquals(emptyList(), awaitItem())

      service.downloadArea(
        id = area.id,
        ancestorIds = area.ancestorIds,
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
        id = area.id,
        ancestorIds = area.ancestorIds,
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
        id = area.id,
        ancestorIds = area.ancestorIds,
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
        id = area.id,
        ancestorIds = area.ancestorIds,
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
        id = area.id,
        ancestorIds = area.ancestorIds,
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

  val removedUrls = mutableListOf<String>()

  fun finishDownload() {
    downloadFinished.complete(Unit)
  }

  override suspend fun download(urls: List<String>) = downloadFinished.await()

  override suspend fun remove(urls: List<String>) {
    removedUrls += urls
  }
}
