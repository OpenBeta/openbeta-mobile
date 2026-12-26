package io.openbeta.data.remote

import com.apollographql.apollo.exception.ApolloGraphQLException
import com.apollographql.apollo.exception.ApolloNetworkException
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.getError
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import com.apollographql.apollo.api.Error as GraphQLError

private val mutation = DeleteTickMutation(_id = "tick")
private val data = DeleteTickMutation.Data(
  DeleteTickMutation.DeleteTick(
    __typename = "DeleteSingleTickResult",
    _id = "tick",
  ),
)
private val graphQLErrors = listOf(GraphQLError.Builder("Not authorised").build())

class ApolloResponseUtilsTest {

  private val apolloClient = testApolloClient()

  @Test
  fun responseWithoutErrorsReturnsData() = runTest {
    apolloClient.enqueueTestResponse(mutation, data)

    assertEquals(Ok(data), execute())
  }

  @Test
  fun networkFailureReturnsNetworkException() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertIs<ApolloNetworkException>(execute().getError())
  }

  @Test
  fun graphQLErrorsWithoutDataReturnGraphQLException() = runTest {
    apolloClient.enqueueTestResponse(
      operation = mutation,
      data = null,
      errors = graphQLErrors,
    )

    assertIs<ApolloGraphQLException>(execute().getError())
  }

  @Test
  fun graphQLErrorsWithDataReturnGraphQLException() = runTest {
    apolloClient.enqueueTestResponse(
      operation = mutation,
      data = data,
      errors = graphQLErrors,
    )

    assertIs<ApolloGraphQLException>(execute().getError())
  }

  private suspend fun execute() = apolloClient.mutation(mutation).execute().toResult()
}
