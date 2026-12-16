package io.openbeta.data.search

import com.github.michaelbull.result.zip
import io.openbeta.data.remote.search.SearchDataSource
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultSearchService(
  private val coroutineContext: CoroutineContext,
  private val searchDataSource: SearchDataSource,
) : SearchService {

  override suspend fun search(query: String) = withContext(coroutineContext) {
    val areas = async { searchDataSource.searchForAreas(query) }
    val climbs = async { searchDataSource.searchForClimbs(query) }

    return@withContext zip(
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
}
