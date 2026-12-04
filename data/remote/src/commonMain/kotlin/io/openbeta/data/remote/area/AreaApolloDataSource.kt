package io.openbeta.data.remote.area

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.FetchPolicy.CacheFirst
import com.apollographql.apollo.cache.normalized.fetchPolicy
import com.apollographql.apollo.cache.normalized.watch
import com.apollographql.apollo.exception.CacheMissException
import io.openbeta.data.remote.AreaMediaQuery
import io.openbeta.data.remote.AreaQuery
import io.openbeta.data.remote.BulkAreaQuery
import io.openbeta.data.remote.UpdateAreaDescriptionMutation
import io.openbeta.data.remote.UpdateAreaLocationMutation
import io.openbeta.data.remote.cache.doNotWriteToDisk
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.network.toApiError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

@Suppress("detekt:StringLiteralDuplication")
internal class AreaApolloDataSource(
  private val apolloClient: ApolloClient,
) : AreaRemoteDataSource {

  override fun getArea(id: String): Flow<Result<AreaQuery.Area>> {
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
        Result.success(area) as Result<AreaQuery.Area>
      }
      .catch { e ->
        log.e(e) { "Error fetching area with id $id" }
        val error = e.toApiError()
        emit(Result.failure(error))
      }
  }

  override suspend fun downloadArea(ancestors: List<String>): Result<Unit> {
    log.i { "Downloading area with ancestors: $ancestors" }

    val query = BulkAreaQuery(ancestors)
    val response = apolloClient.query(query).execute()

    response.exception?.let { e ->
      log.e(e) { "Error downloading area with ancestors $ancestors" }
      return Result.failure(e.toApiError())
    }

    val areas = response.dataAssertNoErrors.bulkAreas?.filterNotNull()
    require(!areas.isNullOrEmpty()) { "No area found with ancestors $ancestors" }

    log.i { "Successfully downloaded area with ancestors: $ancestors" }
    return Result.success(Unit)
  }

  override suspend fun downloadAreaMediaMetadata(
    ancestors: List<String>,
    areaId: String,
  ): Result<List<AreaMediaQuery.Medium>> {
    log.i { "Downloading media metadata for area $areaId" }

    val query = AreaMediaQuery(ancestors = ancestors)
    val response = apolloClient.query(query).execute()

    response.exception?.let { e ->
      log.e(e) { "Error downloading media metadata for area $areaId" }
      return Result.failure(e.toApiError())
    }

    val areas = response.dataAssertNoErrors.bulkAreas?.filterNotNull()
    require(!areas.isNullOrEmpty()) { "No area found with id $areaId" }

    log.i { "Successfully downloaded media metadata for area $areaId" }

    val media = areas.flatMap { area -> area.mediaFilterNotNull().orEmpty() }
    return Result.success(media)
  }

  override suspend fun updateAreaDescription(
    id: String,
    description: String,
  ): Result<Unit> {
    log.i { "Updating description for area $id" }

    val mutation = UpdateAreaDescriptionMutation(
      uuid = id,
      description = Optional.present(description),
    )

    val result = apolloClient.mutation(mutation).execute()

    result.exception?.let { e ->
      log.e(e) { "Error updating description of area $id" }
      return Result.failure(e.toApiError())
    }

    val updatedArea = result.dataAssertNoErrors.updateArea
    requireNotNull(updatedArea) { "No area found with id $id" }

    log.i { "Successfully updated description of area $id" }
    return Result.success(Unit)
  }

  override suspend fun updateAreaLocation(
    id: String,
    location: String,
  ): Result<Unit> {
    log.i { "Updating location for area $id" }

    val mutation = UpdateAreaLocationMutation(
      uuid = id,
      areaLocation = Optional.present(location),
    )

    val result = apolloClient.mutation(mutation).execute()

    result.exception?.let { e ->
      log.e(e) { "Error updating location of area $id" }
      return Result.failure(e.toApiError())
    }

    val updatedArea = result.dataAssertNoErrors.updateArea
    requireNotNull(updatedArea) { "No area found with id $id" }

    log.i { "Successfully updated location of area $id" }
    return Result.success(Unit)
  }
}
