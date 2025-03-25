package io.openbeta.data.remote.area

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.memoryCacheOnly
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloNetworkException
import io.openbeta.data.remote.AreaQuery
import io.openbeta.data.remote.BulkAreaQuery
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

internal class AreaApolloDataSource(
  private val apolloClient: ApolloClient,
) : AreaRemoteDataSource {

  override suspend fun getArea(id: String) = try {
    log.i { "Fetching area with id: $id" }

    val query = AreaQuery(Optional.present(id))
    val response = apolloClient.query(query)
      .memoryCacheOnly(true)
      .execute()
      .dataAssertNoErrors

    requireNotNull(response.area) {
      "No area found with id $id"
    }.let { Result.success(it) }
  } catch (e: ApolloNetworkException) {
    log.e(e) { "Error fetching area with id $id" }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) { "Error fetching area with id $id" }

    Result.failure(Error.HttpError.UnknownError)
  } catch (e: IllegalArgumentException) {
    log.e(e) { "Error fetching area with id $id" }

    Result.failure(Error.HttpError.NotFoundError)
  }

  override suspend fun downloadArea(ancestors: List<String>) = try {
    log.i { "Downloading area with ancestors: $ancestors" }

    val query = BulkAreaQuery(ancestors)
    val response = apolloClient.query(query)
      .memoryCacheOnly(false)
      .execute()
      .dataAssertNoErrors

    val areas = response.bulkAreas?.filterNotNull()
    require(!areas.isNullOrEmpty()) { "No area found with ancestors $ancestors" }

    log.i { "Successfully downloaded area with ancestors: $ancestors" }

    Result.success(Unit)
  } catch (e: ApolloNetworkException) {
    log.e(e) { "Error downloading area with ancestors $ancestors" }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) { "Error downloading area with ancestors $ancestors" }

    Result.failure(Error.HttpError.UnknownError)
  } catch (e: IllegalArgumentException) {
    log.e(e) { "Error downloading area with ancestors $ancestors" }

    Result.failure(Error.HttpError.NotFoundError)
  }
}
