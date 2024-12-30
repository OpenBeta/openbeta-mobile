package io.openbeta.data.remote.tick

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.memoryCacheOnly
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloNetworkException
import io.openbeta.data.remote.AddTickMutation
import io.openbeta.data.remote.ClimbTicksQuery
import io.openbeta.data.remote.UpdateTickMutation
import io.openbeta.data.remote.UserTicksQuery
import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

internal class TickApolloDataSource(
  private val apolloClient: ApolloClient,
) : TickRemoteDataSource {

  override suspend fun addTick(tick: AddTickMutation) = try {
    apolloClient.mutation(tick)
      .execute()
      .dataAssertNoErrors
    Result.success(Unit)
  } catch (e: ApolloNetworkException) {
    log.e(e) { "Error ticking climb $tick" }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) { "Error ticking climb $tick" }

    Result.failure(Error.HttpError.UnknownError)
  }

  override suspend fun updateTick(tickUpdate: UpdateTickMutation) = try {
    apolloClient.mutation(tickUpdate)
      .execute()
      .dataAssertNoErrors
    Result.success(Unit)
  } catch (e: ApolloNetworkException) {
    log.e(e) { "Error updating tick $tickUpdate" }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) { "Error updating tick $tickUpdate" }

    Result.failure(Error.HttpError.UnknownError)
  }

  override suspend fun getTicksForUser(userId: String) = try {
    val query = UserTicksQuery(userId = Optional.present(userId))
    val result = apolloClient.query(query)
      .execute()
      .dataAssertNoErrors
      .userTicks
      ?.mapNotNull { it?.tickFragment }
      ?: emptyList()
    Result.success(result)
  } catch (e: ApolloNetworkException) {
    log.e(e) { "Error fetching ticks for user $userId" }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) { "Error fetching ticks for user $userId" }

    Result.failure(Error.HttpError.UnknownError)
  }

  override suspend fun getTicksForClimb(climbId: String): Result<List<TickFragment>> = try {
    val query = ClimbTicksQuery(climbId = Optional.present(climbId))
    val climb = apolloClient.query(query)
      .memoryCacheOnly(true)
      .execute()
      .dataAssertNoErrors
      .climb

    requireNotNull(climb) { "No climb found with id $climbId" }

    val ticks = climb.ticks
      ?.mapNotNull { it?.tickFragment }
      ?: emptyList()

    Result.success(ticks)
  } catch (e: ApolloNetworkException) {
    log.e(e) { "Error fetching ticks for climb $climbId" }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) { "Error fetching ticks for climb $climbId" }

    Result.failure(Error.HttpError.UnknownError)
  } catch (e: IllegalArgumentException) {
    log.e(e) { "Error fetching climb with id $climbId" }

    Result.failure(Error.HttpError.NotFoundError)
  }
}
