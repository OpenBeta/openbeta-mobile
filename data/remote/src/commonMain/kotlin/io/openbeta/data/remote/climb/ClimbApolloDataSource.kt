package io.openbeta.data.remote.climb

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.map
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import com.github.michaelbull.result.toResultOr
import io.openbeta.data.remote.ClimbQuery
import io.openbeta.data.remote.RateClimbMutation
import io.openbeta.data.remote.RemoveClimbRatingMutation
import io.openbeta.data.remote.UpdateClimbDescriptionMutation
import io.openbeta.data.remote.UpdateClimbDetailsMutation
import io.openbeta.data.remote.UpdateClimbLocationMutation
import io.openbeta.data.remote.UpdateClimbPitchesMutation
import io.openbeta.data.remote.UpdateClimbProtectionMutation
import io.openbeta.data.remote.cache.doNotWriteToDisk
import io.openbeta.data.remote.cache.watchCacheAndNetwork
import io.openbeta.data.remote.toResult
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import io.openbeta.util.network.toApiError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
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
      .watchCacheAndNetwork()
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

  override suspend fun updateClimbDetails(mutation: UpdateClimbDetailsMutation): ErrorOr<Unit> {
    val id = mutation.id
    log.i { "Updating details for climb $id" }

    return apolloClient.mutation(mutation)
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error updating details of climb $id" } }
      .mapError { it.toApiError() }
      .andThen { data -> data.updateClimb.toResultOr { Error.HttpError.NotFoundError } }
      .onOk { log.i { "Successfully updated details of climb $id" } }
      .map { }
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

    return apolloClient.mutation(mutation)
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error updating description of climb $id" } }
      .mapError { it.toApiError() }
      .andThen { data -> data.updateClimb.toResultOr { Error.HttpError.NotFoundError } }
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

    return apolloClient.mutation(mutation)
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error updating location of climb $id" } }
      .mapError { it.toApiError() }
      .andThen { data -> data.updateClimb.toResultOr { Error.HttpError.NotFoundError } }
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

    return apolloClient.mutation(mutation)
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error updating protection of climb $id" } }
      .mapError { it.toApiError() }
      .andThen { data -> data.updateClimb.toResultOr { Error.HttpError.NotFoundError } }
      .onOk { log.i { "Successfully updated protection of climb $id" } }
      .map { }
  }

  override suspend fun updateClimbPitches(mutation: UpdateClimbPitchesMutation): ErrorOr<Unit> {
    val id = mutation.id
    log.i { "Updating pitches for climb $id" }

    return apolloClient.mutation(mutation)
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error updating pitches of climb $id" } }
      .mapError { it.toApiError() }
      .andThen { data -> data.updateClimb.toResultOr { Error.HttpError.NotFoundError } }
      .onOk { log.i { "Successfully updated pitches of climb $id" } }
      .map { }
  }

  override suspend fun rateClimb(
    id: String,
    rating: Int,
  ): ErrorOr<Unit> {
    log.i { "Rating climb $id" }

    val mutation = RateClimbMutation(
      climbId = id,
      rating = rating,
    )

    return apolloClient.mutation(mutation)
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error rating climb $id" } }
      .mapError { it.toApiError() }
      .andThen { data -> data.rateClimb.toResultOr { Error.HttpError.NotFoundError } }
      .onOk { log.i { "Successfully rated climb $id" } }
      .map { }
  }

  override suspend fun removeClimbRating(id: String): ErrorOr<Unit> {
    log.i { "Removing rating of climb $id" }

    return apolloClient.mutation(RemoveClimbRatingMutation(id))
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error removing rating of climb $id" } }
      .mapError { it.toApiError() }
      .andThen { data -> data.removeClimbRating.toResultOr { Error.HttpError.NotFoundError } }
      .onOk { log.i { "Successfully removed rating of climb $id" } }
      .map { }
  }
}
