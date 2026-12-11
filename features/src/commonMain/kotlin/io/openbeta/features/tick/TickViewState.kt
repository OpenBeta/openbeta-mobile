package io.openbeta.features.tick

import androidx.compose.runtime.Immutable
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.TickStyle

@Immutable
internal data class TickViewState(
  val editing: Boolean,
  val date: Long,
  val styleVisible: Boolean = false,
  val selectedStyle: TickStyle? = null,
  val attemptTypeVisible: Boolean,
  val attemptTypes: List<AttemptType>,
  val attemptType: AttemptType? = null,
  val notes: String = "",
  val showingDatePicker: Boolean = false,
  val loading: Boolean = false,
)
