package io.openbeta.features.addimage

import androidx.compose.foundation.text.input.TextFieldState
import io.openbeta.ui.common.uimodel.UiState

@Suppress("detekt:ArrayInDataClass")
internal data class AddImageUiState(
  val image: ByteArray?,
  val descriptionState: TextFieldState,
  val hasChanges: Boolean,
  val showingDiscardDialog: Boolean,
  val onAction: (AddImageUiAction) -> Unit,
) : UiState
