package io.openbeta.data.search

import io.openbeta.data.remote.search.SearchDataSource
import io.openbeta.util.common.result.combine
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultSearchService(
  private val coroutineContext: CoroutineContext,
  private val searchDataSource: SearchDataSource,
) : SearchService {

  override suspend fun search(query: String) = withContext(coroutineContext) {
    val areas = async { searchDataSource.searchForAreas(query) }.await()
    val climbs = async { searchDataSource.searchForClimbs(query) }.await()

    return@withContext areas.combine(climbs) { areasSearchResults, climbSearchResults ->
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
