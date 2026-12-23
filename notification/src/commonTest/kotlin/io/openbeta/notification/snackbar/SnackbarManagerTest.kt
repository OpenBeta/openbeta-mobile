package io.openbeta.notification.snackbar

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.StringResource
import kotlin.test.Test
import kotlin.test.assertEquals

class SnackbarManagerTest {

  private val snackbarManager = SnackbarManager()

  @Test
  fun showSnackbarEmitsEvent() = runTest {
    val action = SnackbarAction(
      label = stringResource("undo"),
      onActionClick = {},
    )

    snackbarManager.snackbarEvents.test {
      snackbarManager.showSnackbar(
        message = stringResource("tick_deleted"),
        action = action,
      )
      assertEquals(
        SnackbarEvent(
          message = stringResource("tick_deleted"),
          action = action,
        ),
        awaitItem(),
      )

      snackbarManager.showSnackbar(message = stringResource("saved"))
      assertEquals(SnackbarEvent(message = stringResource("saved")), awaitItem())
    }
  }

  @OptIn(InternalResourceApi::class)
  private fun stringResource(key: String) = StringResource(
    id = "string:$key",
    key = key,
    items = emptySet(),
  )
}
