package io.openbeta.data.remote.search

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.log.log
import io.openbeta.util.network.toApiError

internal class DefaultSearchDataSource(
  private val searchApi: SearchApi,
) : SearchDataSource {

  @Suppress("detekt:TooGenericExceptionCaught", "detekt:SuspendFunSwallowedCancellation")
  override suspend fun searchForAreas(query: String) = try {
    val hits = searchApi.searchAreas(query).hits
    Ok(hits.map { it.document })
  } catch (e: Exception) {
    val error = e.toApiError()
    log.e(e) { "Error searching for areas: $error" }

    Err(error)
  }

  @Suppress("detekt:TooGenericExceptionCaught", "detekt:SuspendFunSwallowedCancellation")
  override suspend fun searchForClimbs(query: String) = try {
    val hits = searchApi.searchClimbs(query).hits
    Ok(hits.map { it.document })
  } catch (e: Exception) {
    val error = e.toApiError()
    log.e(e) { "Error searching for climbs: $error" }

    Err(error)
  }
}
