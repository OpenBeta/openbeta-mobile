package io.openbeta.data.remote.tick

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.cache.normalized.ApolloStore
import com.apollographql.cache.normalized.FetchPolicy.NetworkOnly
import com.apollographql.cache.normalized.api.CacheKey
import com.apollographql.cache.normalized.fetchPolicy
import com.apollographql.cache.normalized.memoryCacheOnly
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.getOrElse
import com.github.michaelbull.result.map
import com.github.michaelbull.result.mapError
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.data.remote.AddTickMutation
import io.openbeta.data.remote.ClimbTicksQuery
import io.openbeta.data.remote.DeleteTickMutation
import io.openbeta.data.remote.UpdateTickMutation
import io.openbeta.data.remote.UserTickDatesQuery
import io.openbeta.data.remote.UserTicksQuery
import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.data.remote.toResult
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import io.openbeta.util.network.toApiError

// The largest page the api returns
private const val TICK_DATES_PAGE_SIZE = 500

internal class TickApolloDataSource(
  private val apolloClient: ApolloClient,
  private val apolloStore: ApolloStore,
) : TickRemoteDataSource {

  override suspend fun addTick(tick: AddTickMutation): ErrorOr<Unit> = apolloClient.mutation(tick)
    .execute()
    .toResult()
    .onErr { e -> log.e(e) { "Error ticking climb ${tick.climbId}" } }
    .mapError { it.toApiError() }
    .map { }

  override suspend fun updateTick(tickUpdate: UpdateTickMutation): ErrorOr<Unit> = apolloClient.mutation(tickUpdate)
    .execute()
    .toResult()
    .onErr { e -> log.e(e) { "Error updating tick ${tickUpdate.tickId}" } }
    .mapError { it.toApiError() }
    .map { }

  override suspend fun getTicksForUser(
    userId: String,
    offset: Int,
    limit: Int,
  ): ErrorOr<List<TickFragment>> {
    log.i { "Fetching $limit ticks from $offset for user $userId" }

    val query = UserTicksQuery(
      userId = Optional.present(userId),
      limit = Optional.present(limit),
      offset = Optional.present(offset),
    )
    val response = apolloClient.query(query)
      .fetchPolicy(NetworkOnly)
      .execute()

    response.exception?.let { e ->
      log.e(e) { "Error fetching ticks for user $userId" }
      return Err(e.toApiError())
    }

    val ticks = response.dataAssertNoErrors.userTicks
      ?.mapNotNull { it?.tickFragment }
      .orEmpty()

    return Ok(ticks)
  }

  override suspend fun getTickDatesForUser(userId: String): ErrorOr<List<UserTickDatesQuery.UserTick>> {
    log.i { "Fetching all tick dates for user $userId" }

    val ticks = mutableListOf<UserTickDatesQuery.UserTick?>()
    do {
      val query = UserTickDatesQuery(
        userId = Optional.present(userId),
        limit = Optional.present(TICK_DATES_PAGE_SIZE),
        offset = Optional.present(ticks.size),
      )
      val page = apolloClient.query(query)
        .fetchPolicy(NetworkOnly)
        .execute()
        .toResult()
        .onErr { e -> log.e(e) { "Error fetching tick dates for user $userId" } }
        .mapError { it.toApiError() }
        .map { it.userTicks.orEmpty() }
        .getOrElse { return Err(it) }
      ticks += page
    } while (page.size == TICK_DATES_PAGE_SIZE)

    return Ok(ticks.filterNotNull())
  }

  override suspend fun getTicksForClimb(climbId: String): ErrorOr<List<TickFragment>> {
    val query = ClimbTicksQuery(climbId = Optional.present(climbId))
    val response = apolloClient.query(query)
      .memoryCacheOnly(true)
      .execute()

    response.exception?.let { e ->
      log.e(e) { "Error fetching ticks for climb $climbId" }
      return Err(e.toApiError())
    }

    response.errors?.let { errors ->
      log.w { "Partial ticks for climb $climbId: $errors" }
    }

    val climb = response.data?.climb
    requireNotNull(climb) { "No climb found with id $climbId" }

    val ticks = climb.ticks
      ?.mapNotNull { it?.tickFragment }
      .orEmpty()

    return Ok(ticks)
  }

  override suspend fun deleteTick(tickId: String): ErrorOr<Unit> {
    log.i { "Deleting tick $tickId" }

    val mutation = DeleteTickMutation(_id = tickId)
    return apolloClient.mutation(mutation)
      .execute()
      .toResult()
      .onErr { e -> log.e(e) { "Error deleting tick $tickId" } }
      .mapError { it.toApiError() }
      .onOk {
        // Evict the tick from normalized cache. This is not handled automatically by Apollo for deletions.
        apolloStore.remove(CacheKey("TickType", tickId))

        log.i { "Successfully deleted tick $tickId" }
      }
      .map { }
  }
}
