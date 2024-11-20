package io.openbeta.data.remote.tick

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloNetworkException
import io.openbeta.data.remote.AddTickMutation
import io.openbeta.data.remote.UserTicksQuery
import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

internal class TickApolloDataSource(
  private val apolloClient: ApolloClient,
) : TickRemoteDataSource {

  override suspend fun addTick(tick: TickFragment) = try {
    val mutation = AddTickMutation(
      climbId = requireNotNull(tick.climbId),
      userId = requireNotNull(tick.userId),
      name = requireNotNull(tick.name),
      grade = tick.grade ?: "N/A",
      dateClimbed = requireNotNull(tick.dateClimbed),
      style = tick.style ?: "N/A",
      attemptType = tick.attemptType ?: "N/A",
      notes = requireNotNull(tick.notes),
    )
    apolloClient.mutation(mutation)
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
}
