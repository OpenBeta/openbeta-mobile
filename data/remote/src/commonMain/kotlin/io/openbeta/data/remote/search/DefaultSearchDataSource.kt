package io.openbeta.data.remote.search

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.utils.io.errors.IOException
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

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
  } catch (e: ClientRequestException) {
    log.e(e) { "Client request error while searching for areas" }

    Result.failure(Error.HttpError)
  } catch (e: ServerResponseException) {
    e.response.status
    log.e(e) { "Server response error while searching for areas" }

    Result.failure(Error.HttpError)
  }

  override suspend fun searchForClimbs(query: String) = try {
    searchApi.searchClimbs(query)
      .hits
      .map { it.document }
      .let { Result.success(it) }
  } catch (e: IOException) {
    log.e(e) { "Network error while searching for climbs" }

    Result.failure(Error.Network)
  } catch (e: ClientRequestException) {
    log.e(e) { "Client request error while searching for climbs" }

    Result.failure(Error.HttpError)
  } catch (e: ServerResponseException) {
    e.response.status
    log.e(e) { "Server response error while searching for climbs" }

    Result.failure(Error.HttpError)
  }
}
