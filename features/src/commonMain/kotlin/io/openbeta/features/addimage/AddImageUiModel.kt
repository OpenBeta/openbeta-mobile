package io.openbeta.features.addimage

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import io.openbeta.data.media.ImageUploadService
import io.openbeta.features.addimage.AddImageUiAction.CloseClick
import io.openbeta.features.addimage.AddImageUiAction.DiscardConfirmClick
import io.openbeta.features.addimage.AddImageUiAction.DiscardDismissClick
import io.openbeta.features.addimage.AddImageUiAction.UploadClick
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.io.Buffer
import kotlinx.io.IOException
import kotlinx.io.RawSource
import kotlinx.io.buffered
import kotlinx.io.readByteArray
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import kotlin.coroutines.CoroutineContext

internal class AddImageUiModel(
  private val navKey: AddImageNavKey,
  private val navigator: AddImageNavigator,
  private val addImagePicker: AddImagePicker,
  private val imageUploadService: ImageUploadService,
  private val snackbarManager: SnackbarManager,
  private val ioContext: CoroutineContext,
) : UiModel<AddImageUiState> {

  @Composable
  override fun produceState(): AddImageUiState {
    val scope = retainCoroutineScope()
    val descriptionState = retain { TextFieldState() }
    var image by retain { mutableStateOf<ByteArray?>(null) }
    var loadStarted by retain { mutableStateOf(false) }
    var uploadStarted by retain { mutableStateOf(false) }
    var showingDiscardDialog by retain { mutableStateOf(false) }
    val hasChanges by retain { derivedStateOf { image != null && !uploadStarted } }

    LaunchedEffect(Unit) {
      if (!loadStarted) {
        loadStarted = true
        scope.launch {
          image = loadImage()
          if (image == null) navigator.goBack()
        }
      }
    }

    return AddImageUiState(
      image = image,
      descriptionState = descriptionState,
      hasChanges = hasChanges,
      showingDiscardDialog = showingDiscardDialog,
      onAction = { action ->
        log.i { "Ui Action: $action" }

        when (action) {
          CloseClick -> if (hasChanges) showingDiscardDialog = true else navigator.goBack()
          DiscardConfirmClick -> {
            showingDiscardDialog = false
            navigator.goBack()
          }

          DiscardDismissClick -> showingDiscardDialog = false
          UploadClick -> image?.takeIf { hasChanges }?.let { pickedImage ->
            uploadStarted = true
            upload(
              image = pickedImage,
              description = descriptionState.text.toString(),
            )
            navigator.goBack()
          }
        }
      },
    )
  }

  private suspend fun loadImage(): ByteArray? = try {
    addImagePicker.takePickedImage()?.let { source -> read(source) }
  } catch (e: IOException) {
    log.e(e) { "Error reading picked image" }
    snackbarManager.showSnackbar(Res.string.common_generic_error_message)
    null
  }

  private suspend fun read(source: RawSource) = withContext(ioContext) {
    source.buffered().use { bufferedSource -> bufferedSource.readByteArray() }
  }

  // The upload service closes the buffer.
  @Suppress("detekt:MissingUseCall")
  private fun upload(
    image: ByteArray,
    description: String,
  ) = imageUploadService.uploadImage(
    source = Buffer().apply { write(image) },
    entityId = navKey.entityId,
    entityType = navKey.entityType,
    description = description.trim().ifEmpty { null },
  )
}
