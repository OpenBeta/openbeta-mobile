package io.openbeta.data.remote.tick

import app.cash.turbine.test
import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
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
import io.openbeta.data.remote.UserTicksQuery
import io.openbeta.data.remote.fragment.TickFragment
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.testfixtures.remote.tickFragment
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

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

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun ticksForUserFollowCacheRemovalAndRestore() = runTest {
    enqueueUserTicks(firstTick, secondTick)

    dataSource.getTicksForUser("user").test {
      assertEquals(listOf("first", "second"), awaitItem().ids())

      assertEquals(
        "first",
        dataSource.removeTickFromCache(
          tickId = "first",
          userId = "user",
        )?._id,
      )
      assertEquals(listOf("second"), awaitItem().ids())

      dataSource.restoreTickToCache(
        tick = firstTick,
        userId = "user",
      )
      assertEquals(listOf("second", "first"), awaitItem().ids())

      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun removingUncachedTickReturnsNull() = runTest {
    enqueueUserTicks(secondTick)
    dataSource.getTicksForUser("user").test {
      awaitItem()
      cancelAndIgnoreRemainingEvents()
    }

    assertEquals(
      null,
      dataSource.removeTickFromCache(
        tickId = "first",
        userId = "user",
      ),
    )
  }

  @Test
  fun ticksForUserNetworkFailureEmitsNetworkErrorAndCompletes() = runTest {
    apolloClient.enqueueTestNetworkError()

    dataSource.getTicksForUser("user").test {
      assertEquals(Err(Error.Network), awaitItem())
      awaitComplete()
    }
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
      UserTicksQuery(userId = Optional.present("user")),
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
