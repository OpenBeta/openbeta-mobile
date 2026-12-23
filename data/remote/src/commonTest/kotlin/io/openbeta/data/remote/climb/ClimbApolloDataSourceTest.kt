package io.openbeta.data.remote.climb

import app.cash.turbine.test
import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import com.apollographql.apollo.api.Error.Builder
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.get
import io.openbeta.data.remote.AddClimbsMutation
import io.openbeta.data.remote.ClimbQuery
import io.openbeta.data.remote.UpdateClimbDescriptionMutation
import io.openbeta.data.remote.UpdateClimbLocationMutation
import io.openbeta.data.remote.UpdateClimbProtectionMutation
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.remote.type.SingleClimbChangeInput
import io.openbeta.data.remote.type.UpdateClimbsInput
import io.openbeta.data.testfixtures.remote.climbFragment
import io.openbeta.data.testfixtures.remote.climbQueryClimb
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private val climbQuery = ClimbQuery(Optional.present("climb"))

private val newClimb = SingleClimbChangeInput(
  id = Optional.present("new-climb"),
  name = Optional.present("Bolt Line"),
)

private val addClimbsMutation = AddClimbsMutation(
  UpdateClimbsInput(
    parentId = "area",
    changes = Optional.present(listOf(newClimb)),
  ),
)

class ClimbApolloDataSourceTest {

  private val apolloClient = testApolloClient()
  private val dataSource = ClimbApolloDataSource(apolloClient)

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun getClimbEmitsClimbFromNetwork() = runTest {
    val climb = climbQueryClimb(climbFragment(uuid = "climb"))
    apolloClient.enqueueTestResponse(ClimbQuery(Optional.present("climb")), ClimbQuery.Data(climb))

    dataSource.getClimb("climb").test {
      assertEquals(Ok(climb), awaitItem())
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun cachedClimbIsRefreshedFromNetwork() = runTest {
    val cachedClimb = climbQueryClimb(
      climbFragment(
        uuid = "climb",
        ancestors = null,
      ),
    )
    val refreshedClimb = climbQueryClimb(climbFragment(uuid = "climb"))
    apolloClient.enqueueTestResponse(climbQuery, ClimbQuery.Data(cachedClimb))
    apolloClient.query(climbQuery).execute()
    apolloClient.enqueueTestResponse(climbQuery, ClimbQuery.Data(refreshedClimb))

    dataSource.getClimb("climb").test {
      assertEquals(null, awaitItem().get()?.climbFragment?.ancestors)
      assertEquals(refreshedClimb.climbFragment.ancestors, awaitItem().get()?.climbFragment?.ancestors)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun missingClimbEmitsNotFoundAndCompletes() = runTest {
    apolloClient.enqueueTestResponse(ClimbQuery(Optional.present("climb")), ClimbQuery.Data(climb = null))

    dataSource.getClimb("climb").test {
      assertEquals(Err(Error.HttpError.NotFoundError), awaitItem())
      awaitComplete()
    }
  }

  @Test
  fun networkFailureEmitsNetworkErrorAndCompletes() = runTest {
    apolloClient.enqueueTestNetworkError()

    dataSource.getClimb("climb").test {
      assertEquals(Err(Error.Network), awaitItem())
      awaitComplete()
    }
  }

  @Test
  fun updatesSucceedWhenClimbIsReturned() = runTest {
    apolloClient.enqueueTestResponse(
      UpdateClimbDescriptionMutation(
        id = "climb",
        description = Optional.present("Fun"),
      ),
      UpdateClimbDescriptionMutation.Data(
        UpdateClimbDescriptionMutation.UpdateClimb(
          __typename = "Climb",
          uuid = "climb",
          content = UpdateClimbDescriptionMutation.Content(
            __typename = "Content",
            description = "Fun",
          ),
          authorMetadata = UpdateClimbDescriptionMutation.AuthorMetadata(
            __typename = "AuthorMetadata",
            updatedAt = 0L,
          ),
        ),
      ),
    )
    apolloClient.enqueueTestResponse(
      UpdateClimbLocationMutation(
        id = "climb",
        location = Optional.present("Left"),
      ),
      UpdateClimbLocationMutation.Data(
        UpdateClimbLocationMutation.UpdateClimb(
          __typename = "Climb",
          uuid = "climb",
          content = UpdateClimbLocationMutation.Content(
            __typename = "Content",
            location = "Left",
          ),
          authorMetadata = UpdateClimbLocationMutation.AuthorMetadata(
            __typename = "AuthorMetadata",
            updatedAt = 0L,
          ),
        ),
      ),
    )
    apolloClient.enqueueTestResponse(
      UpdateClimbProtectionMutation(
        id = "climb",
        protection = Optional.present("Bolts"),
      ),
      UpdateClimbProtectionMutation.Data(
        UpdateClimbProtectionMutation.UpdateClimb(
          __typename = "Climb",
          uuid = "climb",
          content = UpdateClimbProtectionMutation.Content(
            __typename = "Content",
            protection = "Bolts",
          ),
          authorMetadata = UpdateClimbProtectionMutation.AuthorMetadata(
            __typename = "AuthorMetadata",
            updatedAt = 0L,
          ),
        ),
      ),
    )

    assertEquals(
      Ok(Unit),
      dataSource.updateClimbDescription(
        id = "climb",
        description = "Fun",
      ),
    )
    assertEquals(
      Ok(Unit),
      dataSource.updateClimbLocation(
        id = "climb",
        location = "Left",
      ),
    )
    assertEquals(
      Ok(Unit),
      dataSource.updateClimbProtection(
        id = "climb",
        protection = "Bolts",
      ),
    )
  }

  @Test
  fun updateNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(
      Err(Error.Network),
      dataSource.updateClimbDescription(
        id = "climb",
        description = "Fun",
      ),
    )
  }

  @Test
  fun updateOfMissingClimbThrows() = runTest {
    apolloClient.enqueueTestResponse(
      UpdateClimbDescriptionMutation(
        id = "climb",
        description = Optional.present("Fun"),
      ),
      UpdateClimbDescriptionMutation.Data(updateClimb = null),
    )

    assertFailsWith<IllegalArgumentException> {
      dataSource.updateClimbDescription(
        id = "climb",
        description = "Fun",
      )
    }
  }

  @Test
  fun addClimbReturnsIdOfAddedClimb() = runTest {
    apolloClient.enqueueTestResponse(addClimbsMutation, AddClimbsMutation.Data(updateClimbs = listOf("new-climb")))

    assertEquals(
      Ok("new-climb"),
      dataSource.addClimb(
        areaId = "area",
        climb = newClimb,
      ),
    )
  }

  @Test
  fun addClimbNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(
      Err(Error.Network),
      dataSource.addClimb(
        areaId = "area",
        climb = newClimb,
      ),
    )
  }

  @Test
  fun addClimbGraphQlErrorReturnsUnknownError() = runTest {
    apolloClient.enqueueTestResponse(
      operation = addClimbsMutation,
      data = null,
      errors = listOf(Builder(message = "Area has children").build()),
    )

    assertEquals(
      Err(Error.HttpError.UnknownError),
      dataSource.addClimb(
        areaId = "area",
        climb = newClimb,
      ),
    )
  }

  @Test
  fun addClimbWithoutReturnedIdReturnsUnknownError() = runTest {
    apolloClient.enqueueTestResponse(addClimbsMutation, AddClimbsMutation.Data(updateClimbs = emptyList()))

    assertEquals(
      Err(Error.HttpError.UnknownError),
      dataSource.addClimb(
        areaId = "area",
        climb = newClimb,
      ),
    )
  }
}
