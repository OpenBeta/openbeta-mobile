package io.openbeta.data.search

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.orElse
import com.github.michaelbull.result.zip
import io.openbeta.data.local.download.DownloadedAreaLocalDataSource
import io.openbeta.data.remote.search.SearchDataSource
import io.openbeta.network.NetworkMonitor
import io.openbeta.network.NetworkState
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultSearchService(
  private val coroutineContext: CoroutineContext,
  private val searchDataSource: SearchDataSource,
  private val downloadedAreaLocalDataSource: DownloadedAreaLocalDataSource,
  private val networkMonitor: NetworkMonitor,
) : SearchService {

  override suspend fun search(query: String) = withContext(coroutineContext) {
    if (networkMonitor.networkState.value == NetworkState.OFFLINE) {
      searchDownloads(query)
    } else {
      searchRemote(query).orElse { error ->
        if (error is Error.Network) searchDownloads(query) else Err(error)
      }
    }
  }

  private suspend fun searchRemote(query: String) = coroutineScope {
    val areas = async { searchDataSource.searchForAreas(query) }
    val climbs = async { searchDataSource.searchForClimbs(query) }

    zip(
      { areas.await() },
      { climbs.await() },
    ) { areasSearchResults, climbSearchResults ->
      SearchResults(
        areaSearchResults = areasSearchResults
          .distinctBy { it.id }
          .mapToDomainModels(),
        climbSearchResults = climbSearchResults
          .distinctBy { it.id }
          .mapToDomainModels(),
      )
    }
  }

  private suspend fun searchDownloads(query: String) = zip(
    { downloadedAreaLocalDataSource.searchDownloadedAreas(query) },
    { downloadedAreaLocalDataSource.searchDownloadedClimbs(query) },
  ) { downloadedAreas, downloadedClimbs ->
    SearchResults(
      areaSearchResults = downloadedAreas.map { it.toAreaSearchResult() },
      climbSearchResults = downloadedClimbs.map { it.toClimbSearchResult() },
    )
  }
}
