package io.openbeta.data.remote.climb

import app.cash.turbine.test
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.testing.enqueueTestNetworkError
import com.apollographql.apollo.testing.enqueueTestResponse
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.get
import io.openbeta.data.remote.ClimbQuery
import io.openbeta.data.remote.RateClimbMutation
import io.openbeta.data.remote.RemoveClimbRatingMutation
import io.openbeta.data.remote.UpdateClimbDescriptionMutation
import io.openbeta.data.remote.UpdateClimbDetailsMutation
import io.openbeta.data.remote.UpdateClimbLocationMutation
import io.openbeta.data.remote.UpdateClimbPitchesMutation
import io.openbeta.data.remote.UpdateClimbProtectionMutation
import io.openbeta.data.remote.testApolloClient
import io.openbeta.data.remote.type.DisciplineType
import io.openbeta.data.testfixtures.remote.climbFragment
import io.openbeta.data.testfixtures.remote.climbQueryClimb
import io.openbeta.data.testfixtures.remote.gradesFragment
import io.openbeta.data.testfixtures.remote.ratingFragment
import io.openbeta.data.testfixtures.remote.typeFragment
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

private val climbQuery = ClimbQuery(Optional.present("climb"))

class ClimbApolloDataSourceTest {

  private val apolloClient = testApolloClient()
  private val dataSource = ClimbApolloDataSource(apolloClient)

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
  fun detailsUpdateSucceedsWhenClimbIsReturned() = runTest {
    val mutation = UpdateClimbDetailsMutation(
      id = "climb",
      name = "Bolt Line",
      disciplines = DisciplineType(sport = Optional.present(true)),
      grade = Optional.present("5.8"),
      length = Optional.present(20),
      boltsCount = Optional.present(8),
    )
    apolloClient.enqueueTestResponse(
      mutation,
      UpdateClimbDetailsMutation.Data(
        UpdateClimbDetailsMutation.UpdateClimb(
          __typename = "Climb",
          uuid = "climb",
          name = "Bolt Line",
          type = UpdateClimbDetailsMutation.Type(
            __typename = "ClimbType",
            typeFragment = typeFragment(sport = true),
          ),
          grades = UpdateClimbDetailsMutation.Grades(
            __typename = "GradeType",
            gradesFragment = gradesFragment(yds = "5.8"),
          ),
          length = 20,
          boltsCount = 8,
          authorMetadata = UpdateClimbDetailsMutation.AuthorMetadata(
            __typename = "AuthorMetadata",
            updatedAt = 0L,
          ),
        ),
      ),
    )

    assertEquals(Ok(Unit), dataSource.updateClimbDetails(mutation))
  }

  @Test
  fun pitchUpdateSucceedsWhenClimbIsReturned() = runTest {
    val mutation = UpdateClimbPitchesMutation(
      id = "climb",
      pitches = emptyList(),
    )
    apolloClient.enqueueTestResponse(
      mutation,
      UpdateClimbPitchesMutation.Data(
        UpdateClimbPitchesMutation.UpdateClimb(
          __typename = "Climb",
          uuid = "climb",
          pitches = emptyList(),
          authorMetadata = UpdateClimbPitchesMutation.AuthorMetadata(
            __typename = "AuthorMetadata",
            updatedAt = 0L,
          ),
        ),
      ),
    )

    assertEquals(Ok(Unit), dataSource.updateClimbPitches(mutation))
  }

  @Test
  fun ratingUpdatesTheWatchedClimb() = runTest {
    val climb = climbQueryClimb(climbFragment(uuid = "climb"))
    val rating = ratingFragment(
      average = 3.0,
      count = 1,
    )
    apolloClient.enqueueTestResponse(climbQuery, ClimbQuery.Data(climb))

    dataSource.getClimb("climb").test {
      assertEquals(Ok(climb), awaitItem())

      apolloClient.enqueueTestResponse(
        RateClimbMutation(
          climbId = "climb",
          rating = 3,
        ),
        RateClimbMutation.Data(
          RateClimbMutation.RateClimb(
            __typename = "Climb",
            uuid = "climb",
            rating = RateClimbMutation.Rating(
              __typename = "ClimbRatingSummary",
              ratingFragment = rating,
            ),
            myRating = 3,
          ),
        ),
      )
      assertEquals(
        Ok(Unit),
        dataSource.rateClimb(
          id = "climb",
          rating = 3,
        ),
      )

      val ratedClimb = awaitItem().get()
      assertEquals(rating, ratedClimb?.climbFragment?.rating?.ratingFragment)
      assertEquals(3, ratedClimb?.myRating)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun removingTheLastRatingClearsTheWatchedClimb() = runTest {
    val climb = climbQueryClimb(
      climbFragment = climbFragment(
        uuid = "climb",
        rating = ratingFragment(),
      ),
      myRating = 3,
    )
    apolloClient.enqueueTestResponse(climbQuery, ClimbQuery.Data(climb))

    dataSource.getClimb("climb").test {
      assertEquals(Ok(climb), awaitItem())

      apolloClient.enqueueTestResponse(
        RemoveClimbRatingMutation("climb"),
        RemoveClimbRatingMutation.Data(
          RemoveClimbRatingMutation.RemoveClimbRating(
            __typename = "Climb",
            uuid = "climb",
            rating = null,
            myRating = null,
          ),
        ),
      )
      assertEquals(Ok(Unit), dataSource.removeClimbRating("climb"))

      val unratedClimb = assertNotNull(awaitItem().get())
      assertNull(unratedClimb.climbFragment.rating)
      assertNull(unratedClimb.myRating)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun removingTheRatingOfAMissingClimbReturnsNotFoundError() = runTest {
    apolloClient.enqueueTestResponse(
      RemoveClimbRatingMutation("climb"),
      RemoveClimbRatingMutation.Data(removeClimbRating = null),
    )

    assertEquals(Err(Error.HttpError.NotFoundError), dataSource.removeClimbRating("climb"))
  }

  @Test
  fun ratingNetworkFailureReturnsNetworkError() = runTest {
    apolloClient.enqueueTestNetworkError()

    assertEquals(
      Err(Error.Network),
      dataSource.rateClimb(
        id = "climb",
        rating = 3,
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
  fun updateOfMissingClimbReturnsNotFoundError() = runTest {
    apolloClient.enqueueTestResponse(
      UpdateClimbDescriptionMutation(
        id = "climb",
        description = Optional.present("Fun"),
      ),
      UpdateClimbDescriptionMutation.Data(updateClimb = null),
    )

    assertEquals(
      Err(Error.HttpError.NotFoundError),
      dataSource.updateClimbDescription(
        id = "climb",
        description = "Fun",
      ),
    )
  }
}
