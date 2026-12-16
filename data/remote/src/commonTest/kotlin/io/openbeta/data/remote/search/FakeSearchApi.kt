package io.openbeta.data.remote.search

internal class FakeSearchApi : SearchApi {

  var areas = emptyList<AreaSearchResult>()
  var climbs = emptyList<ClimbSearchResult>()
  var error: Throwable? = null

  override suspend fun searchAreas(
    query: String,
    queryBy: String,
    sortBy: String,
  ): SearchResponse<AreaSearchResult> {
    error?.let { throw it }
    return SearchResponse(hits = areas.map { SearchResponse.Hit(it) })
  }

  override suspend fun searchClimbs(
    query: String,
    queryBy: String,
    sortBy: String,
  ): SearchResponse<ClimbSearchResult> {
    error?.let { throw it }
    return SearchResponse(hits = climbs.map { SearchResponse.Hit(it) })
  }
}
