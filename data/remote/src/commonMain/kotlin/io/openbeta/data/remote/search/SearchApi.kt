package io.openbeta.data.remote.search

import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Query

internal interface SearchApi {

  @GET("collections/areas/documents/search")
  suspend fun searchAreas(
    @Query("q")
    query: String,
    @Query("query_by")
    queryBy: String = "name",
    @Query(
      value = "sort_by",
      encoded = true,
    )
    sortBy: String = "_text_match%3Adesc%2CtotalClimbs%3Adesc",
  ): SearchResponse<AreaSearchResult>

  @GET("collections/climbs/documents/search")
  suspend fun searchClimbs(
    @Query("q")
    query: String,
    @Query("query_by")
    queryBy: String = "climbName",
    @Query(
      value = "sort_by",
      encoded = true,
    )
    sortBy: String = "_text_match%3Adesc",
  ): SearchResponse<ClimbSearchResult>
}
