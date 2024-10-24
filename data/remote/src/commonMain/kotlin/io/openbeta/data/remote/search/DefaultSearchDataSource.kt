package io.openbeta.data.remote.search

import io.ktor.client.plugins.ResponseException
import io.ktor.utils.io.errors.IOException
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.network.toHttpError

internal class DefaultSearchDataSource(
  private val searchApi: SearchApi,
) : SearchDataSource {

  override suspend fun searchForAreas(query: String) = try {
    searchApi.searchAreas(query)
      .hits
      .map { it.document }
      .let { Result.success(it) }
  } catch (e: IOException) {
    log.e(e) { "Network error while searching for areas" }

    Result.failure(Error.Network)
  } catch (e: ResponseException) {
    log.e(e) { "Error while searching for areas" }

    Result.failure(e.toHttpError())
  }

  override suspend fun searchForClimbs(query: String) = try {
    searchApi.searchClimbs(query)
      .hits
      .map { it.document }
      .let { Result.success(it) }
  } catch (e: IOException) {
    log.e(e) { "Network error while searching for climbs" }

    Result.failure(Error.Network)
  } catch (e: ResponseException) {
    log.e(e) { "Error while searching for areas" }

    Result.failure(e.toHttpError())
  }
}
