package io.openbeta.data.remote.tick

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.ApolloStore
import com.apollographql.apollo.cache.normalized.api.CacheKey
import com.apollographql.apollo.cache.normalized.memoryCacheOnly
import com.apollographql.apollo.cache.normalized.watch
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloNetworkException
import com.apollographql.apollo.exception.CacheMissException
import io.openbeta.data.remote.AddTickMutation
import io.openbeta.data.remote.ClimbTicksQuery
import io.openbeta.data.remote.DeleteTickMutation
import io.openbeta.data.remote.UpdateTickMutation
import io.openbeta.data.remote.UserTicksQuery
import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result
import io.openbeta.util.network.toApiError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

internal class TickApolloDataSource(
  private val apolloClient: ApolloClient,
  private val apolloStore: ApolloStore,
) : TickRemoteDataSource {

  override suspend fun addTick(tick: AddTickMutation): Result<Unit> {
    val response = apolloClient.mutation(tick).execute()

    response.exception?.let { e ->
      log.e(e) { "Error ticking climb $tick" }
      return Result.failure(e.toApiError())
    }

    response.dataAssertNoErrors
    return Result.success(Unit)
  }

  override suspend fun updateTick(tickUpdate: UpdateTickMutation): Result<Unit> {
    val response = apolloClient.mutation(tickUpdate).execute()

    response.exception?.let { e ->
      log.e(e) { "Error updating tick $tickUpdate" }
      return Result.failure(e.toApiError())
    }

    response.dataAssertNoErrors
    return Result.success(Unit)
  }

  override fun getTicksForUser(userId: String): Flow<Result<List<TickFragment>>> {
    log.i { "Fetching ticks for user $userId" }

    val query = UserTicksQuery(userId = Optional.present(userId))
    return apolloClient.query(query)
      .memoryCacheOnly(true)
      .watch()
      .filter { it.exception !is CacheMissException }
      .map { response ->
        response.exception?.let { throw it }

        val ticks = response.data?.userTicks
          ?.mapNotNull { it?.tickFragment }
          .orEmpty()

        Result.success(ticks) as Result<List<TickFragment>>
      }
      .catch { e ->
        log.e(e) { "Error fetching ticks for user $userId" }

        val error = when (e) {
          is ApolloNetworkException -> Error.Network
          is ApolloException -> Error.HttpError.UnknownError
          else -> throw e
        }
        emit(Result.failure(error))
      }
  }

  override suspend fun getTicksForClimb(climbId: String): Result<List<TickFragment>> {
    val query = ClimbTicksQuery(climbId = Optional.present(climbId))
    val response = apolloClient.query(query)
      .memoryCacheOnly(true)
      .execute()

    response.exception?.let { e ->
      log.e(e) { "Error fetching ticks for climb $climbId" }
      return Result.failure(e.toApiError())
    }

    val climb = response.dataAssertNoErrors.climb
    requireNotNull(climb) { "No climb found with id $climbId" }

    val ticks = climb.ticks
      ?.mapNotNull { it?.tickFragment }
      .orEmpty()

    return Result.success(ticks)
  }

  override suspend fun deleteTick(tickId: String): Result<Unit> {
    log.i { "Deleting tick $tickId" }

    val mutation = DeleteTickMutation(_id = tickId)
    val response = apolloClient.mutation(mutation).execute()

    response.exception?.let { e ->
      log.e(e) { "Error deleting tick $tickId" }
      return Result.failure(e.toApiError())
    }

    response.dataAssertNoErrors

    // Evict the tick from normalized cache. This is not handled automatically by Apollo for deletions.
    apolloStore.remove(CacheKey("TickType", tickId))

    log.i { "Successfully deleted tick $tickId" }
    return Result.success(Unit)
  }

  /*
   * Apollo has no way of updating a query that returns a list of items if you simply add or delete the item from the
   * normalized cache (meaning observers of this query will not receive an update). We need to instead manually update
   * the query result that is cached in the query root. The actual removal from the cache will happen when we delete in
   * the deleteTick method above.
   */
  override suspend fun removeTickFromCache(
    tickId: String,
    userId: String,
  ): TickFragment? {
    log.d { "Removing tick $tickId from cache for user $userId" }

    // Read the current UserTicksQuery cache
    val query = UserTicksQuery(userId = Optional.present(userId))
    val currentData = apolloStore.readOperation(operation = query)

    // Find and remove the deleted tick
    val removedTick = currentData.userTicks?.find { it?._id == tickId }?.tickFragment
    val updatedTicks = currentData.userTicks?.filterNot { it?._id == tickId }
    val updatedData = currentData.copy(userTicks = updatedTicks)

    // Write the updated query to cache
    apolloStore.writeOperation(
      operation = query,
      operationData = updatedData,
    )

    log.d { "Removed tick $tickId from cache by updating UserTicksQuery" }
    return removedTick
  }

  /*
   * See comment on removeTickFromCache for more information on why we modify the query instead of cached ticks.
   */
  override suspend fun restoreTickToCache(
    tick: TickFragment,
    userId: String,
  ) {
    log.d { "Restoring tick ${tick._id.orEmpty()} to cache for user $userId" }

    // Read the current UserTicksQuery cache
    val query = UserTicksQuery(userId = Optional.present(userId))
    val currentData = apolloStore.readOperation(query)

    // Add the tick back to the list
    val restoredTicks = currentData.userTicks.orEmpty() + UserTicksQuery.UserTick(
      __typename = "TickType",
      _id = tick._id,
      tickFragment = tick,
    )
    val updatedData = currentData.copy(userTicks = restoredTicks)

    // Write the updated query to cache
    apolloStore.writeOperation(
      operation = query,
      operationData = updatedData,
    )

    log.d { "Restored tick ${tick._id.orEmpty()} to cache" }
  }
}
