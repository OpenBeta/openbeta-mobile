package io.openbeta.data.remote.tick

import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.apollographql.cache.normalized.apolloStore
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.get
import io.openbeta.data.remote.AddTickMutation
import io.openbeta.data.remote.ClimbTicksQuery
import io.openbeta.data.remote.DeleteTickMutation
import io.openbeta.data.remote.UserTickDatesQuery
import io.openbeta.data.remote.UserTicksQuery
import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.testfixtures.remote.tickFragment
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import com.apollographql.apollo.api.Error as GraphQLError

private val firstTick = tickFragment(
  id = "first",
  userId = "user",
)
private val secondTick = tickFragment(
  id = "second",
  userId = "user",
)

class TickApolloDataSourceTest {

  private val apolloClient = testApolloClient()
  private val dataSource = TickApolloDataSource(
    apolloClient = apolloClient,
    apolloStore = apolloClient.apolloStore,
  )

  @Test
  fun ticksForUserAreReturned() = runTest {
    enqueueUserTicks(firstTick, secondTick)

    assertEquals(
      listOf("first", "second"),
      dataSource.getTicksForUser(
        userId = "user",
        offset = 20,
        limit = 10,
      ).ids(),
    )
  }

  @Test
  fun ticksForUserNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(
      Err(Error.Network),
      dataSource.getTicksForUser(
        userId = "user",
        offset = 0,
        limit = 10,
      ),
    )
  }

  @Test
  fun tickDatesForUserAreLoadedFromEveryPage() = runTest {
    val ticks = List(501) { index ->
      UserTickDatesQuery.UserTick(
        __typename = "TickType",
        _id = "tick-$index",
        dateClimbed = 1_700_000_000_000L,
      )
    }
    enqueueTickDates(
      offset = 0,
      ticks = ticks.take(500),
    )
    enqueueTickDates(
      offset = 500,
      ticks = ticks.drop(500),
    )

    assertEquals(
      ticks.map { it._id },
      dataSource.getTickDatesForUser("user").get()?.map { it._id },
    )
  }

  @Test
  fun tickDatesForUserNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(Err(Error.Network), dataSource.getTickDatesForUser("user"))
  }

  @Test
  fun ticksForClimbAreReturned() = runTest {
    apolloClient.enqueueTestResponse(
      ClimbTicksQuery(climbId = Optional.present("climb")),
      ClimbTicksQuery.Data(
        ClimbTicksQuery.Climb(
          __typename = "Climb",
          ticks = listOf(
            ClimbTicksQuery.Tick(
              __typename = "TickType",
              _id = "first",
              tickFragment = firstTick,
            ),
            null,
          ),
          uuid = "climb",
        ),
      ),
    )

    assertEquals(listOf("first"), dataSource.getTicksForClimb("climb").ids())
  }

  @Test
  fun ticksForClimbWithGraphQLErrorsReturnPartialData() = runTest {
    apolloClient.enqueueTestResponse(
      operation = ClimbTicksQuery(climbId = Optional.present("climb")),
      data = ClimbTicksQuery.Data(
        ClimbTicksQuery.Climb(
          __typename = "Climb",
          ticks = listOf(
            ClimbTicksQuery.Tick(
              __typename = "TickType",
              _id = "first",
              tickFragment = firstTick,
            ),
          ),
          uuid = "climb",
        ),
      ),
      errors = listOf(GraphQLError.Builder("value.getTime is not a function").build()),
    )

    assertEquals(listOf("first"), dataSource.getTicksForClimb("climb").ids())
  }

  @Test
  fun ticksForMissingClimbThrow() = runTest {
    apolloClient.enqueueTestResponse(
      ClimbTicksQuery(climbId = Optional.present("climb")),
      ClimbTicksQuery.Data(climb = null),
    )

    assertFailsWith<IllegalArgumentException> { dataSource.getTicksForClimb("climb") }
  }

  @Test
  fun addTickSucceeds() = runTest {
    val mutation = addTickMutation()
    apolloClient.enqueueTestResponse(
      mutation,
      AddTickMutation.Data(
        AddTickMutation.AddTick(
          __typename = "TickType",
          _id = "first",
          tickFragment = firstTick,
        ),
      ),
    )

    assertEquals(Ok(Unit), dataSource.addTick(mutation))
  }

  @Test
  fun writeNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(Err(Error.Network), dataSource.addTick(addTickMutation()))
  }

  @Test
  fun deleteTickSucceeds() = runTest {
    apolloClient.enqueueTestResponse(
      DeleteTickMutation(_id = "first"),
      DeleteTickMutation.Data(
        DeleteTickMutation.DeleteTick(
          __typename = "DeleteSingleTickResult",
          _id = "first",
        ),
      ),
    )

    assertEquals(Ok(Unit), dataSource.deleteTick("first"))
  }

  @Test
  fun deleteNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(Err(Error.Network), dataSource.deleteTick("first"))
  }

  private fun enqueueUserTicks(vararg ticks: TickFragment) {
    apolloClient.enqueueTestResponse(
      UserTicksQuery(
        userId = Optional.present("user"),
        limit = Optional.present(10),
        offset = Optional.present(20),
      ),
      UserTicksQuery.Data(
        ticks.map { tick ->
          UserTicksQuery.UserTick(
            __typename = "TickType",
            _id = tick._id,
            tickFragment = tick,
          )
        },
      ),
    )
  }

  private fun enqueueTickDates(
    offset: Int,
    ticks: List<UserTickDatesQuery.UserTick>,
  ) {
    apolloClient.enqueueTestResponse(
      UserTickDatesQuery(
        userId = Optional.present("user"),
        limit = Optional.present(500),
        offset = Optional.present(offset),
      ),
      UserTickDatesQuery.Data(ticks),
    )
  }

  private fun addTickMutation() = AddTickMutation(
    climbId = "climb",
    userId = "user",
    name = "Crack",
    grade = "5.10a",
    dateClimbed = 0L,
    notes = "",
  )

  private fun ErrorOr<List<TickFragment>>.ids() = get()?.map { it._id }
}
