package io.openbeta.features.tick

import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.TickStyle
import io.openbeta.ui.common.uimodel.UiState

internal data class TickUiState(
  val editing: Boolean,
  val date: Long,
  val grades: List<String>,
  val selectedGrade: String? = null,
  val styleVisible: Boolean = false,
  val selectedStyle: TickStyle? = null,
  val attemptTypeVisible: Boolean,
  val attemptTypes: List<AttemptType>,
  val attemptType: AttemptType? = null,
  val notes: String = "",
  val showingDatePicker: Boolean = false,
  val loading: Boolean = false,
  val hasChanges: Boolean = false,
  val showingDiscardDialog: Boolean = false,
  val onAction: (TickUiAction) -> Unit,
) : UiState
