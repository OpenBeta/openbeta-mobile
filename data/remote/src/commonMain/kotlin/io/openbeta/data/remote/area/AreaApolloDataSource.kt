package io.openbeta.data.remote.area

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.exception.CacheMissException
import com.apollographql.cache.normalized.FetchPolicy.CacheFirst
import com.apollographql.cache.normalized.fetchPolicy
import com.apollographql.cache.normalized.watch
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.map
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import com.github.michaelbull.result.toResultOr
import io.openbeta.data.remote.AreaMediaQuery
import io.openbeta.data.remote.AreaQuery
import io.openbeta.data.remote.BulkAreaQuery
import io.openbeta.data.remote.UpdateAreaDescriptionMutation
import io.openbeta.data.remote.UpdateAreaLocationMutation
import io.openbeta.data.remote.cache.doNotWriteToDisk
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import io.openbeta.util.network.toApiError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

@Suppress("detekt:StringLiteralDuplication")
internal class AreaApolloDataSource(
  private val apolloClient: ApolloClient,
) : AreaRemoteDataSource {

  override fun getArea(id: String): Flow<ErrorOr<AreaQuery.Area>> {
    log.i { "Fetching area with id $id" }

    val query = AreaQuery(Optional.present(id))
    return apolloClient.query(query)
      .doNotWriteToDisk()
      .fetchPolicy(CacheFirst)
      .watch()
      .filter { it.exception !is CacheMissException }
      .map { response ->
        response.exception?.let { throw it }

        val data = response.data
        val area = requireNotNull(data?.area) {
          "No area found with id $id"
        }
        Ok(area) as ErrorOr<AreaQuery.Area>
      }
      .catch { e ->
        log.e(e) { "Error fetching area with id $id" }
        val error = e.toApiError()
        emit(Err(error))
      }
  }

  override suspend fun downloadArea(ancestors: List<String>): ErrorOr<Unit> {
    log.i { "Downloading area with ancestors: $ancestors" }

    val query = BulkAreaQuery(ancestors)
    val response = apolloClient.query(query).execute()

    response.exception?.let { e ->
      log.e(e) { "Error downloading area with ancestors $ancestors" }
      return Err(e.toApiError())
    }

    val areas = response.dataAssertNoErrors.bulkAreas?.filterNotNull()
    return areas.takeUnless { it.isNullOrEmpty() }
      .toResultOr { Error.HttpError.NotFoundError }
      .onErr { log.e { "No area found with ancestors $ancestors" } }
      .onOk { log.i { "Successfully downloaded area with ancestors: $ancestors" } }
      .map { }
  }

  override suspend fun downloadAreaMediaMetadata(
    ancestors: List<String>,
    areaId: String,
  ): ErrorOr<List<AreaMediaQuery.Medium>> {
    log.i { "Downloading media metadata for area $areaId" }

    val query = AreaMediaQuery(ancestors = ancestors)
    val response = apolloClient.query(query).execute()

    response.exception?.let { e ->
      log.e(e) { "Error downloading media metadata for area $areaId" }
      return Err(e.toApiError())
    }

    val areas = response.dataAssertNoErrors.bulkAreas?.filterNotNull()
    return areas.takeUnless { it.isNullOrEmpty() }
      .toResultOr { Error.HttpError.NotFoundError }
      .onErr { log.e { "No area found with id $areaId" } }
      .onOk { log.i { "Successfully downloaded media metadata for area $areaId" } }
      .map { foundAreas -> foundAreas.flatMap { area -> area.mediaFilterNotNull().orEmpty() } }
  }

  override suspend fun updateAreaDescription(
    id: String,
    description: String,
  ): ErrorOr<Unit> {
    log.i { "Updating description for area $id" }

    val mutation = UpdateAreaDescriptionMutation(
      uuid = id,
      description = Optional.present(description),
    )

    val result = apolloClient.mutation(mutation).execute()

    result.exception?.let { e ->
      log.e(e) { "Error updating description of area $id" }
      return Err(e.toApiError())
    }

    return result.dataAssertNoErrors.updateArea
      .toResultOr { Error.HttpError.NotFoundError }
      .onErr { log.e { "No area found with id $id" } }
      .onOk { log.i { "Successfully updated description of area $id" } }
      .map { }
  }

  override suspend fun updateAreaLocation(
    id: String,
    location: String,
  ): ErrorOr<Unit> {
    log.i { "Updating location for area $id" }

    val mutation = UpdateAreaLocationMutation(
      uuid = id,
      areaLocation = Optional.present(location),
    )

    val result = apolloClient.mutation(mutation).execute()

    result.exception?.let { e ->
      log.e(e) { "Error updating location of area $id" }
      return Err(e.toApiError())
    }

    return result.dataAssertNoErrors.updateArea
      .toResultOr { Error.HttpError.NotFoundError }
      .onErr { log.e { "No area found with id $id" } }
      .onOk { log.i { "Successfully updated location of area $id" } }
      .map { }
  }
}
