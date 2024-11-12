package io.openbeta.data.remote.tick

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloNetworkException
import io.openbeta.data.remote.AddTickMutation
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

internal class TickApolloDataSource(
  private val apolloClient: ApolloClient,
) : TickRemoteDataSource {

  override suspend fun addTick(tick: Tick) = try {
    val mutation = AddTickMutation(
      climbId = tick.climbId,
      userId = tick.userId,
      name = tick.name,
      grade = tick.grade ?: "N/A",
      dateClimbed = tick.dateClimbed,
      style = tick.style ?: "N/A",
      attemptType = tick.attemptType ?: "N/A",
      notes = tick.notes,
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
}
