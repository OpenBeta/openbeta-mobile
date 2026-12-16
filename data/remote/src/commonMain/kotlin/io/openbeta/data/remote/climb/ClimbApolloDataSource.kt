package io.openbeta.data.remote.climb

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
import io.openbeta.data.remote.ClimbQuery
import io.openbeta.data.remote.UpdateClimbDescriptionMutation
import io.openbeta.data.remote.UpdateClimbLocationMutation
import io.openbeta.data.remote.UpdateClimbProtectionMutation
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
internal class ClimbApolloDataSource(
  private val apolloClient: ApolloClient,
) : ClimbRemoteDataSource {

  override fun getClimb(id: String): Flow<ErrorOr<ClimbQuery.Climb>> {
    log.i { "Fetching climb with id $id" }

    val query = ClimbQuery(Optional.present(id))
    return apolloClient.query(query)
      .doNotWriteToDisk()
      .fetchPolicy(CacheFirst)
      .watch()
      .filter { it.exception !is CacheMissException }
      .map { response ->
        response.exception?.let { throw it }

        val data = response.data
        val climb = requireNotNull(data?.climb) {
          "No climb found with id $id"
        }
        Ok(climb) as ErrorOr<ClimbQuery.Climb>
      }
      .catch { e ->
        log.e(e) { "Error fetching climb with id $id" }

        emit(Err(e.toApiError()))
      }
  }

  override suspend fun updateClimbDescription(
    id: String,
    description: String,
  ): ErrorOr<Unit> {
    log.i { "Updating description for climb $id" }

    val mutation = UpdateClimbDescriptionMutation(
      id = id,
      description = Optional.present(description),
    )

    val result = apolloClient.mutation(mutation).execute()

    result.exception?.let { e ->
      log.e(e) { "Error updating description of climb $id" }
      return Err(e.toApiError())
    }

    return result.dataAssertNoErrors.updateClimb
      .toResultOr { Error.HttpError.NotFoundError }
      .onErr { log.e { "No climb found with id $id" } }
      .onOk { log.i { "Successfully updated description of climb $id" } }
      .map { }
  }

  override suspend fun updateClimbLocation(
    id: String,
    location: String,
  ): ErrorOr<Unit> {
    log.i { "Updating location for climb $id" }

    val mutation = UpdateClimbLocationMutation(
      id = id,
      location = Optional.present(location),
    )

    val result = apolloClient.mutation(mutation).execute()

    result.exception?.let { e ->
      log.e(e) { "Error updating location of climb $id" }
      return Err(e.toApiError())
    }

    return result.dataAssertNoErrors.updateClimb
      .toResultOr { Error.HttpError.NotFoundError }
      .onErr { log.e { "No climb found with id $id" } }
      .onOk { log.i { "Successfully updated location of climb $id" } }
      .map { }
  }

  override suspend fun updateClimbProtection(
    id: String,
    protection: String,
  ): ErrorOr<Unit> {
    log.i { "Updating protection for climb $id" }

    val mutation = UpdateClimbProtectionMutation(
      id = id,
      protection = Optional.present(protection),
    )

    val result = apolloClient.mutation(mutation)
      .execute()

    result.exception?.let { e ->
      log.e(e) { "Error updating protection of climb $id" }

      return Err(e.toApiError())
    }

    return result.dataAssertNoErrors.updateClimb
      .toResultOr { Error.HttpError.NotFoundError }
      .onErr { log.e { "No climb found with id $id" } }
      .onOk { log.i { "Successfully updated protection of climb $id" } }
      .map { }
  }
}
