package io.openbeta.data.remote.search

import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.network.toApiError

internal class DefaultSearchDataSource(
  private val searchApi: SearchApi,
) : SearchDataSource {

  @Suppress("detekt:TooGenericExceptionCaught", "detekt:SuspendFunSwallowedCancellation")
  override suspend fun searchForAreas(query: String) = try {
    val hits = searchApi.searchAreas(query).hits
    Result.success(hits.map { it.document as AreaSearchResult })
  } catch (e: Exception) {
    val error = e.toApiError()
    log.e(e) { "Error searching for areas: $error" }

    Result.failure(error)
  }

  @Suppress("detekt:TooGenericExceptionCaught", "detekt:SuspendFunSwallowedCancellation")
  override suspend fun searchForClimbs(query: String) = try {
    val hits = searchApi.searchClimbs(query).hits
    Result.success(hits.map { it.document as ClimbSearchResult })
  } catch (e: Exception) {
    val error = e.toApiError()
    log.e(e) { "Error searching for climbs: $error" }

    Result.failure(error)
  }
}
