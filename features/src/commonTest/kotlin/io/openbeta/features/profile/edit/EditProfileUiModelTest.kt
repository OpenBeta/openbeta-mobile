package io.openbeta.features.profile.edit

import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import io.openbeta.data.user.User
import io.openbeta.features.profile.edit.EditProfileUiAction.CloseClick
import io.openbeta.features.profile.edit.EditProfileUiAction.DiscardConfirmClick
import io.openbeta.features.profile.edit.EditProfileUiAction.DiscardDismissClick
import io.openbeta.features.profile.edit.EditProfileUiAction.SaveClick
import io.openbeta.features.testfixtures.FakeUserRepository
import io.openbeta.features.testfixtures.awaitState
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.features.testfixtures.user
import io.openbeta.notification.snackbar.SnackbarEvent
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.error.Error.UsernameError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import org.jetbrains.compose.resources.StringResource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds

class EditProfileUiModelTest {

  private val savedUser = user()

  private val testDispatcher = UnconfinedTestDispatcher()
  private val userRepository = FakeUserRepository()
  private val snackbarManager = SnackbarManager()
  private var goBackCount = 0

  @BeforeTest
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @AfterTest
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun savedProfileIsShown() = testUiState { uiState ->
    assertEquals(savedUser.name, uiState.form.nameState.text.toString())
    assertEquals(savedUser.username, uiState.form.usernameState.text.toString())
    assertEquals(savedUser.bio, uiState.form.bioState.text.toString())
    assertFalse(uiState.form.hasChanges)
    assertFalse(uiState.saving)
  }

  @Test
  fun saveClickSavesChangesAndGoesBack() = testUiState { uiState ->
    uiState.form.nameState.setTextAndPlaceCursorAtEnd(" New Name ")
    uiState.form.usernameState.setTextAndPlaceCursorAtEnd(" new-username ")
    uiState.form.bioState.setTextAndPlaceCursorAtEnd("New\nbio\n")
    uiState.onAction(SaveClick)

    assertEquals(1, goBackCount)
    assertSaved(
      savedUser.copy(
        name = "New Name",
        username = "new-username",
        bio = "New\nbio",
      ),
    )
  }

  @Test
  fun nameAndBioCanBeRemoved() = testUiState { uiState ->
    uiState.form.nameState.clearText()
    uiState.form.bioState.clearText()
    uiState.onAction(SaveClick)

    assertEquals(1, goBackCount)
    assertSaved(
      savedUser.copy(
        name = "",
        bio = "",
      ),
    )
  }

  @Test
  fun nameCanBeSavedWithInvalidSavedUsername() = testUiState(savedUser.copy(username = "admin")) { uiState ->
    uiState.form.nameState.setTextAndPlaceCursorAtEnd("New Name")
    assertNull(uiState.form.newUsername)
    uiState.onAction(SaveClick)

    assertEquals(1, goBackCount)
    assertSaved(
      savedUser.copy(
        name = "New Name",
        username = "admin",
      ),
    )
  }

  @Test
  fun saveClickWithoutChangesGoesBackWithoutSaving() = testUiState { uiState ->
    userRepository.writeError = Error.Network
    uiState.onAction(SaveClick)

    assertEquals(1, goBackCount)
  }

  @Test
  fun invalidUsernameShowsErrorUntilEdited() = testUiState { uiState ->
    uiState.form.usernameState.setTextAndPlaceCursorAtEnd("new username")
    assertNull(uiState.form.usernameError)
    uiState.onAction(SaveClick)

    assertEquals(UsernameError.InvalidFormat, uiState.form.usernameError)
    assertEquals(0, goBackCount)
    assertSaved(savedUser)

    uiState.form.usernameState.setTextAndPlaceCursorAtEnd("new-username")
    assertNull(uiState.form.usernameError)
    uiState.onAction(SaveClick)

    assertEquals(1, goBackCount)
    assertSaved(savedUser.copy(username = "new-username"))
  }

  @Test
  fun usernameRejectedByServerShowsError() = testUiState { uiState ->
    userRepository.writeError = UsernameError.Taken
    uiState.form.usernameState.setTextAndPlaceCursorAtEnd("taken")
    uiState.onAction(SaveClick)

    assertEquals(UsernameError.Taken, uiState.form.usernameError)
    assertEquals(0, goBackCount)
  }

  @Test
  fun networkErrorShowsSnackbarAndStaysOpen() = testSaveErrorSnackbar(
    error = Error.Network,
    expectedMessage = Res.string.common_network_error_message,
  )

  @Test
  fun otherSaveErrorShowsSnackbarAndStaysOpen() = testSaveErrorSnackbar(
    error = Error.HttpError.ServerError,
    expectedMessage = Res.string.common_generic_error_message,
  )

  @Test
  fun savingIsShownUntilSaved() = testUiState { uiState ->
    userRepository.writeDelay = 1.seconds
    uiState.form.nameState.setTextAndPlaceCursorAtEnd("New Name")
    uiState.onAction(SaveClick)

    awaitState { it.saving }
    assertEquals(0, goBackCount)

    awaitState { !it.saving }
    assertEquals(1, goBackCount)
  }

  @Test
  fun closeClickWithoutChangesGoesBack() = testUiState { uiState ->
    uiState.onAction(CloseClick)

    assertEquals(1, goBackCount)
  }

  @Test
  fun discardConfirmClickGoesBackWithoutSaving() = testUiState { uiState ->
    uiState.form.nameState.setTextAndPlaceCursorAtEnd("New Name")
    uiState.onAction(CloseClick)
    awaitState { it.showingDiscardDialog }
    assertEquals(0, goBackCount)

    uiState.onAction(DiscardConfirmClick)
    awaitState { !it.showingDiscardDialog }
    assertEquals(1, goBackCount)
    assertSaved(savedUser)
  }

  @Test
  fun discardDismissClickKeepsEditing() = testUiState { uiState ->
    uiState.form.nameState.setTextAndPlaceCursorAtEnd("New Name")
    uiState.onAction(CloseClick)
    awaitState { it.showingDiscardDialog }

    uiState.onAction(DiscardDismissClick)
    awaitState { !it.showingDiscardDialog }
    assertEquals("New Name", uiState.form.name)
    assertEquals(0, goBackCount)
  }

  private fun testSaveErrorSnackbar(
    error: Error,
    expectedMessage: StringResource,
  ) = testUiState { uiState ->
    userRepository.writeError = error
    uiState.form.nameState.setTextAndPlaceCursorAtEnd("New Name")

    snackbarManager.snackbarEvents.test {
      uiState.onAction(SaveClick)

      assertEquals(SnackbarEvent(expectedMessage), awaitItem())
    }
    assertNull(uiState.form.usernameError)
    assertEquals(0, goBackCount)
  }

  private fun testUiState(
    user: User = savedUser,
    block: suspend ReceiveTurbine<EditProfileUiState>.(EditProfileUiState) -> Unit,
  ) = runTest(testDispatcher) {
    userRepository.currentlyLoggedInUser.value = user

    uiModel(user).uiStates().test {
      block(awaitItem())
      cancelAndIgnoreRemainingEvents()
    }
  }

  private fun assertSaved(expected: User) = assertEquals(expected, userRepository.currentlyLoggedInUser.value)

  private fun uiModel(user: User) = EditProfileUiModel(
    navKey = EditProfileNavKey(
      name = user.name,
      username = user.username,
      bio = user.bio,
    ),
    navigator = EditProfileNavigator(onGoBack = { goBackCount++ }),
    userRepository = userRepository,
    snackbarManager = snackbarManager,
  )
}
