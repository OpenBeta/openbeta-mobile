package io.openbeta.deeplink

import app.cash.turbine.test
import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.profile.ProfileNavKey
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DeeplinkHandlerTest {

  private val handler = DeeplinkHandler()

  @Test
  fun deeplinksEmitMatchingNavKeys() = runTest {
    handler.navKeys.test {
      handler.handleDeeplink(
        Deeplink(
          path = "area",
          parameters = listOf("area-id"),
        ),
      )
      assertEquals(AreaNavKey(id = "area-id"), awaitItem())

      handler.handleDeeplink(
        Deeplink(
          path = "climb",
          parameters = listOf("climb-id"),
        ),
      )
      assertEquals(ClimbNavKey(id = "climb-id"), awaitItem())

      handler.handleDeeplink(
        Deeplink(
          path = "u",
          parameters = listOf("user-id"),
        ),
      )
      assertEquals(ProfileNavKey(userId = "user-id"), awaitItem())
    }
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
