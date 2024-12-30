package io.openbeta.data.remote.climb

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.memoryCacheOnly
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloNetworkException
import io.openbeta.data.remote.ClimbQuery
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

internal class ClimbApolloDataSource(
  private val apolloClient: ApolloClient,
) : ClimbRemoteDataSource {

  override suspend fun getClimb(id: String) = try {
    log.i { "Fetching climb with id: $id" }

    val query = ClimbQuery(Optional.present(id))
    val response = apolloClient.query(query)
      .memoryCacheOnly(true)
      .execute()
      .dataAssertNoErrors

    requireNotNull(response.climb) {
      "No climb found with id $id"
    }.let { Result.success(it) }
  } catch (e: ApolloNetworkException) {
    log.e(e) { "Error fetching climb with id $id" }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) { "Error fetching climb with id $id" }

    Result.failure(Error.HttpError.UnknownError)
  } catch (e: IllegalArgumentException) {
    log.e(e) { "Error fetching climb with id $id" }

    Result.failure(Error.HttpError.NotFoundError)
  }
}
