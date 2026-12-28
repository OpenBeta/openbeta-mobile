package io.openbeta.data.search

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.get
import io.openbeta.data.local.download.DownloadedArea
import io.openbeta.data.local.download.DownloadedClimb
import io.openbeta.data.testfixtures.local.FakeDownloadedAreaLocalDataSource
import io.openbeta.data.testfixtures.remote.FakeSearchDataSource
import io.openbeta.network.NetworkMonitor
import io.openbeta.network.NetworkState
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import io.openbeta.data.remote.search.AreaSearchResult as RemoteAreaSearchResult
import io.openbeta.data.remote.search.ClimbSearchResult as RemoteClimbSearchResult

class DefaultSearchServiceTest {

  private val dataSource = FakeSearchDataSource()
  private val downloadedAreaLocalDataSource = FakeDownloadedAreaLocalDataSource()
  private val networkMonitor = FakeNetworkMonitor()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val searchService = DefaultSearchService(
    coroutineContext = testDispatcher,
    searchDataSource = dataSource,
    downloadedAreaLocalDataSource = downloadedAreaLocalDataSource,
    networkMonitor = networkMonitor,
  )

  @Test
  fun searchCombinesAreaAndClimbResults() = runTest(testDispatcher) {
    dataSource.areaResults = Ok(
      listOf(
        RemoteAreaSearchResult(
          id = "area",
          name = "Area",
          pathTokens = listOf("USA", "Utah"),
          totalClimbs = 4,
        ),
      ),
    )
    dataSource.climbResults = Ok(
      listOf(
        RemoteClimbSearchResult(
          id = "climb",
          name = "Climb",
          path = listOf("USA", "Utah"),
          grade = "5.10a",
          types = listOf("sport", "tr"),
        ),
      ),
    )

    assertEquals(
      Ok(
        SearchResults(
          areaSearchResults = listOf(
            AreaSearchResult(
              id = "area",
              name = "Area",
              pathTokens = listOf("USA", "Utah"),
              totalClimbs = 4,
            ),
          ),
          climbSearchResults = listOf(
            ClimbSearchResult(
              id = "climb",
              name = "Climb",
              path = listOf("USA", "Utah"),
              grade = "5.10a",
              type = "sport, tr",
            ),
          ),
        ),
      ),
      searchService.search("utah"),
    )
    assertEquals(listOf("utah", "utah"), dataSource.queries)
  }

  @Test
  fun duplicateResultsAreRemoved() = runTest(testDispatcher) {
    val area = RemoteAreaSearchResult(
      id = "area",
      name = "Area",
      pathTokens = emptyList(),
      totalClimbs = 0,
    )
    dataSource.areaResults = Ok(listOf(area, area.copy(name = "Duplicate")))

    val results = searchService.search("area")

    assertEquals(listOf("Area"), results.get()?.areaSearchResults?.map { it.name })
  }

  @Test
  fun networkErrorSearchesDownloads() = runTest(testDispatcher) {
    dataSource.climbResults = Err(Error.Network)
    downloadedAreaLocalDataSource.putDownload(
      downloadedAreas = listOf(
        DownloadedArea(
          id = "utah",
          name = "Utah",
          path = listOf("USA", "Utah"),
          ancestorIds = listOf("usa", "utah"),
          totalClimbs = 1,
          imageByteSum = 0,
          includesImages = false,
          lastUpdated = 0,
        ),
      ),
      downloadedClimbs = listOf(
        DownloadedClimb(
          id = "climb",
          name = "Utah Crack",
          path = listOf("USA", "Utah"),
          grade = "5.10a",
          types = listOf("TRAD", "DEEP_WATER_SOLO"),
          ancestorIds = listOf("usa", "utah"),
        ),
      ),
    )

    assertEquals(
      Ok(
        SearchResults(
          areaSearchResults = listOf(
            AreaSearchResult(
              id = "utah",
              name = "Utah",
              pathTokens = listOf("USA", "Utah"),
              totalClimbs = 1,
            ),
          ),
          climbSearchResults = listOf(
            ClimbSearchResult(
              id = "climb",
              name = "Utah Crack",
              path = listOf("USA", "Utah"),
              grade = "5.10a",
              type = "trad, deepwatersolo",
            ),
          ),
        ),
      ),
      searchService.search("utah"),
    )
  }

  @Test
  fun offlineSearchOnlySearchesDownloads() = runTest(testDispatcher) {
    networkMonitor.networkState.value = NetworkState.OFFLINE
    downloadedAreaLocalDataSource.putDownload(
      downloadedAreas = listOf(
        DownloadedArea(
          id = "utah",
          name = "Utah",
          path = listOf("USA", "Utah"),
          ancestorIds = listOf("usa", "utah"),
          totalClimbs = 0,
          imageByteSum = 0,
          includesImages = false,
          lastUpdated = 0,
        ),
      ),
      downloadedClimbs = emptyList(),
    )

    val results = searchService.search("utah")

    assertEquals(listOf("utah"), results.get()?.areaSearchResults?.map { it.id })
    assertEquals(emptyList(), dataSource.queries)
  }

  @Test
  fun otherErrorsFailSearch() = runTest(testDispatcher) {
    dataSource.areaResults = Err(Error.HttpError.ForbiddenError)

    assertEquals(Err(Error.HttpError.ForbiddenError), searchService.search("utah"))
  }

  @Test
  fun areaAndClimbSearchesRunAtTheSameTime() = runTest(testDispatcher) {
    dataSource.searchDuration = 1.seconds

    searchService.search("utah")

    assertEquals(1.seconds.inWholeMilliseconds, currentTime)
  }

  @Test
  fun subtitleSkipsMissingValues() {
    val climb = ClimbSearchResult(
      id = "climb",
      name = "Climb",
      path = emptyList(),
      grade = "",
      type = "trad",
    )

    assertEquals("trad", climb.subtitle)
    assertEquals("5.9 • trad", climb.copy(grade = "5.9").subtitle)
  }

  private class FakeNetworkMonitor : NetworkMonitor {

    override val networkState = MutableStateFlow(NetworkState.CONNECTED)
  }
}
