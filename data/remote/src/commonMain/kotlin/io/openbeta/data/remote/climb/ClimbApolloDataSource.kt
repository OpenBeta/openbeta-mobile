package io.openbeta.data.remote.climb

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.FetchPolicy.CacheFirst
import com.apollographql.apollo.cache.normalized.fetchPolicy
import com.apollographql.apollo.cache.normalized.watch
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloNetworkException
import com.apollographql.apollo.exception.CacheMissException
import io.openbeta.data.remote.ClimbQuery
import io.openbeta.data.remote.UpdateClimbDescriptionMutation
import io.openbeta.data.remote.UpdateClimbLocationMutation
import io.openbeta.data.remote.UpdateClimbProtectionMutation
import io.openbeta.data.remote.cache.doNotWriteToDisk
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

internal class ClimbApolloDataSource(
  private val apolloClient: ApolloClient,
) : ClimbRemoteDataSource {

  override fun getClimb(id: String): Flow<Result<ClimbQuery.Climb>> {
    log.i { "Fetching climb with id $id" }

    val query = ClimbQuery(Optional.present(id))
    return apolloClient.query(query)
      .doNotWriteToDisk()
      .fetchPolicy(CacheFirst)
      .watch()
      .filter { it.exception !is CacheMissException }
      .map { response ->
        response.exception?.let { throw it }

        val climb = requireNotNull(response.data?.climb) {
          "No climb found with id $id"
        }
        Result.success(climb) as Result<ClimbQuery.Climb>
      }
      .catch { e ->
        log.e(e) { "Error fetching climb with id $id" }

        val error = when (e) {
          is ApolloNetworkException -> Error.Network
          is ApolloException -> Error.HttpError.UnknownError
          is IllegalArgumentException -> Error.HttpError.NotFoundError
          else -> throw e
        }
        emit(Result.failure(error))
      }
  }

  override suspend fun updateClimbDescription(
    id: String,
    description: String,
  ) = try {
    log.i { "Updating description for climb $id" }

    val mutation = UpdateClimbDescriptionMutation(
      id = id,
      description = Optional.present(description),
    )

    val result = apolloClient.mutation(mutation)
      .execute()
      .dataAssertNoErrors

    requireNotNull(result.updateClimb) {
      "No climb found with id $id"
    }

    log.i { "Successfully updated description of climb $id" }

    Result.success(Unit)
  } catch (e: ApolloNetworkException) {
    log.e(e) { "Error updating description of climb $id" }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) { "Error updating description of climb $id" }

    Result.failure(Error.HttpError.UnknownError)
  } catch (e: IllegalArgumentException) {
    log.e(e) { "Error updating description of climb $id" }

    Result.failure(Error.HttpError.NotFoundError)
  }

  override suspend fun updateClimbLocation(
    id: String,
    location: String,
  ) = try {
    log.i { "Updating location for climb $id" }

    val mutation = UpdateClimbLocationMutation(
      id = id,
      location = Optional.present(location),
    )

    val result = apolloClient.mutation(mutation)
      .execute()
      .dataAssertNoErrors

    requireNotNull(result.updateClimb) {
      "No climb found with id $id"
    }

    log.i { "Successfully updated location of climb $id" }

    Result.success(Unit)
  } catch (e: ApolloNetworkException) {
    log.e(e) { "Error updating location of climb $id" }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) { "Error updating location of climb $id" }

    Result.failure(Error.HttpError.UnknownError)
  } catch (e: IllegalArgumentException) {
    log.e(e) { "Error updating location of climb $id" }

    Result.failure(Error.HttpError.NotFoundError)
  }

  override suspend fun updateClimbProtection(
    id: String,
    protection: String,
  ) = try {
    log.i { "Updating protection for climb $id" }

    val mutation = UpdateClimbProtectionMutation(
      id = id,
      protection = Optional.present(protection),
    )

    val result = apolloClient.mutation(mutation)
      .execute()
      .dataAssertNoErrors

    requireNotNull(result.updateClimb) {
      "No climb found with id $id"
    }

    log.i { "Successfully updated protection of climb $id" }

    Result.success(Unit)
  } catch (e: ApolloNetworkException) {
    log.e(e) { "Error updating protection of climb $id" }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) { "Error updating protection of climb $id" }

    Result.failure(Error.HttpError.UnknownError)
  } catch (e: IllegalArgumentException) {
    log.e(e) { "Error updating protection of climb $id" }

    Result.failure(Error.HttpError.NotFoundError)
  }
}
