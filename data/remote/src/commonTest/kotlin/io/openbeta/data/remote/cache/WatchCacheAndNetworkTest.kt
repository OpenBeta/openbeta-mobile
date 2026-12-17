package io.openbeta.data.remote.cache

import app.cash.turbine.test
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.apollographql.cache.normalized.FetchPolicy.NetworkOnly
import com.apollographql.cache.normalized.fetchPolicy
import io.openbeta.data.remote.ClimbQuery
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.testfixtures.remote.climbFragment
import io.openbeta.data.testfixtures.remote.climbQueryClimb
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private val climbQuery = ClimbQuery(Optional.present("climb"))

private val climbData = ClimbQuery.Data(climbQueryClimb(climbFragment(uuid = "climb")))

class WatchCacheAndNetworkTest {

  private val apolloClient = testApolloClient()

  @Test
  fun errorBeforeSuccessIsEmitted() = runTest {
    apolloClient.enqueueTestNetworkError()
    val error = apolloClient.query(climbQuery)
      .fetchPolicy(NetworkOnly)
      .execute()

    flowOf(error).dropErrorsAfterSuccess().test {
      assertEquals(error, awaitItem())
      awaitComplete()
    }
  }

  @Test
  fun errorsAfterSuccessAreDropped() = runTest {
    apolloClient.enqueueTestResponse(climbQuery, climbData)
    val success = apolloClient.query(climbQuery).execute()
    apolloClient.enqueueTestNetworkError()
    val error = apolloClient.query(climbQuery)
      .fetchPolicy(NetworkOnly)
      .execute()

    flowOf(
      success,
      error,
      success,
    ).dropErrorsAfterSuccess().test {
      assertEquals(success, awaitItem())
      assertEquals(success, awaitItem())
      awaitComplete()
    }
  }
}
