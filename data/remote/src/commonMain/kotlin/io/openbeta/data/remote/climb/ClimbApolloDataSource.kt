package io.openbeta.data.remote.climb

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.remote.AddClimbsMutation
import io.openbeta.data.remote.ClimbQuery
import io.openbeta.data.remote.UpdateClimbDescriptionMutation
import io.openbeta.data.remote.UpdateClimbLocationMutation
import io.openbeta.data.remote.UpdateClimbProtectionMutation
import io.openbeta.data.remote.cache.doNotWriteToDisk
import io.openbeta.data.remote.cache.watchCacheAndNetwork
import io.openbeta.data.remote.type.SingleClimbChangeInput
import io.openbeta.data.remote.type.UpdateClimbsInput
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

    val updatedClimb = result.dataAssertNoErrors.updateClimb
    requireNotNull(updatedClimb) { "No climb found with id $id" }

    log.i { "Successfully updated description of climb $id" }
    return Ok(Unit)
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

    val updatedClimb = result.dataAssertNoErrors.updateClimb
    requireNotNull(updatedClimb) { "No climb found with id $id" }

    log.i { "Successfully updated location of climb $id" }
    return Ok(Unit)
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

    requireNotNull(result.dataAssertNoErrors.updateClimb) {
      "No climb found with id $id"
    }

    log.i { "Successfully updated protection of climb $id" }

    return Ok(Unit)
  }

  override suspend fun addClimb(
    areaId: String,
    climb: SingleClimbChangeInput,
  ): ErrorOr<String> {
    log.i { "Adding climb to area $areaId" }

    val mutation = AddClimbsMutation(
      UpdateClimbsInput(
        parentId = areaId,
        changes = Optional.present(listOf(climb)),
      ),
    )

    val result = apolloClient.mutation(mutation).execute()
    val exception = result.exception
    val errors = result.errors.orEmpty()
    val climbId = result.data?.updateClimbs?.firstOrNull()

    return when {
      exception != null -> {
        log.e(exception) { "Error adding climb to area $areaId" }
        Err(exception.toApiError())
      }
      errors.isNotEmpty() -> {
        log.e { "Error adding climb to area $areaId: ${errors.joinToString { error -> error.message }}" }
        Err(Error.HttpError.UnknownError)
      }
      climbId == null -> {
        log.e { "No climb id returned when adding climb to area $areaId" }
        Err(Error.HttpError.UnknownError)
      }
      else -> {
        log.i { "Successfully added climb $climbId to area $areaId" }
        Ok(climbId)
      }
    }
  }
}
