package io.openbeta.data.remote.climb

import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.github.michaelbull.result.get
import com.github.michaelbull.result.getError
import io.openbeta.data.remote.ClimbQuery
import io.openbeta.data.remote.type.DisciplineType
import io.openbeta.data.remote.type.SingleClimbChangeInput
import kotlinx.coroutines.test.runTest
import java.util.UUID
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * Adds a climb to a locally running openbeta-graphql server. Skipped unless both environment variables are set:
 *
 * - `OPENBETA_LOCAL_API`: GraphQL URL of a server started with `LOCAL_DEV_BYPASS_AUTH=true yarn serve-dev`, e.g.
 *   `http://localhost:4000/`.
 * - `OPENBETA_LOCAL_AREA_ID`: id of an area in the local database that has no sub-areas.
 *
 * See the "Local backend" section of the README.
 */
class AddClimbLocalIntegrationTest {

  private val serverUrl = System.getenv("OPENBETA_LOCAL_API")
  private val areaId = System.getenv("OPENBETA_LOCAL_AREA_ID")

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun addedClimbCanBeFetched() = runTest {
    if (serverUrl.isNullOrBlank() || areaId.isNullOrBlank()) {
      println("Skipping: OPENBETA_LOCAL_API and OPENBETA_LOCAL_AREA_ID are not set")
      return@runTest
    }

    val apolloClient = ApolloClient.Builder()
      .serverUrl(serverUrl)
      .build()
    val dataSource = ClimbApolloDataSource(apolloClient)
    val name = "Integration Test ${UUID.randomUUID()}"

    val result = dataSource.addClimb(
      areaId = areaId,
      climb = SingleClimbChangeInput(
        id = Optional.present(UUID.randomUUID().toString()),
        name = Optional.present(name),
        disciplines = Optional.present(DisciplineType(sport = Optional.present(true))),
        grade = Optional.present("5.10a"),
        length = Optional.present(20),
        boltsCount = Optional.present(6),
      ),
    )

    assertNull(result.getError())
    val climbId = assertNotNull(result.get())

    val climb = apolloClient.query(ClimbQuery(Optional.present(climbId)))
      .execute()
      .dataAssertNoErrors
      .climb
      ?.climbFragment
    assertNotNull(climb)
    assertEquals(name, climb.name)
    assertEquals(true, climb.type.typeFragment.sport)
    assertEquals("5.10a", climb.grades?.gradesFragment?.yds)
    assertEquals(20, climb.length)
    assertEquals(6, climb.boltsCount)
  }
}
