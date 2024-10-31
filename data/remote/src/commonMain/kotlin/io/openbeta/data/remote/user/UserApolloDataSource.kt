package io.openbeta.data.remote.user

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloNetworkException
import io.openbeta.data.remote.UserQuery
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.Result

internal class UserApolloDataSource(
  private val apolloClient: ApolloClient,
) : UserRemoteDataSource {

  override suspend fun getUser(id: String) = try {
    val query = UserQuery(id)
    val response = apolloClient.query(query).execute().dataAssertNoErrors

    requireNotNull(response.getUserPublicProfileByUuid) {
      "No user found with id $id"
    }.let { Result.success(it) }
  } catch (e: ApolloNetworkException) {
    log.e(e) { "Error fetching user with id $id" }

    Result.failure(Error.Network)
  } catch (e: ApolloException) {
    log.e(e) { "Error fetching user with id $id" }

    Result.failure(Error.HttpError.UnknownError)
  } catch (e: IllegalArgumentException) {
    log.e(e) { "Error fetching user with id $id" }

    Result.failure(Error.HttpError.NotFoundError)
  }
}
