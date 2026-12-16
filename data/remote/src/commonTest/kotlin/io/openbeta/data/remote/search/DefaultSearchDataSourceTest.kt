package io.openbeta.data.remote.search

import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultSearchDataSourceTest {

  private val searchApi = FakeSearchApi()
  private val dataSource = DefaultSearchDataSource(searchApi)

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun searchForAreasReturnsDocuments() = runTest {
    val area = AreaSearchResult(
      id = "area",
      name = "Area",
      pathTokens = listOf("USA"),
      totalClimbs = 3,
    )
    searchApi.areas = listOf(area)

    assertEquals(Ok(listOf(area)), dataSource.searchForAreas("area"))
  }

  @Test
  fun searchForClimbsReturnsDocuments() = runTest {
    val climb = ClimbSearchResult(
      id = "climb",
      name = "Climb",
      path = listOf("USA"),
      grade = "5.9",
      types = listOf("trad"),
    )
    searchApi.climbs = listOf(climb)

    assertEquals(Ok(listOf(climb)), dataSource.searchForClimbs("climb"))
  }

  @Test
  fun failuresReturnApiError() = runTest {
    searchApi.error = IOException("offline")

    assertEquals(Err(Error.Network), dataSource.searchForAreas("area"))
    assertEquals(Err(Error.Network), dataSource.searchForClimbs("climb"))
  }
}
