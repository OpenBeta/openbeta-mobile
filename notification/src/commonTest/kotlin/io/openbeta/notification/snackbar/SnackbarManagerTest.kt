package io.openbeta.notification.snackbar

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SnackbarManagerTest {

  private val snackbarManager = SnackbarManager()

  @Test
  fun showSnackbarEmitsEvent() = runTest {
    val action = SnackbarAction(
      label = "Undo",
      onActionClick = {},
    )

    snackbarManager.snackbarEvents.test {
      snackbarManager.showSnackbar(
        message = "Tick deleted",
        action = action,
      )
      assertEquals(
        SnackbarEvent(
          message = "Tick deleted",
          action = action,
        ),
        awaitItem(),
      )

      snackbarManager.showSnackbar(message = "Saved")
      assertEquals(SnackbarEvent(message = "Saved"), awaitItem())
    }
  }
}
