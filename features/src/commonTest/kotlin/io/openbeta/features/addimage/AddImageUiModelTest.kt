package io.openbeta.features.addimage

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import app.cash.turbine.test
import io.openbeta.data.media.MediaEntityType
import io.openbeta.features.addimage.AddImageUiAction.CloseClick
import io.openbeta.features.addimage.AddImageUiAction.DiscardConfirmClick
import io.openbeta.features.addimage.AddImageUiAction.DiscardDismissClick
import io.openbeta.features.addimage.AddImageUiAction.UploadClick
import io.openbeta.features.testfixtures.FakeFilePickerController
import io.openbeta.features.testfixtures.FakeImageUploadService
import io.openbeta.features.testfixtures.awaitState
import io.openbeta.features.testfixtures.uiStates
import io.openbeta.notification.snackbar.SnackbarManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.io.Buffer
import kotlinx.io.buffered
import kotlinx.io.readByteArray
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

private val imageBytes = byteArrayOf(1, 2, 3)

class AddImageUiModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()
  private val filePickerController = FakeFilePickerController().apply {
    image = Buffer().apply { write(imageBytes) }
  }
  private val addImagePicker = AddImagePicker(filePickerController)
  private val imageUploadService = FakeImageUploadService()
  private var goBackCount = 0
  private val uiModel = AddImageUiModel(
    navKey = AddImageNavKey(
      entityId = "climb",
      entityType = MediaEntityType.Climb,
    ),
    navigator = AddImageNavigator(onGoBack = { goBackCount++ }),
    addImagePicker = addImagePicker,
    imageUploadService = imageUploadService,
    snackbarManager = SnackbarManager(),
    ioContext = testDispatcher,
  )

  @BeforeTest
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @AfterTest
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun pickedImageIsShown() = testPicked { uiState ->
    assertContentEquals(imageBytes, uiState.image)
    assertEquals(0, goBackCount)
  }

  @Test
  fun missingPickedImageGoesBack() = runTest(testDispatcher) {
    uiModel.uiStates().test {
      assertFalse(awaitItem().hasChanges)
      assertEquals(1, goBackCount)
      cancelAndIgnoreRemainingEvents()
    }
  }

  @Test
  fun uploadClickUploadsImageWithTrimmedDescriptionAndGoesBack() = testPicked { uiState ->
    uiState.descriptionState.setTextAndPlaceCursorAtEnd(" Topo \n")
    uiState.onAction(UploadClick)

    val upload = imageUploadService.uploads.single()
    assertContentEquals(imageBytes, upload.source.buffered().readByteArray())
    assertEquals("climb", upload.entityId)
    assertEquals(MediaEntityType.Climb, upload.entityType)
    assertEquals("Topo", upload.description)
    assertEquals(1, goBackCount)
  }

  @Test
  fun blankDescriptionIsNotUploaded() = testPicked { uiState ->
    uiState.descriptionState.setTextAndPlaceCursorAtEnd(" ")
    uiState.onAction(UploadClick)

    assertNull(imageUploadService.uploads.single().description)
  }

  @Test
  fun secondUploadClickIsIgnored() = testPicked { uiState ->
    uiState.onAction(UploadClick)
    uiState.onAction(UploadClick)

    assertEquals(1, imageUploadService.uploads.size)
  }

  @Test
  fun closeClickAsksToDiscardPickedImage() = runTest(testDispatcher) {
    addImagePicker.pickImage()

    uiModel.uiStates().test {
      val uiState = awaitState { it.hasChanges }
      uiState.onAction(CloseClick)
      awaitState { it.showingDiscardDialog }
      assertEquals(0, goBackCount)

      uiState.onAction(DiscardDismissClick)
      awaitState { !it.showingDiscardDialog }
      assertEquals(0, goBackCount)

      uiState.onAction(CloseClick)
      awaitState { it.showingDiscardDialog }
      uiState.onAction(DiscardConfirmClick)
      assertEquals(1, goBackCount)
      assertEquals(emptyList(), imageUploadService.uploads)
      cancelAndIgnoreRemainingEvents()
    }
  }

  private fun testPicked(test: (AddImageUiState) -> Unit) = runTest(testDispatcher) {
    addImagePicker.pickImage()

    uiModel.uiStates().test {
      test(awaitState { it.hasChanges })
      cancelAndIgnoreRemainingEvents()
    }
  }
}
