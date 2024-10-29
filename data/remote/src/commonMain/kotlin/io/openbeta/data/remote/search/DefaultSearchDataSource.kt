package io.openbeta.data.remote.search

import io.openbeta.util.common.log.log
import io.openbeta.util.network.safeApiCall

internal class DefaultSearchDataSource(
  private val searchApi: SearchApi,
) : SearchDataSource {

  override suspend fun searchForAreas(query: String) = safeApiCall(
    logger = log,
    name = "Area Search",
  ) {
    searchApi.searchAreas(query)
      .hits
      .map { it.document }
  }

  override suspend fun searchForClimbs(query: String) = safeApiCall(
    logger = log,
    name = "Climb Search",
  ) {
    searchApi.searchClimbs(query)
      .hits
      .map { it.document }
  }
}
