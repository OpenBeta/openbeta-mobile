package io.openbeta.features.area.edit

import androidx.compose.foundation.text.input.TextFieldState
import io.openbeta.features.common.EditorTab
import io.openbeta.ui.common.uimodel.UiState

internal data class EditAreaContentUiState(
  val contentState: TextFieldState,
  val type: EditAreaContentType,
  val selectedTab: EditorTab,
  val loading: Boolean,
  val hasChanges: Boolean,
  val showingDiscardDialog: Boolean,
  val onAction: (EditAreaContentUiAction) -> Unit,
) : UiState
