package io.openbeta.deeplink

import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.profile.ProfileNavKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DeeplinkHandlerTest {

  private val handler = DeeplinkHandler()

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun areaDeeplinkOpensArea() = runTest {
    handler.handleDeeplink(
      Deeplink(
        path = "area",
        parameters = listOf("area-id"),
      ),
    )

    assertEquals(AreaNavKey(id = "area-id"), handler.navKeys.first())
  }

  @Test
  fun climbDeeplinkOpensClimb() = runTest {
    handler.handleDeeplink(
      Deeplink(
        path = "climb",
        parameters = listOf("climb-id"),
      ),
    )

    assertEquals(ClimbNavKey(id = "climb-id"), handler.navKeys.first())
  }

  @Test
  fun userDeeplinkOpensProfile() = runTest {
    handler.handleDeeplink(
      Deeplink(
        path = "u",
        parameters = listOf("user-id"),
      ),
    )

    assertEquals(ProfileNavKey(userId = "user-id"), handler.navKeys.first())
  }

  @Test
  fun unknownPathThrows() = runTest {
    assertFailsWith<IllegalStateException> {
      handler.handleDeeplink(
        Deeplink(
          path = "unknown",
          parameters = listOf("id"),
        ),
      )
    }
  }

  @Test
  fun missingParameterThrows() = runTest {
    assertFailsWith<NoSuchElementException> {
      handler.handleDeeplink(
        Deeplink(
          path = "area",
          parameters = emptyList(),
        ),
      )
    }
  }
}
